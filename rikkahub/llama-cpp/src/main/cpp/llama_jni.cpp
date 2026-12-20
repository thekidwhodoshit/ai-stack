#include <jni.h>
#include <android/log.h>

#include <cstdio>
#include <mutex>
#include <string>
#include <vector>

#include "llama.h"
#include "ggml-backend.h"

// The embedding half of the bundled llama.cpp runtime (see LlamaCppEmbedder.kt). Mirrors
// llama.cpp's examples/embedding at the pinned tag: tokenize with the model's special tokens,
// one sequence per text, llama_process (decode() itself falls back to encode() for
// encoder-only models such as nomic-bert), then llama_get_embeddings_seq with the context's
// pooling (mean for nomic-embed, cls for BERT-class models). Vectors are returned raw;
// LlamaCppEmbedder normalizes them client-side (GGUF outputs are not unit norm).

#define LOG_TAG "LlamaCppJni"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace {

struct Embedder {
    llama_model * model = nullptr;
    llama_context * ctx = nullptr;
    const llama_vocab * vocab = nullptr;
    // NULL-terminated device list handed to llama_model_params.devices; both null = default.
    ggml_backend_dev_t devices[2] = {nullptr, nullptr};
    int n_embd_out = 0;
    int n_ctx = 0;
};

std::once_flag g_backend_once;

// First registered device whose name contains `needle` (e.g. "HTP" for the Hexagon NPU,
// "GPUOpenCL" for Adreno). Returns null when none matches - the caller then leaves the
// device list unset and llama.cpp uses its default.
ggml_backend_dev_t findDevice(const std::string & needle) {
    if (needle.empty()) return nullptr;
    const size_t count = ggml_backend_dev_count();
    for (size_t i = 0; i < count; i++) {
        ggml_backend_dev_t dev = ggml_backend_dev_get(i);
        const char * name = ggml_backend_dev_name(dev);
        if (name != nullptr && std::string(name).find(needle) != std::string::npos) {
            return dev;
        }
    }
    return nullptr;
}

void throwIllegalState(JNIEnv * env, const char * msg) {
    jclass cls = env->FindClass("java/lang/IllegalStateException");
    if (cls != nullptr) env->ThrowNew(cls, msg);
}

void throwIllegalArgument(JNIEnv * env, const char * msg) {
    jclass cls = env->FindClass("java/lang/IllegalArgumentException");
    if (cls != nullptr) env->ThrowNew(cls, msg);
}

std::string fromJString(JNIEnv * env, jstring s) {
    if (s == nullptr) return {};
    const char * chars = env->GetStringUTFChars(s, nullptr);
    if (chars == nullptr) return {};
    std::string out(chars);
    env->ReleaseStringUTFChars(s, chars);
    return out;
}

} // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_me_rerere_llamacpp_LlamaCppJni_nativeSystemInfo(JNIEnv * env, jobject) {
    std::call_once(g_backend_once, [] { llama_backend_init(); });
    return env->NewStringUTF(llama_print_system_info());
}

extern "C" JNIEXPORT jlong JNICALL
Java_me_rerere_llamacpp_LlamaCppJni_nativeEmbedderCreate(
        JNIEnv * env, jobject, jstring pathIn, jint threads, jint gpuLayers, jint contextSize, jint pooling, jstring deviceIn) {
    std::call_once(g_backend_once, [] { llama_backend_init(); });
    const std::string path = fromJString(env, pathIn);
    const std::string deviceNeedle = fromJString(env, deviceIn);

    auto * e = new Embedder();
    ggml_backend_dev_t selected = findDevice(deviceNeedle);
    if (!deviceNeedle.empty()) {
        if (selected != nullptr) {
            LOGI("device '%s' selected for offload", ggml_backend_dev_name(selected));
        } else {
            LOGI("device '%s' not found; using llama.cpp's default device set", deviceNeedle.c_str());
        }
    }

    llama_model_params mp = llama_model_default_params();
    mp.n_gpu_layers = gpuLayers;
    if (selected != nullptr && gpuLayers > 0) {
        e->devices[0] = selected;
        mp.devices = e->devices;
    }

    llama_model * model = llama_model_load_from_file(path.c_str(), mp);
    if (model == nullptr) {
        delete e;
        throwIllegalState(env, ("failed to load model: " + path).c_str());
        return 0;
    }

    llama_context_params cp = llama_context_default_params();
    cp.n_ctx = contextSize > 0 ? (uint32_t) contextSize : 2048;
    // The whole sequence has to fit one ubatch for non-causal attention; the texts this bridge
    // embeds are small, so batch == context is the simple, correct choice.
    cp.n_batch = cp.n_ctx;
    cp.n_ubatch = cp.n_batch;
    cp.n_threads = threads;
    cp.n_threads_batch = threads;
    cp.embeddings = true;
    if (pooling >= 0) cp.pooling_type = (enum llama_pooling_type) pooling;

    llama_context * ctx = llama_init_from_model(model, cp);
    if (ctx == nullptr) {
        llama_model_free(model);
        delete e;
        throwIllegalState(env, "failed to create llama context");
        return 0;
    }

    e->model = model;
    e->ctx = ctx;
    e->vocab = llama_model_get_vocab(model);
    e->n_embd_out = llama_model_n_embd_out(model);
    e->n_ctx = (int) llama_n_ctx(ctx);
    LOGI("embedder ready: dims=%d ctx=%d pooling=%d", e->n_embd_out, e->n_ctx, (int) llama_pooling_type(ctx));
    return reinterpret_cast<jlong>(e);
}

