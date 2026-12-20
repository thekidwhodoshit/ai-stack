# aistack

- run: 50579031874, attempt 1
- at: 2026-12-20T04:16:56Z
- commit: 3e1c865a3f45d10092ec7d9e2879723eeb36fc28
- result: success

## resolve

```
upstream base:   3.4.0
upstream newest: 3.4.0
llama job result is 'failure'; skipping the app build (the log is still published)
version code: 500
version name: 3.4.0-500
release tag:  aistack/500
```

## signing

```
(no output: the step did not run)
```

## gservices

```
(no output: the step did not run)
```

## llama

```
[26/46] Building C object CMakeFiles/ggml-htp-v85.dir/fill-ops.c.obj
[27/46] Building C object CMakeFiles/ggml-htp-v85.dir/ssm-scan-ops.c.obj
[28/46] Building C object CMakeFiles/ggml-htp-v85.dir/ssm-conv.c.obj
[29/46] Building C object CMakeFiles/ggml-htp-v85.dir/timestep-ops.c.obj
[30/46] Building C object CMakeFiles/ggml-htp-v85.dir/top-k-mask-ops.c.obj
[31/46] Building C object CMakeFiles/ggml-htp-v85.dir/diag-ops.c.obj
[32/46] Building C object CMakeFiles/ggml-htp-v85.dir/pad-ops.c.obj
[33/46] Building C object CMakeFiles/ggml-htp-v85.dir/solve-tri-ops.c.obj
[34/46] Building C object CMakeFiles/ggml-htp-v85.dir/concat-ops.c.obj
[35/46] Building C object CMakeFiles/ggml-htp-v85.dir/matmul-hmx-w8a8.c.obj
[36/46] Building C object CMakeFiles/ggml-htp-v85.dir/conv2d-dw-ops.c.obj
[37/46] Building C object CMakeFiles/ggml-htp-v85.dir/pool-ops.c.obj
[38/46] Building C object CMakeFiles/ggml-htp-v85.dir/roll-ops.c.obj
[39/46] Building C object CMakeFiles/ggml-htp-v85.dir/argsort-ops.c.obj
[40/46] Building C object CMakeFiles/ggml-htp-v85.dir/im2col-ops.c.obj
[41/46] Building C object CMakeFiles/ggml-htp-v85.dir/upscale-ops.c.obj
[42/46] Building C object CMakeFiles/ggml-htp-v85.dir/conv2d-ops.c.obj
[43/46] Building C object CMakeFiles/ggml-htp-v85.dir/allreduce-ops.c.obj
[44/46] Building C object CMakeFiles/ggml-htp-v85.dir/lightning-indexer-ops.c.obj
[45/46] Building C object CMakeFiles/ggml-htp-v85.dir/dsv4-hc-ops.c.obj
[46/46] Linking C shared library libggml-htp-v85.so
Adding SWIV section libggml-htp-v85.so
[662/866] Performing install step for 'htp-v85'
[0/1] Install the project...
-- Install configuration: "Release"
-- Installing: /llama/build-snapdragon/ggml/src/ggml-hexagon/libggml-htp-v85.so
[663/866] Building CXX object tests/CMakeFiles/test-quantize-target.dir/test-quantize-target.cpp.o
[664/866] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/conv.cpp.o
[665/866] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/gemm.cpp.o
[666/866] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/common.cpp.o
[667/866] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/recurrent.cpp.o
[668/866] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/example.cpp.o
[669/866] Building CXX object tests/CMakeFiles/test-backend-allreduce.dir/test-backend-allreduce.cpp.o
[670/866] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/attention.cpp.o
[671/866] Building CXX object tests/CMakeFiles/test-sleep.dir/test-sleep.cpp.o
[672/866] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/fusion.cpp.o
[673/866] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/other.cpp.o
[674/866] Building CXX object tests/CMakeFiles/test-moe-cache-ops.dir/test-moe-cache-ops.cpp.o
[675/866] Building CXX object tests/CMakeFiles/test-backend-sched.dir/test-backend-sched.cpp.o
[676/866] Building CXX object tests/CMakeFiles/test-tiled-mulmat.dir/test-tiled-mulmat.cpp.o
[677/866] Building CXX object tests/CMakeFiles/test-llama-mmap.dir/__/src/llama-impl.cpp.o
[678/866] Building CXX object tests/CMakeFiles/test-llama-mmap.dir/__/src/llama-mmap.cpp.o
[679/866] Building CXX object tests/CMakeFiles/test-llama-mmap.dir/test-llama-mmap.cpp.o
[680/866] Building CXX object tests/CMakeFiles/test-model-load-cancel.dir/test-model-load-cancel.cpp.o
[681/866] Building CXX object tests/CMakeFiles/test-autorelease.dir/test-autorelease.cpp.o
[682/866] Building CXX object tests/CMakeFiles/test-barrier.dir/test-barrier.cpp.o
[683/866] Building CXX object tests/CMakeFiles/test-quantize-fns.dir/test-quantize-fns.cpp.o
[684/866] Building CXX object tests/CMakeFiles/test-quantize-perf.dir/test-quantize-perf.cpp.o
[685/866] Building CXX object tests/CMakeFiles/test-rope.dir/test-rope.cpp.o
[686/866] Building CXX object tests/CMakeFiles/test-col2im-1d.dir/test-col2im-1d.cpp.o
[687/866] Building C object tests/CMakeFiles/test-mtmd-c-api.dir/test-mtmd-c-api.c.o
[688/866] Building CXX object tests/CMakeFiles/test-conv-1d.dir/test-conv-1d.cpp.o
[689/866] Building CXX object tests/CMakeFiles/test-gelu-quick.dir/test-gelu-quick.cpp.o
[690/866] Building C object tests/CMakeFiles/test-c.dir/test-c.c.o
[691/866] Building CXX object tests/CMakeFiles/test-gguf.dir/test-gguf.cpp.o
[692/866] Building CXX object tests/CMakeFiles/test-backend-sampler.dir/test-backend-sampler.cpp.o
[693/866] Building CXX object tests/CMakeFiles/test-backend-tensor.dir/test-backend-tensor.cpp.o
[694/866] Building CXX object tests/CMakeFiles/test-alloc.dir/test-alloc.cpp.o
[695/866] Building CXX object examples/batched/CMakeFiles/llama-batched.dir/batched.cpp.o
[696/866] Building CXX object tests/CMakeFiles/test-export-graph-ops.dir/test-export-graph-ops.cpp.o
[697/866] Building CXX object examples/embedding/CMakeFiles/llama-embedding.dir/embedding.cpp.o
[698/866] Building CXX object examples/debug/CMakeFiles/llama-debug.dir/debug.cpp.o
[699/866] Building CXX object examples/eval-callback/CMakeFiles/llama-eval-callback.dir/eval-callback.cpp.o
[700/866] Building CXX object tests/CMakeFiles/test-mtmd-impl.dir/test-mtmd-impl.cpp.o
[701/866] Building CXX object examples/gguf-hash/CMakeFiles/llama-gguf-hash.dir/gguf-hash.cpp.o
[702/866] Building CXX object examples/gguf/CMakeFiles/llama-gguf.dir/gguf.cpp.o
[703/866] Building CXX object examples/idle/CMakeFiles/llama-idle.dir/idle.cpp.o
[704/866] Building CXX object examples/lookup/CMakeFiles/llama-lookup.dir/lookup.cpp.o
[705/866] Building CXX object examples/lookahead/CMakeFiles/llama-lookahead.dir/lookahead.cpp.o
[706/866] Building CXX object tests/CMakeFiles/test-mtmd-model.dir/test-mtmd-model.cpp.o
[707/866] Building CXX object examples/lookup/CMakeFiles/llama-lookup-create.dir/lookup-create.cpp.o
[708/866] Building CXX object examples/lookup/CMakeFiles/llama-lookup-merge.dir/lookup-merge.cpp.o
[709/866] Building CXX object examples/lookup/CMakeFiles/llama-lookup-stats.dir/lookup-stats.cpp.o
[710/866] Building CXX object examples/simple/CMakeFiles/llama-simple.dir/simple.cpp.o
[711/866] Building CXX object examples/passkey/CMakeFiles/llama-passkey.dir/passkey.cpp.o
[712/866] Building CXX object examples/parallel/CMakeFiles/llama-parallel.dir/parallel.cpp.o
[713/866] Building CXX object examples/retrieval/CMakeFiles/llama-retrieval.dir/retrieval.cpp.o
[714/866] Building CXX object examples/simple-chat/CMakeFiles/llama-simple-chat.dir/simple-chat.cpp.o
[715/866] Building CXX object examples/speculative-simple/CMakeFiles/llama-speculative-simple.dir/speculative-simple.cpp.o
[716/866] Linking CXX static library examples/diffusion/libllama-diffusion.a
[717/866] Building CXX object examples/training/CMakeFiles/llama-finetune.dir/finetune.cpp.o
[718/866] Building CXX object examples/gen-docs/CMakeFiles/llama-gen-docs.dir/gen-docs.cpp.o
[719/866] Building CXX object examples/speculative/CMakeFiles/llama-speculative.dir/speculative.cpp.o
[720/866] Building CXX object pocs/vdot/CMakeFiles/llama-vdot.dir/vdot.cpp.o
[721/866] Building CXX object pocs/vdot/CMakeFiles/llama-q8dot.dir/q8dot.cpp.o
[722/866] Building CXX object tools/batched-bench/CMakeFiles/llama-batched-bench.dir/main.cpp.o
[723/866] Linking CXX shared library bin/libllama-batched-bench-impl.so
[724/866] Building CXX object examples/convert-llama2c-to-ggml/CMakeFiles/llama-convert-llama2c-to-ggml.dir/convert-llama2c-to-ggml.cpp.o
[725/866] Building CXX object examples/diffusion/CMakeFiles/llama-diffusion-cli.dir/diffusion-cli.cpp.o
[726/866] Building CXX object tools/gguf-split/CMakeFiles/llama-gguf-split.dir/gguf-split.cpp.o
[727/866] Building CXX object tools/llama-bench/CMakeFiles/llama-bench.dir/main.cpp.o
[728/866] Building CXX object tools/completion/CMakeFiles/llama-completion.dir/main.cpp.o
[729/866] Linking CXX shared library bin/libllama-completion-impl.so
[730/866] Building CXX object tools/perplexity/CMakeFiles/llama-perplexity.dir/main.cpp.o
[731/866] Linking CXX shared library bin/libllama-perplexity-impl.so
[732/866] Building CXX object tools/quantize/CMakeFiles/llama-quantize.dir/main.cpp.o
[733/866] Linking CXX shared library bin/libllama-quantize-impl.so
[734/866] Building CXX object tools/cli/CMakeFiles/llama-cli.dir/main.cpp.o
[735/866] Building CXX object tools/server/CMakeFiles/llama-server.dir/main.cpp.o
[736/866] Linking CXX shared library bin/libllama-bench-impl.so
[737/866] Building CXX object tools/tokenize/CMakeFiles/llama-tokenize.dir/tokenize.cpp.o
[738/866] Building CXX object tools/mtmd/CMakeFiles/llama-llava-cli.dir/deprecation-warning.cpp.o
[739/866] Building CXX object tools/imatrix/CMakeFiles/llama-imatrix.dir/imatrix.cpp.o
[740/866] Linking CXX shared library bin/libllama-cli-impl.so
[741/866] Building CXX object tools/mtmd/CMakeFiles/llama-gemma3-cli.dir/deprecation-warning.cpp.o
[742/866] Building CXX object tools/mtmd/CMakeFiles/llama-minicpmv-cli.dir/deprecation-warning.cpp.o
[743/866] Building CXX object tools/mtmd/CMakeFiles/llama-qwen2vl-cli.dir/deprecation-warning.cpp.o
[744/866] Building CXX object tools/tts/CMakeFiles/llama-tts.dir/tts.cpp.o
[745/866] Building CXX object tools/mtmd/CMakeFiles/llama-mtmd-debug.dir/debug/mtmd-debug.cpp.o
[746/866] Linking CXX shared library bin/libllama-fit-params-impl.so
[747/866] Building CXX object tools/fit-params/CMakeFiles/llama-fit-params.dir/main.cpp.o
[748/866] Building CXX object tools/cvector-generator/CMakeFiles/llama-cvector-generator.dir/cvector-generator.cpp.o
[749/866] Building CXX object tools/export-lora/CMakeFiles/llama-export-lora.dir/export-lora.cpp.o
[750/866] Building CXX object tools/mtmd/CMakeFiles/llama-mtmd-cli.dir/mtmd-cli.cpp.o
[751/866] Building CXX object app/CMakeFiles/llama-app.dir/llama.cpp.o
[752/866] Building CXX object app/CMakeFiles/llama-app.dir/__/license.cpp.o
[753/866] Completed 'htp-v73'
[754/866] Completed 'htp-v75'
[755/866] Completed 'htp-v79'
[756/866] Completed 'htp-v81'
[757/866] Completed 'htp-v85'
[758/866] Building CXX object tools/results/CMakeFiles/llama-results.dir/results.cpp.o
[759/866] Linking CXX executable bin/test-tokenizer-0
[760/866] Building CXX object app/CMakeFiles/llama-app.dir/download.cpp.o
[761/866] Linking CXX executable bin/test-sampling
[762/866] Linking CXX executable bin/test-reasoning-budget
[763/866] Linking CXX executable bin/test-unicode
[764/866] Linking CXX executable bin/test-grammar-parser
[765/866] Linking CXX executable bin/test-llama-grammar
[766/866] Building CXX object app/CMakeFiles/llama-app.dir/service.cpp.o
[767/866] Linking CXX executable bin/test-kv-cache
[768/866] Linking CXX executable bin/test-llama-context
[769/866] Linking CXX executable bin/test-grammar-integration
[770/866] Linking CXX executable bin/test-json-schema-to-grammar
[771/866] Linking CXX executable bin/test-batch-alloc
[772/866] Linking CXX executable bin/test-gbnf-validator
[773/866] Linking CXX executable bin/test-tokenizer-1-bpe
[774/866] Linking CXX executable bin/test-tokenizer-1-spm
[775/866] Linking CXX executable bin/test-quantize-stats
[776/866] Linking CXX executable bin/test-fp8
[777/866] Linking CXX executable bin/test-speculative-rejection-sampling
[778/866] Linking CXX executable bin/test-fusion
[779/866] Linking CXX executable bin/test-llama-archs
[780/866] Linking CXX executable bin/test-chat-peg-parser
[781/866] Linking CXX executable bin/test-json-schema
[782/866] Linking CXX executable bin/test-server-component
[783/866] Linking CXX executable bin/test-jinja
[784/866] Linking CXX executable bin/test-chat-template
[785/866] Linking CXX executable bin/test-log
[786/866] Linking CXX executable bin/test-chat-analysis
[787/866] Linking CXX executable bin/test-thread-safety
[788/866] Linking CXX executable bin/test-chat-auto-parser
[789/866] Linking CXX executable bin/test-arg-parser
[790/866] Linking CXX executable bin/test-quantize-target
[791/866] Linking CXX executable bin/test-opt
[792/866] Linking CXX executable bin/test-peg-parser
[793/866] Linking CXX executable bin/test-backend-allreduce
[794/866] Linking CXX executable bin/test-model-resolution
[795/866] Linking CXX executable bin/test-sleep
[796/866] Linking CXX executable bin/test-moe-cache-ops
[797/866] Linking CXX executable bin/test-backend-sched
[798/866] Linking CXX executable bin/test-chat
[799/866] Linking CXX executable bin/test-tiled-mulmat
[800/866] Linking CXX executable bin/test-model-load-cancel
[801/866] Linking CXX executable bin/test-autorelease
[802/866] Linking CXX executable bin/test-barrier
[803/866] Linking CXX executable bin/test-quantize-fns
[804/866] Linking CXX executable bin/test-quantize-perf
[805/866] Linking CXX executable bin/test-llama-mmap
[806/866] Linking CXX executable bin/test-col2im-1d
[807/866] Linking CXX executable bin/test-rope
[808/866] Linking CXX executable bin/test-conv-1d
[809/866] Linking C executable bin/test-mtmd-c-api
[810/866] Linking CXX executable bin/test-gelu-quick
[811/866] Linking CXX executable bin/test-backend-sampler
[812/866] Linking C executable bin/test-c
[813/866] Linking CXX executable bin/test-gguf
[814/866] Linking CXX executable bin/test-alloc
[815/866] Linking CXX executable bin/test-backend-tensor
[816/866] Linking CXX executable bin/test-export-graph-ops
[817/866] Linking CXX executable bin/llama-batched
[818/866] Linking CXX executable bin/test-mtmd-impl
[819/866] Linking CXX executable bin/llama-debug
[820/866] Linking CXX executable bin/llama-eval-callback
[821/866] Linking CXX executable bin/llama-embedding
[822/866] Linking CXX executable bin/llama-gguf
[823/866] Linking CXX executable bin/llama-gguf-hash
[824/866] Linking CXX executable bin/llama-idle
[825/866] Linking CXX executable bin/llama-lookup
[826/866] Linking CXX executable bin/llama-lookahead
[827/866] Linking CXX executable bin/llama-lookup-merge
[828/866] Linking CXX executable bin/llama-lookup-create
[829/866] Linking CXX executable bin/llama-lookup-stats
[830/866] Linking CXX executable bin/llama-passkey
[831/866] Linking CXX executable bin/llama-parallel
[832/866] Linking CXX executable bin/llama-simple
[833/866] Linking CXX executable bin/llama-simple-chat
[834/866] Linking CXX executable bin/llama-retrieval
[835/866] Linking CXX executable bin/llama-speculative-simple
[836/866] Linking CXX executable bin/llama-speculative
[837/866] Linking CXX executable bin/llama-gen-docs
[838/866] Linking CXX executable bin/llama-finetune
[839/866] Linking CXX executable bin/llama-convert-llama2c-to-ggml
[840/866] Linking CXX executable bin/llama-diffusion-cli
[841/866] Linking CXX executable bin/llama-vdot
[842/866] Linking CXX executable bin/llama-q8dot
[843/866] Linking CXX executable bin/llama-batched-bench
[844/866] Linking CXX executable bin/llama-gguf-split
[845/866] Linking CXX executable bin/llama-bench
[846/866] Linking CXX executable bin/llama-completion
[847/866] Linking CXX executable bin/llama-perplexity
[848/866] Linking CXX executable bin/llama-quantize
[849/866] Linking CXX executable bin/llama-cli
[850/866] Linking CXX executable bin/llama-server
[851/866] Linking CXX executable bin/llama-tokenize
[852/866] Linking CXX executable bin/llama-tts
[853/866] Linking CXX executable bin/llama-llava-cli
[854/866] Linking CXX executable bin/llama-gemma3-cli
[855/866] Linking CXX executable bin/llama-minicpmv-cli
[856/866] Linking CXX executable bin/llama-qwen2vl-cli
[857/866] Linking CXX executable bin/llama-mtmd-cli
[858/866] Linking CXX executable bin/llama-mtmd-debug
[859/866] Linking CXX executable bin/test-mtmd-model
[860/866] Linking CXX executable bin/llama-imatrix
[861/866] Linking CXX executable bin/llama-fit-params
[862/866] Linking CXX executable bin/llama-cvector-generator
[863/866] Linking CXX executable bin/llama-export-lora
[864/866] Linking CXX executable bin/llama-results
[865/866] Linking CXX executable bin/llama
[866/866] Linking CXX executable bin/test-backend-ops
-- Install configuration: "Release"
-- Installing: /llama/pkg/lib/libggml-cpu.so
-- Installing: /llama/pkg/lib/libggml-opencl.so
-- Installing: /llama/pkg/lib/libadreno-opencl-kernels.so
-- Installing: /llama/pkg/lib/LICENSE-adreno-opencl-kernels.txt
-- Installing: /llama/pkg/lib/libggml-hexagon.so
-- Installing: /llama/pkg/lib/libggml-htp-v73.so
-- Installing: /llama/pkg/lib/libggml-htp-v75.so
-- Installing: /llama/pkg/lib/libggml-htp-v79.so
-- Installing: /llama/pkg/lib/libggml-htp-v81.so
-- Installing: /llama/pkg/lib/libggml-htp-v85.so
-- Installing: /llama/pkg/lib/libggml.so
-- Installing: /llama/pkg/include/ggml.h
-- Installing: /llama/pkg/include/ggml-cpu.h
-- Installing: /llama/pkg/include/ggml-alloc.h
-- Installing: /llama/pkg/include/ggml-backend.h
-- Installing: /llama/pkg/include/ggml-blas.h
-- Installing: /llama/pkg/include/ggml-cann.h
-- Installing: /llama/pkg/include/ggml-cpp.h
-- Installing: /llama/pkg/include/ggml-cuda.h
-- Installing: /llama/pkg/include/ggml-opt.h
-- Installing: /llama/pkg/include/ggml-metal.h
-- Installing: /llama/pkg/include/ggml-rpc.h
-- Installing: /llama/pkg/include/ggml-virtgpu.h
-- Installing: /llama/pkg/include/ggml-sycl.h
-- Installing: /llama/pkg/include/ggml-vulkan.h
-- Installing: /llama/pkg/include/ggml-webgpu.h
-- Installing: /llama/pkg/include/ggml-zendnn.h
-- Installing: /llama/pkg/include/ggml-openvino.h
-- Installing: /llama/pkg/include/gguf.h
-- Installing: /llama/pkg/lib/libggml-base.so
-- Installing: /llama/pkg/lib/cmake/ggml/ggml-config.cmake
-- Installing: /llama/pkg/lib/cmake/ggml/ggml-config-version.cmake
-- Installing: /llama/pkg/bin/test-tokenizer-0
-- Installing: /llama/pkg/bin/test-llama-context
-- Installing: /llama/pkg/bin/test-unicode
-- Installing: /llama/pkg/bin/test-sampling
-- Installing: /llama/pkg/bin/test-reasoning-budget
-- Installing: /llama/pkg/bin/test-grammar-parser
-- Installing: /llama/pkg/bin/test-grammar-integration
-- Installing: /llama/pkg/bin/test-llama-grammar
-- Installing: /llama/pkg/bin/test-batch-alloc
-- Installing: /llama/pkg/bin/test-kv-cache
-- Installing: /llama/pkg/bin/test-chat
-- Installing: /llama/pkg/bin/test-server-component
-- Installing: /llama/pkg/bin/test-json-schema-to-grammar
-- Installing: /llama/pkg/bin/test-quantize-stats
-- Installing: /llama/pkg/bin/test-gbnf-validator
-- Installing: /llama/pkg/bin/test-tokenizer-1-bpe
-- Installing: /llama/pkg/bin/test-tokenizer-1-spm
-- Installing: /llama/pkg/bin/test-llama-archs
-- Installing: /llama/pkg/bin/test-fp8
-- Installing: /llama/pkg/bin/test-speculative-rejection-sampling
-- Installing: /llama/pkg/bin/test-fusion
-- Installing: /llama/pkg/bin/test-chat-peg-parser
-- Installing: /llama/pkg/bin/test-jinja
-- Installing: /llama/pkg/bin/test-json-schema
-- Installing: /llama/pkg/bin/test-chat-auto-parser
-- Installing: /llama/pkg/bin/test-chat-template
-- Installing: /llama/pkg/bin/test-chat-analysis
-- Installing: /llama/pkg/bin/test-log
-- Installing: /llama/pkg/bin/test-peg-parser
-- Installing: /llama/pkg/bin/test-thread-safety
-- Installing: /llama/pkg/bin/test-arg-parser
-- Installing: /llama/pkg/bin/test-quantize-target
-- Installing: /llama/pkg/bin/test-model-resolution
-- Installing: /llama/pkg/bin/test-opt
-- Installing: /llama/pkg/bin/test-backend-ops
-- Installing: /llama/pkg/bin/test-backend-allreduce
-- Installing: /llama/pkg/bin/test-moe-cache-ops
-- Installing: /llama/pkg/bin/test-sleep
-- Installing: /llama/pkg/bin/test-backend-sched
-- Installing: /llama/pkg/bin/test-llama-mmap
-- Installing: /llama/pkg/bin/test-tiled-mulmat
-- Installing: /llama/pkg/bin/test-model-load-cancel
-- Installing: /llama/pkg/bin/test-autorelease
-- Installing: /llama/pkg/bin/test-backend-sampler
-- Installing: /llama/pkg/bin/test-barrier
-- Installing: /llama/pkg/bin/test-quantize-fns
-- Installing: /llama/pkg/bin/test-quantize-perf
-- Installing: /llama/pkg/bin/test-rope
-- Installing: /llama/pkg/bin/test-col2im-1d
-- Installing: /llama/pkg/bin/test-conv-1d
-- Installing: /llama/pkg/bin/test-gelu-quick
-- Installing: /llama/pkg/bin/test-mtmd-c-api
-- Installing: /llama/pkg/bin/test-mtmd-impl
-- Installing: /llama/pkg/bin/test-mtmd-model
-- Installing: /llama/pkg/bin/test-gguf
-- Installing: /llama/pkg/bin/test-alloc
-- Installing: /llama/pkg/bin/test-backend-tensor
-- Installing: /llama/pkg/bin/test-export-graph-ops
-- Installing: /llama/pkg/bin/llama-batched
-- Installing: /llama/pkg/bin/llama-debug
-- Installing: /llama/pkg/bin/llama-embedding
-- Installing: /llama/pkg/bin/llama-eval-callback
-- Installing: /llama/pkg/bin/llama-gguf-hash
-- Installing: /llama/pkg/bin/llama-gguf
-- Installing: /llama/pkg/bin/llama-idle
-- Installing: /llama/pkg/bin/llama-lookahead
-- Installing: /llama/pkg/bin/llama-lookup
-- Installing: /llama/pkg/bin/llama-lookup-create
-- Installing: /llama/pkg/bin/llama-lookup-merge
-- Installing: /llama/pkg/bin/llama-lookup-stats
-- Installing: /llama/pkg/bin/llama-parallel
-- Installing: /llama/pkg/bin/llama-passkey
-- Installing: /llama/pkg/bin/llama-retrieval
-- Installing: /llama/pkg/bin/llama-simple
-- Installing: /llama/pkg/bin/llama-simple-chat
-- Installing: /llama/pkg/bin/llama-speculative
-- Installing: /llama/pkg/bin/llama-speculative-simple
-- Installing: /llama/pkg/bin/llama-gen-docs
-- Installing: /llama/pkg/bin/llama-finetune
-- Installing: /llama/pkg/bin/llama-diffusion-cli
-- Installing: /llama/pkg/bin/llama-convert-llama2c-to-ggml
-- Installing: /llama/pkg/lib/libllama-batched-bench-impl.so
-- Installing: /llama/pkg/bin/llama-batched-bench
-- Installing: /llama/pkg/bin/llama-gguf-split
-- Installing: /llama/pkg/bin/llama-imatrix
-- Installing: /llama/pkg/lib/libllama-bench-impl.so
-- Installing: /llama/pkg/bin/llama-bench
-- Installing: /llama/pkg/lib/libllama-completion-impl.so
-- Installing: /llama/pkg/bin/llama-completion
-- Installing: /llama/pkg/lib/libllama-perplexity-impl.so
-- Installing: /llama/pkg/bin/llama-perplexity
-- Installing: /llama/pkg/lib/libllama-quantize-impl.so
-- Installing: /llama/pkg/bin/llama-quantize
-- Installing: /llama/pkg/lib/libllama-cli-impl.so
-- Installing: /llama/pkg/bin/llama-cli
-- Installing: /llama/pkg/lib/libllama-server-impl.so
-- Installing: /llama/pkg/bin/llama-server
-- Installing: /llama/pkg/bin/llama-tokenize
-- Installing: /llama/pkg/bin/llama-tts
-- Installing: /llama/pkg/lib/libmtmd.so
-- Installing: /llama/pkg/include/mtmd-debug.h
-- Installing: /llama/pkg/include/mtmd.h
-- Installing: /llama/pkg/include/mtmd-helper.h
-- Installing: /llama/pkg/bin/llama-mtmd-cli
-- Installing: /llama/pkg/bin/llama-cvector-generator
-- Installing: /llama/pkg/bin/llama-export-lora
-- Installing: /llama/pkg/lib/libllama-fit-params-impl.so
-- Installing: /llama/pkg/bin/llama-fit-params
-- Installing: /llama/pkg/bin/llama-results
-- Installing: /llama/pkg/bin/llama
-- Installing: /llama/pkg/lib/libllama.so
-- Installing: /llama/pkg/include/llama.h
-- Installing: /llama/pkg/include/llama-cpp.h
-- Installing: /llama/pkg/lib/libllama-common.so
-- Installing: /llama/pkg/lib/cmake/llama/llama-config.cmake
-- Installing: /llama/pkg/lib/cmake/llama/llama-config-version.cmake
-- Installing: /llama/pkg/lib/pkgconfig/llama.pc
-- The CXX compiler identification is Clang 21.0.0
-- Detecting CXX compiler ABI info
-- Detecting CXX compiler ABI info - done
-- Check for working CXX compiler: /opt/android-ndk-r29/toolchains/llvm/prebuilt/linux-x86_64/bin/clang++ - skipped
-- Detecting CXX compile features
-- Detecting CXX compile features - done
-- Configuring done (0.1s)
-- Generating done (0.0s)
-- Build files have been written to: /tmp/jni-build
[1/2] Building CXX object CMakeFiles/llamajni.dir/llama_jni.cpp.o
[2/2] Linking CXX shared library libllamajni.so
FAILED: libllamajni.so 
: && /opt/android-ndk-r29/toolchains/llvm/prebuilt/linux-x86_64/bin/clang++ --target=aarch64-none-linux-android34 --sysroot=/opt/android-ndk-r29/toolchains/llvm/prebuilt/linux-x86_64/sysroot -fPIC -g -DANDROID -fdata-sections -ffunction-sections -funwind-tables -fstack-protector-strong -no-canonical-prefixes -D_FORTIFY_SOURCE=2 -Wformat -Werror=format-security  -static-libstdc++ -Wl,--build-id=sha1 -Wl,--no-undefined-version -Wl,--fatal-warnings -Wl,--no-undefined -Qunused-arguments   -Xlinker --dependency-file=CMakeFiles/llamajni.dir/link.d -shared -Wl,-soname,libllamajni.so -o libllamajni.so CMakeFiles/llamajni.dir/llama_jni.cpp.o  /llama/pkg/lib/libllama.so  /llama/pkg/lib/libggml.so  /opt/android-ndk-r29/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/lib/aarch64-linux-android/34/liblog.so  -latomic -lm && :
ld.lld: error: undefined symbol: ggml_backend_dev_name
>>> referenced by llama_jni.cpp:91 (/jni/llama_jni.cpp:91)
>>>               CMakeFiles/llamajni.dir/llama_jni.cpp.o:(Java_me_rerere_llamacpp_LlamaCppJni_nativeEmbedderCreate)
>>> referenced by llama_jni.cpp:45 (/jni/llama_jni.cpp:45)
>>>               CMakeFiles/llamajni.dir/llama_jni.cpp.o:((anonymous namespace)::findDevice(std::__ndk1::basic_string<char, std::__ndk1::char_traits<char>, std::__ndk1::allocator<char>> const&))
clang++: error: linker command failed with exit code 1 (use -v to see invocation)
ninja: build stopped: subcommand failed.
```

## assemble

```
(no output: the step did not run)
```

## warnings

```
Every 'w:' line of the assemble log, one per line.

(no assemble log: the assemble step did not run)
```

## schemas

```
(no output: the step did not run)
```

## publish

```
(no output: the step did not run)
```