extern "C" JNIEXPORT jint JNICALL
Java_me_rerere_llamacpp_LlamaCppJni_nativeEmbedderDimensions(JNIEnv *, jobject, jlong handle) {
    auto * e = reinterpret_cast<Embedder *>(handle);
    return e != nullptr ? e->n_embd_out : 0;
}

extern "C" JNIEXPORT jint JNICALL
Java_me_rerere_llamacpp_LlamaCppJni_nativeEmbedderContextSize(JNIEnv *, jobject, jlong handle) {
    auto * e = reinterpret_cast<Embedder *>(handle);
    return e != nullptr ? e->n_ctx : 0;
}

extern "C" JNIEXPORT void JNICALL
Java_me_rerere_llamacpp_LlamaCppJni_nativeEmbedderFree(JNIEnv *, jobject, jlong handle) {
    auto * e = reinterpret_cast<Embedder *>(handle);
    if (e == nullptr) return;
    if (e->ctx != nullptr) llama_free(e->ctx);
    if (e->model != nullptr) llama_model_free(e->model);
    delete e;
}

extern "C" JNIEXPORT jfloatArray JNICALL
Java_me_rerere_llamacpp_LlamaCppJni_nativeEmbedText(JNIEnv * env, jobject, jlong handle, jstring textIn) {
    auto * e = reinterpret_cast<Embedder *>(handle);
    if (e == nullptr) {
        throwIllegalState(env, "embedder handle is null");
        return nullptr;
    }
    const std::string text = fromJString(env, textIn);

    // Tokenize with the model's special tokens (BERT models need their [CLS]/[SEP]).
    int32_t n_tokens = llama_tokenize(e->vocab, text.c_str(), (int32_t) text.size(), nullptr, 0, true, true);
    if (n_tokens < 0) n_tokens = -n_tokens; // negative return = needed size
    if (n_tokens <= 0) {
        throwIllegalArgument(env, "empty input after tokenization");
        return nullptr;
    }
    std::vector<llama_token> tokens(n_tokens);
    const int32_t got = llama_tokenize(
            e->vocab, text.c_str(), (int32_t) text.size(), tokens.data(), n_tokens, true, true);
    if (got < 0) {
        throwIllegalArgument(env, "tokenization failed");
        return nullptr;
    }
    tokens.resize(got);
    n_tokens = got;

    // Keep the sequence inside the context: drop from the middle, keep the trailing
    // special token (SEP/EOS) the tokenizer appended.
    if (n_tokens > e->n_ctx) {
        const llama_token tail = tokens[n_tokens - 1];
        tokens.resize(e->n_ctx);
        tokens[e->n_ctx - 1] = tail;
        n_tokens = e->n_ctx;
    }

    llama_memory_clear(llama_get_memory(e->ctx), true);

    llama_batch_ext * batch = llama_batch_ext_init(e->ctx);
    if (batch == nullptr) {
        throwIllegalState(env, "llama_batch_ext_init failed");
        return nullptr;
    }

    bool ok = true;
    for (int32_t i = 0; i < n_tokens; i++) {
        const int32_t idx = llama_batch_ext_add_token(batch, 0, tokens[i]);
        if (idx < 0) {
            ok = false;
            break;
        }
        const llama_pos pos = i;
        llama_batch_ext_set_pos(batch, idx, &pos);
        llama_batch_ext_set_output_embd(batch, idx, true);
    }

    const int32_t rc = ok ? llama_process(e->ctx, LLAMA_PROCESS_TYPE_DECODE, batch) : -1;
    llama_batch_ext_free(batch);
    if (rc < 0) {
        char msg[96];
        std::snprintf(msg, sizeof(msg), "llama_process failed: %d", rc);
        LOGE("%s (tokens=%d)", msg, n_tokens);
        throwIllegalState(env, msg);
        return nullptr;
    }

    const float * emb = llama_get_embeddings_seq(e->ctx, 0);
    if (emb == nullptr) {
        throwIllegalState(env, "no sequence embedding returned");
        return nullptr;
    }

    jfloatArray out = env->NewFloatArray(e->n_embd_out);
    if (out == nullptr) return nullptr;
    env->SetFloatArrayRegion(out, 0, e->n_embd_out, emb);
    return out;
}
