# aistack

- run: 50588428497, attempt 1
- at: 2026-12-20T06:18:04Z
- commit: 869bfa2d25eb5860b2021ca8010a1da6a11806cc
- result: success

## resolve

```
upstream base:   3.4.0
upstream newest: 3.4.0
version code: 503
version name: 3.4.0-503
release tag:  aistack/503
```

## signing

```
signing key restored
```

## gservices

```
placeholder written; package_name must match the applicationId (dev.aistack) or the google-services plugin fails
```

## llama

```
[18/46] Building C object CMakeFiles/ggml-htp-v85.dir/glu-ops.c.obj
[19/46] Building C object CMakeFiles/ggml-htp-v85.dir/set-rows-ops.c.obj
[20/46] Building C object CMakeFiles/ggml-htp-v85.dir/get-rows-ops.c.obj
[21/46] Building C object CMakeFiles/ggml-htp-v85.dir/gather-rows.c.obj
[22/46] Building C object CMakeFiles/ggml-htp-v85.dir/repeat-ops.c.obj
[23/46] Building C object CMakeFiles/ggml-htp-v85.dir/cpy-ops.c.obj
[24/46] Building C object CMakeFiles/ggml-htp-v85.dir/cumsum-ops.c.obj
[25/46] Building C object CMakeFiles/ggml-htp-v85.dir/unary-ops.c.obj
[26/46] Building C object CMakeFiles/ggml-htp-v85.dir/top-k-mask-ops.c.obj
[27/46] Building C object CMakeFiles/ggml-htp-v85.dir/fill-ops.c.obj
[28/46] Building C object CMakeFiles/ggml-htp-v85.dir/ssm-conv.c.obj
[29/46] Building C object CMakeFiles/ggml-htp-v85.dir/ssm-scan-ops.c.obj
[30/46] Building C object CMakeFiles/ggml-htp-v85.dir/timestep-ops.c.obj
[31/46] Building C object CMakeFiles/ggml-htp-v85.dir/diag-ops.c.obj
[32/46] Building C object CMakeFiles/ggml-htp-v85.dir/matmul-hmx-w8a8.c.obj
[33/46] Building C object CMakeFiles/ggml-htp-v85.dir/solve-tri-ops.c.obj
[34/46] Building C object CMakeFiles/ggml-htp-v85.dir/pad-ops.c.obj
[35/46] Building C object CMakeFiles/ggml-htp-v85.dir/concat-ops.c.obj
[36/46] Building C object CMakeFiles/ggml-htp-v85.dir/roll-ops.c.obj
[37/46] Building C object CMakeFiles/ggml-htp-v85.dir/pool-ops.c.obj
[38/46] Building C object CMakeFiles/ggml-htp-v85.dir/conv2d-dw-ops.c.obj
[39/46] Building C object CMakeFiles/ggml-htp-v85.dir/im2col-ops.c.obj
[40/46] Building C object CMakeFiles/ggml-htp-v85.dir/argsort-ops.c.obj
[41/46] Building C object CMakeFiles/ggml-htp-v85.dir/upscale-ops.c.obj
[42/46] Building C object CMakeFiles/ggml-htp-v85.dir/conv2d-ops.c.obj
[43/46] Building C object CMakeFiles/ggml-htp-v85.dir/allreduce-ops.c.obj
[44/46] Building C object CMakeFiles/ggml-htp-v85.dir/lightning-indexer-ops.c.obj
[45/46] Building C object CMakeFiles/ggml-htp-v85.dir/dsv4-hc-ops.c.obj
[46/46] Linking C shared library libggml-htp-v85.so
Adding SWIV section libggml-htp-v85.so
[295/495] Performing install step for 'htp-v85'
[0/1] Install the project...
-- Install configuration: "Release"
-- Installing: /llama/build-snapdragon/ggml/src/ggml-hexagon/libggml-htp-v85.so
[296/495] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/recurrent.cpp.o
[297/495] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/example.cpp.o
[298/495] Building CXX object tests/CMakeFiles/test-backend-allreduce.dir/test-backend-allreduce.cpp.o
[299/495] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/attention.cpp.o
[300/495] Building CXX object tests/CMakeFiles/test-sleep.dir/test-sleep.cpp.o
[301/495] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/fusion.cpp.o
[302/495] Building CXX object tests/CMakeFiles/test-backend-ops.dir/test-backend-ops/other.cpp.o
[303/495] Building CXX object tests/CMakeFiles/test-llama-mmap.dir/__/src/llama-impl.cpp.o
[304/495] Building CXX object tests/CMakeFiles/test-backend-sched.dir/test-backend-sched.cpp.o
[305/495] Building CXX object tests/CMakeFiles/test-llama-mmap.dir/test-llama-mmap.cpp.o
[306/495] Building CXX object tests/CMakeFiles/test-tiled-mulmat.dir/test-tiled-mulmat.cpp.o
[307/495] Building CXX object tests/CMakeFiles/test-moe-cache-ops.dir/test-moe-cache-ops.cpp.o
[308/495] Building CXX object tests/CMakeFiles/test-llama-mmap.dir/__/src/llama-mmap.cpp.o
[309/495] Building CXX object tests/CMakeFiles/test-model-load-cancel.dir/test-model-load-cancel.cpp.o
[310/495] Building CXX object tests/CMakeFiles/test-autorelease.dir/test-autorelease.cpp.o
[311/495] Building CXX object tests/CMakeFiles/test-barrier.dir/test-barrier.cpp.o
[312/495] Building CXX object tests/CMakeFiles/test-quantize-fns.dir/test-quantize-fns.cpp.o
[313/495] Building CXX object tests/CMakeFiles/test-quantize-perf.dir/test-quantize-perf.cpp.o
[314/495] Building CXX object tests/CMakeFiles/test-rope.dir/test-rope.cpp.o
[315/495] Building CXX object tests/CMakeFiles/test-col2im-1d.dir/test-col2im-1d.cpp.o
[316/495] Building C object tests/CMakeFiles/test-mtmd-c-api.dir/test-mtmd-c-api.c.o
[317/495] Building CXX object tests/CMakeFiles/test-conv-1d.dir/test-conv-1d.cpp.o
[318/495] Building CXX object tests/CMakeFiles/test-gelu-quick.dir/test-gelu-quick.cpp.o
[319/495] Building C object tests/CMakeFiles/test-c.dir/test-c.c.o
[320/495] Building CXX object tests/CMakeFiles/test-backend-sampler.dir/test-backend-sampler.cpp.o
[321/495] Building CXX object tests/CMakeFiles/test-gguf.dir/test-gguf.cpp.o
[322/495] Building CXX object tests/CMakeFiles/test-alloc.dir/test-alloc.cpp.o
[323/495] Building CXX object tests/CMakeFiles/test-backend-tensor.dir/test-backend-tensor.cpp.o
[324/495] Building CXX object examples/batched/CMakeFiles/llama-batched.dir/batched.cpp.o
[325/495] Building CXX object tests/CMakeFiles/test-export-graph-ops.dir/test-export-graph-ops.cpp.o
[326/495] Building CXX object examples/embedding/CMakeFiles/llama-embedding.dir/embedding.cpp.o
[327/495] Building CXX object examples/debug/CMakeFiles/llama-debug.dir/debug.cpp.o
[328/495] Building CXX object examples/eval-callback/CMakeFiles/llama-eval-callback.dir/eval-callback.cpp.o
[329/495] Building CXX object tests/CMakeFiles/test-mtmd-impl.dir/test-mtmd-impl.cpp.o
[330/495] Building CXX object examples/gguf-hash/CMakeFiles/llama-gguf-hash.dir/gguf-hash.cpp.o
[331/495] Building CXX object examples/gguf/CMakeFiles/llama-gguf.dir/gguf.cpp.o
[332/495] Building CXX object examples/idle/CMakeFiles/llama-idle.dir/idle.cpp.o
[333/495] Building CXX object examples/lookahead/CMakeFiles/llama-lookahead.dir/lookahead.cpp.o
[334/495] Building CXX object examples/lookup/CMakeFiles/llama-lookup.dir/lookup.cpp.o
[335/495] Building CXX object tests/CMakeFiles/test-mtmd-model.dir/test-mtmd-model.cpp.o
[336/495] Building CXX object examples/lookup/CMakeFiles/llama-lookup-merge.dir/lookup-merge.cpp.o
[337/495] Building CXX object examples/lookup/CMakeFiles/llama-lookup-create.dir/lookup-create.cpp.o
[338/495] Building CXX object examples/lookup/CMakeFiles/llama-lookup-stats.dir/lookup-stats.cpp.o
[339/495] Building CXX object examples/passkey/CMakeFiles/llama-passkey.dir/passkey.cpp.o
[340/495] Building CXX object examples/parallel/CMakeFiles/llama-parallel.dir/parallel.cpp.o
[341/495] Building CXX object examples/simple/CMakeFiles/llama-simple.dir/simple.cpp.o
[342/495] Building CXX object examples/retrieval/CMakeFiles/llama-retrieval.dir/retrieval.cpp.o
[343/495] Building CXX object examples/simple-chat/CMakeFiles/llama-simple-chat.dir/simple-chat.cpp.o
[344/495] Building CXX object examples/speculative-simple/CMakeFiles/llama-speculative-simple.dir/speculative-simple.cpp.o
[345/495] Linking CXX static library examples/diffusion/libllama-diffusion.a
[346/495] Building CXX object examples/training/CMakeFiles/llama-finetune.dir/finetune.cpp.o
[347/495] Building CXX object examples/gen-docs/CMakeFiles/llama-gen-docs.dir/gen-docs.cpp.o
[348/495] Building CXX object examples/speculative/CMakeFiles/llama-speculative.dir/speculative.cpp.o
[349/495] Building CXX object pocs/vdot/CMakeFiles/llama-vdot.dir/vdot.cpp.o
[350/495] Building CXX object pocs/vdot/CMakeFiles/llama-q8dot.dir/q8dot.cpp.o
[351/495] Building CXX object tools/batched-bench/CMakeFiles/llama-batched-bench.dir/main.cpp.o
[352/495] Linking CXX shared library bin/libllama-batched-bench-impl.so
[353/495] Building CXX object examples/convert-llama2c-to-ggml/CMakeFiles/llama-convert-llama2c-to-ggml.dir/convert-llama2c-to-ggml.cpp.o
[354/495] Building CXX object examples/diffusion/CMakeFiles/llama-diffusion-cli.dir/diffusion-cli.cpp.o
[355/495] Building CXX object tools/llama-bench/CMakeFiles/llama-bench.dir/main.cpp.o
[356/495] Building CXX object tools/gguf-split/CMakeFiles/llama-gguf-split.dir/gguf-split.cpp.o
[357/495] Building CXX object tools/completion/CMakeFiles/llama-completion.dir/main.cpp.o
[358/495] Linking CXX shared library bin/libllama-completion-impl.so
[359/495] Building CXX object tools/perplexity/CMakeFiles/llama-perplexity.dir/main.cpp.o
[360/495] Linking CXX shared library bin/libllama-perplexity-impl.so
[361/495] Building CXX object tools/quantize/CMakeFiles/llama-quantize.dir/main.cpp.o
[362/495] Linking CXX shared library bin/libllama-quantize-impl.so
[363/495] Building CXX object tools/cli/CMakeFiles/llama-cli.dir/main.cpp.o
[364/495] Building CXX object tools/server/CMakeFiles/llama-server.dir/main.cpp.o
[365/495] Linking CXX shared library bin/libllama-bench-impl.so
[366/495] Building CXX object tools/tokenize/CMakeFiles/llama-tokenize.dir/tokenize.cpp.o
[367/495] Building CXX object tools/mtmd/CMakeFiles/llama-llava-cli.dir/deprecation-warning.cpp.o
[368/495] Linking CXX shared library bin/libllama-cli-impl.so
[369/495] Building CXX object tools/imatrix/CMakeFiles/llama-imatrix.dir/imatrix.cpp.o
[370/495] Building CXX object tools/mtmd/CMakeFiles/llama-gemma3-cli.dir/deprecation-warning.cpp.o
[371/495] Building CXX object tools/mtmd/CMakeFiles/llama-minicpmv-cli.dir/deprecation-warning.cpp.o
[372/495] Building CXX object tools/mtmd/CMakeFiles/llama-qwen2vl-cli.dir/deprecation-warning.cpp.o
[373/495] Building CXX object tools/tts/CMakeFiles/llama-tts.dir/tts.cpp.o
[374/495] Building CXX object tools/mtmd/CMakeFiles/llama-mtmd-debug.dir/debug/mtmd-debug.cpp.o
[375/495] Linking CXX shared library bin/libllama-fit-params-impl.so
[376/495] Building CXX object tools/fit-params/CMakeFiles/llama-fit-params.dir/main.cpp.o
[377/495] Building CXX object tools/cvector-generator/CMakeFiles/llama-cvector-generator.dir/cvector-generator.cpp.o
[378/495] Building CXX object tools/mtmd/CMakeFiles/llama-mtmd-cli.dir/mtmd-cli.cpp.o
[379/495] Building CXX object tools/export-lora/CMakeFiles/llama-export-lora.dir/export-lora.cpp.o
[380/495] Building CXX object app/CMakeFiles/llama-app.dir/llama.cpp.o
[381/495] Building CXX object app/CMakeFiles/llama-app.dir/__/license.cpp.o
[382/495] Completed 'htp-v73'
[383/495] Completed 'htp-v75'
[384/495] Completed 'htp-v79'
[385/495] Completed 'htp-v81'
[386/495] Completed 'htp-v85'
[387/495] Building CXX object tools/results/CMakeFiles/llama-results.dir/results.cpp.o
[388/495] Linking CXX executable bin/test-tokenizer-0
[389/495] Building CXX object app/CMakeFiles/llama-app.dir/download.cpp.o
[390/495] Linking CXX executable bin/test-sampling
[391/495] Linking CXX executable bin/test-reasoning-budget
[392/495] Linking CXX executable bin/test-grammar-parser
[393/495] Linking CXX executable bin/test-unicode
[394/495] Linking CXX executable bin/test-llama-grammar
[395/495] Building CXX object app/CMakeFiles/llama-app.dir/service.cpp.o
[396/495] Linking CXX executable bin/test-kv-cache
[397/495] Linking CXX executable bin/test-llama-context
[398/495] Linking CXX executable bin/test-grammar-integration
[399/495] Linking CXX executable bin/test-json-schema-to-grammar
[400/495] Linking CXX executable bin/test-batch-alloc
[401/495] Linking CXX executable bin/test-gbnf-validator
[402/495] Linking CXX executable bin/test-tokenizer-1-bpe
[403/495] Linking CXX executable bin/test-tokenizer-1-spm
[404/495] Linking CXX executable bin/test-quantize-stats
[405/495] Linking CXX executable bin/test-fp8
[406/495] Linking CXX executable bin/test-speculative-rejection-sampling
[407/495] Linking CXX executable bin/test-fusion
[408/495] Linking CXX executable bin/test-llama-archs
[409/495] Linking CXX executable bin/test-chat-peg-parser
[410/495] Linking CXX executable bin/test-json-schema
[411/495] Linking CXX executable bin/test-server-component
[412/495] Linking CXX executable bin/test-chat-template
[413/495] Linking CXX executable bin/test-jinja
[414/495] Linking CXX executable bin/test-log
[415/495] Linking CXX executable bin/test-chat-analysis
[416/495] Linking CXX executable bin/test-thread-safety
[417/495] Linking CXX executable bin/test-chat-auto-parser
[418/495] Linking CXX executable bin/test-arg-parser
[419/495] Linking CXX executable bin/test-quantize-target
[420/495] Linking CXX executable bin/test-opt
[421/495] Linking CXX executable bin/test-peg-parser
[422/495] Linking CXX executable bin/test-model-resolution
[423/495] Linking CXX executable bin/test-backend-allreduce
[424/495] Linking CXX executable bin/test-sleep
[425/495] Linking CXX executable bin/test-moe-cache-ops
[426/495] Linking CXX executable bin/test-chat
[427/495] Linking CXX executable bin/test-backend-sched
[428/495] Linking CXX executable bin/test-model-load-cancel
[429/495] Linking CXX executable bin/test-tiled-mulmat
[430/495] Linking CXX executable bin/test-autorelease
[431/495] Linking CXX executable bin/test-barrier
[432/495] Linking CXX executable bin/test-quantize-fns
[433/495] Linking CXX executable bin/test-llama-mmap
[434/495] Linking CXX executable bin/test-rope
[435/495] Linking CXX executable bin/test-col2im-1d
[436/495] Linking CXX executable bin/test-conv-1d
[437/495] Linking CXX executable bin/test-quantize-perf
[438/495] Linking C executable bin/test-mtmd-c-api
[439/495] Linking CXX executable bin/test-gelu-quick
[440/495] Linking CXX executable bin/test-backend-sampler
[441/495] Linking C executable bin/test-c
[442/495] Linking CXX executable bin/test-gguf
[443/495] Linking CXX executable bin/test-alloc
[444/495] Linking CXX executable bin/test-backend-tensor
[445/495] Linking CXX executable bin/test-export-graph-ops
[446/495] Linking CXX executable bin/llama-batched
[447/495] Linking CXX executable bin/test-mtmd-impl
[448/495] Linking CXX executable bin/llama-debug
[449/495] Linking CXX executable bin/llama-embedding
[450/495] Linking CXX executable bin/llama-eval-callback
[451/495] Linking CXX executable bin/llama-gguf
[452/495] Linking CXX executable bin/llama-gguf-hash
[453/495] Linking CXX executable bin/llama-idle
[454/495] Linking CXX executable bin/llama-lookup
[455/495] Linking CXX executable bin/llama-lookahead
[456/495] Linking CXX executable bin/llama-lookup-merge
[457/495] Linking CXX executable bin/llama-lookup-create
[458/495] Linking CXX executable bin/llama-lookup-stats
[459/495] Linking CXX executable bin/llama-passkey
[460/495] Linking CXX executable bin/llama-parallel
[461/495] Linking CXX executable bin/llama-simple
[462/495] Linking CXX executable bin/llama-simple-chat
[463/495] Linking CXX executable bin/llama-retrieval
[464/495] Linking CXX executable bin/llama-speculative-simple
[465/495] Linking CXX executable bin/llama-speculative
[466/495] Linking CXX executable bin/llama-finetune
[467/495] Linking CXX executable bin/llama-gen-docs
[468/495] Linking CXX executable bin/llama-convert-llama2c-to-ggml
[469/495] Linking CXX executable bin/llama-diffusion-cli
[470/495] Linking CXX executable bin/llama-vdot
[471/495] Linking CXX executable bin/llama-q8dot
[472/495] Linking CXX executable bin/llama-batched-bench
[473/495] Linking CXX executable bin/llama-gguf-split
[474/495] Linking CXX executable bin/llama-bench
[475/495] Linking CXX executable bin/llama-completion
[476/495] Linking CXX executable bin/llama-perplexity
[477/495] Linking CXX executable bin/llama-quantize
[478/495] Linking CXX executable bin/llama-cli
[479/495] Linking CXX executable bin/llama-server
[480/495] Linking CXX executable bin/llama-tokenize
[481/495] Linking CXX executable bin/llama-tts
[482/495] Linking CXX executable bin/llama-llava-cli
[483/495] Linking CXX executable bin/llama-gemma3-cli
[484/495] Linking CXX executable bin/llama-minicpmv-cli
[485/495] Linking CXX executable bin/llama-qwen2vl-cli
[486/495] Linking CXX executable bin/llama-mtmd-cli
[487/495] Linking CXX executable bin/llama-mtmd-debug
[488/495] Linking CXX executable bin/llama-imatrix
[489/495] Linking CXX executable bin/llama-cvector-generator
[490/495] Linking CXX executable bin/llama-fit-params
[491/495] Linking CXX executable bin/llama-results
[492/495] Linking CXX executable bin/llama-export-lora
[493/495] Linking CXX executable bin/test-mtmd-model
[494/495] Linking CXX executable bin/llama
[495/495] Linking CXX executable bin/test-backend-ops
-- Install configuration: "Release"
-- Installing: /llama/pkg/lib/libggml-cpu.so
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
total 77112
-rw-r--r-- 1 runner runner  8406816 Dec 20 06:08 libggml-base.so
-rw-r--r-- 1 runner runner  5224544 Dec 20 06:08 libggml-cpu.so
-rw-r--r-- 1 runner runner 10137536 Dec 20 06:08 libggml-hexagon.so
-rw-r--r-- 1 runner runner  2050024 Dec 20 06:08 libggml-htp-v73.so
-rw-r--r-- 1 runner runner   387232 Dec 20 06:08 libggml.so
-rw-r--r-- 1 runner runner 47220912 Dec 20 06:08 libllama.so
-rwxr-xr-x 1 runner runner  5522032 Dec 20 06:08 libllamajni.so
```

## assemble

```
> Task :terminal:compileReleaseLibraryResources FROM-CACHE
> Task :ui:mapReleaseSourceSetPaths
> Task :ui:compileReleaseLibraryResources FROM-CACHE
> Task :speech:compileReleaseLibraryResources FROM-CACHE
> Task :workspace:mapReleaseSourceSetPaths
> Task :workspace:compileReleaseLibraryResources FROM-CACHE
> Task :common:bundleLibRuntimeToJarRelease
> Task :document:bundleLibRuntimeToJarRelease
> Task :material3:bundleLibRuntimeToJarRelease
> Task :mediagen:bundleLibRuntimeToJarRelease
> Task :oauth:bundleLibRuntimeToJarRelease
> Task :searchmob:bundleLibRuntimeToJarRelease
> Task :search:bundleLibRuntimeToJarRelease
> Task :terminal:bundleLibRuntimeToJarRelease
> Task :speech:bundleLibRuntimeToJarRelease
> Task :ui:bundleLibRuntimeToJarRelease
> Task :workspace:bundleLibRuntimeToJarRelease
> Task :app:extractProguardFiles
> Task :ai:processReleaseJavaRes
> Task :common:processReleaseJavaRes
> Task :document:processReleaseJavaRes
> Task :material3:processReleaseJavaRes
> Task :mediagen:processReleaseJavaRes
> Task :oauth:processReleaseJavaRes
> Task :search:processReleaseJavaRes
> Task :searchmob:processReleaseJavaRes
> Task :terminal:processReleaseJavaRes NO-SOURCE
> Task :speech:processReleaseJavaRes
> Task :ui:processReleaseJavaRes
> Task :workspace:processReleaseJavaRes
> Task :ai:generateReleaseAssets UP-TO-DATE
> Task :ai:mergeReleaseAssets
> Task :app:generateGithubReleaseAssets UP-TO-DATE
> Task :common:generateReleaseAssets UP-TO-DATE
> Task :common:mergeReleaseAssets
> Task :document:generateReleaseAssets UP-TO-DATE
> Task :document:mergeReleaseAssets
> Task :llama-cpp:generateReleaseAssets UP-TO-DATE
> Task :llama-cpp:mergeReleaseAssets
> Task :material3:generateReleaseAssets UP-TO-DATE
> Task :material3:mergeReleaseAssets
> Task :mediagen:generateReleaseAssets UP-TO-DATE
> Task :app:mergeGithubReleaseStartupProfile
> Task :oauth:generateReleaseAssets UP-TO-DATE
> Task :mediagen:mergeReleaseAssets
> Task :search:generateReleaseAssets UP-TO-DATE
> Task :oauth:mergeReleaseAssets
> Task :searchmob:generateReleaseAssets UP-TO-DATE
> Task :search:mergeReleaseAssets
> Task :speech:generateReleaseAssets UP-TO-DATE
> Task :speech:mergeReleaseAssets
> Task :terminal:generateReleaseAssets UP-TO-DATE
> Task :searchmob:mergeReleaseAssets
> Task :ui:generateReleaseAssets UP-TO-DATE
> Task :ui:mergeReleaseAssets
> Task :web:generateReleaseAssets UP-TO-DATE
> Task :workspace:generateReleaseAssets UP-TO-DATE
> Task :terminal:mergeReleaseAssets
> Task :workspace:mergeReleaseAssets
> Task :ai:extractProguardFiles
> Task :common:extractProguardFiles
> Task :common:createFullJarRelease
> Task :common:prepareLintJarForPublish
> Task :common:checkReleaseAarMetadata
> Task :common:extractDeepLinksForAarRelease FROM-CACHE
> Task :common:extractReleaseAnnotations FROM-CACHE
> Task :common:mergeReleaseConsumerProguardFiles
> Task :common:generateReleaseLintModel
> Task :common:mergeReleaseJavaResource
> Task :common:syncReleaseLibJars FROM-CACHE
> Task :common:bundleReleaseLocalLintAar
> Task :common:writeReleaseLintModelMetadata
> Task :ai:generateReleaseLintVitalModel
> Task :ai:lintVitalAnalyzeRelease FROM-CACHE
> Task :ai:prepareLintJarForPublish
> Task :ai:createFullJarRelease
> Task :ai:generateReleaseLintModel
> Task :document:extractProguardFiles
> Task :document:createFullJarRelease
> Task :document:prepareLintJarForPublish
> Task :llama-cpp:extractProguardFiles
> Task :llama-cpp:prepareLintJarForPublish
> Task :material3:createFullJarRelease
> Task :document:generateReleaseLintModel
> Task :material3:extractProguardFiles
> Task :material3:prepareLintJarForPublish
> Task :mediagen:createFullJarRelease
> Task :mediagen:extractProguardFiles
> Task :mediagen:generateReleaseLintModel
> Task :mediagen:prepareLintJarForPublish
> Task :oauth:createFullJarRelease
> Task :oauth:extractProguardFiles
> Task :material3:generateReleaseLintModel
> Task :oauth:prepareLintJarForPublish
> Task :search:createFullJarRelease
> Task :search:extractProguardFiles
> Task :searchmob:createFullJarRelease
> Task :searchmob:extractProguardFiles
> Task :oauth:generateReleaseLintModel
> Task :searchmob:prepareLintJarForPublish
> Task :search:prepareLintJarForPublish
> Task :speech:createFullJarRelease
> Task :searchmob:generateReleaseLintModel
> Task :speech:extractProguardFiles
> Task :search:generateReleaseLintModel
> Task :speech:prepareLintJarForPublish
> Task :terminal:createFullJarRelease
> Task :terminal:extractProguardFiles
> Task :terminal:generateReleaseLintModel
> Task :terminal:prepareLintJarForPublish
> Task :speech:generateReleaseLintModel
> Task :ui:createFullJarRelease
> Task :ui:prepareLintJarForPublish
> Task :ui:extractProguardFiles
> Task :web:prepareLintJarForPublish
> Task :workspace:createFullJarRelease
> Task :workspace:extractProguardFiles
> Task :workspace:generateReleaseLintModel
> Task :workspace:prepareLintJarForPublish
> Task :search:checkReleaseAarMetadata
> Task :search:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:generateReleaseLintModel
> Task :search:mergeReleaseConsumerProguardFiles
> Task :search:mergeReleaseJavaResource
> Task :ai:checkReleaseAarMetadata
> Task :ai:extractDeepLinksForAarRelease FROM-CACHE
> Task :search:extractReleaseAnnotations FROM-CACHE
> Task :ai:extractReleaseAnnotations FROM-CACHE
> Task :ai:mergeReleaseConsumerProguardFiles
> Task :search:syncReleaseLibJars FROM-CACHE
> Task :ai:mergeReleaseJavaResource
> Task :search:bundleReleaseLocalLintAar
> Task :ai:syncReleaseLibJars FROM-CACHE
> Task :ai:bundleReleaseLocalLintAar
> Task :document:checkReleaseAarMetadata
> Task :document:extractDeepLinksForAarRelease FROM-CACHE
> Task :document:extractReleaseAnnotations FROM-CACHE
> Task :document:mergeReleaseConsumerProguardFiles
> Task :speech:checkReleaseAarMetadata
> Task :speech:extractDeepLinksForAarRelease FROM-CACHE
> Task :speech:extractReleaseAnnotations FROM-CACHE
> Task :speech:mergeReleaseConsumerProguardFiles
> Task :document:mergeReleaseJavaResource
> Task :speech:mergeReleaseJavaResource
> Task :document:syncReleaseLibJars FROM-CACHE
> Task :document:bundleReleaseLocalLintAar
> Task :speech:syncReleaseLibJars FROM-CACHE
> Task :speech:bundleReleaseLocalLintAar
> Task :mediagen:checkReleaseAarMetadata
> Task :mediagen:extractDeepLinksForAarRelease FROM-CACHE
> Task :mediagen:extractReleaseAnnotations FROM-CACHE
> Task :mediagen:mergeReleaseConsumerProguardFiles
> Task :mediagen:mergeReleaseJavaResource
> Task :material3:checkReleaseAarMetadata
> Task :mediagen:syncReleaseLibJars FROM-CACHE
> Task :material3:extractDeepLinksForAarRelease FROM-CACHE
> Task :mediagen:bundleReleaseLocalLintAar
> Task :material3:extractReleaseAnnotations FROM-CACHE
> Task :material3:mergeReleaseConsumerProguardFiles
> Task :material3:mergeReleaseJavaResource
> Task :material3:syncReleaseLibJars FROM-CACHE
> Task :material3:bundleReleaseLocalLintAar
> Task :ui:checkReleaseAarMetadata
> Task :ui:extractDeepLinksForAarRelease FROM-CACHE
> Task :ui:mergeReleaseConsumerProguardFiles
> Task :ui:extractReleaseAnnotations FROM-CACHE
> Task :ui:mergeReleaseJavaResource
> Task :workspace:checkReleaseAarMetadata
> Task :workspace:extractDeepLinksForAarRelease FROM-CACHE
> Task :workspace:extractReleaseAnnotations FROM-CACHE
> Task :workspace:mergeReleaseConsumerProguardFiles
> Task :ui:syncReleaseLibJars FROM-CACHE
> Task :workspace:mergeReleaseJavaResource
> Task :workspace:syncReleaseLibJars FROM-CACHE
> Task :workspace:bundleReleaseLocalLintAar
> Task :ui:bundleReleaseLocalLintAar
> Task :llama-cpp:checkReleaseAarMetadata
> Task :llama-cpp:extractDeepLinksForAarRelease FROM-CACHE
> Task :terminal:checkReleaseAarMetadata
> Task :terminal:extractDeepLinksForAarRelease FROM-CACHE
> Task :llama-cpp:extractReleaseAnnotations
> Task :terminal:mergeReleaseConsumerProguardFiles
> Task :terminal:extractReleaseAnnotations FROM-CACHE
> Task :terminal:mergeReleaseJavaResource
> Task :oauth:checkReleaseAarMetadata
> Task :terminal:syncReleaseLibJars FROM-CACHE
> Task :oauth:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:extractReleaseAnnotations FROM-CACHE
> Task :terminal:bundleReleaseLocalLintAar
> Task :oauth:mergeReleaseConsumerProguardFiles
> Task :searchmob:checkReleaseAarMetadata
> Task :searchmob:extractDeepLinksForAarRelease FROM-CACHE
> Task :oauth:mergeReleaseJavaResource
> Task :searchmob:extractReleaseAnnotations FROM-CACHE
> Task :searchmob:mergeReleaseConsumerProguardFiles
> Task :oauth:syncReleaseLibJars FROM-CACHE
> Task :searchmob:mergeReleaseJavaResource
> Task :oauth:bundleReleaseLocalLintAar
> Task :searchmob:syncReleaseLibJars FROM-CACHE
> Task :searchmob:bundleReleaseLocalLintAar
> Task :ai:writeReleaseLintModelMetadata
> Task :common:lintVitalAnalyzeRelease FROM-CACHE
> Task :document:lintVitalAnalyzeRelease FROM-CACHE
> Task :document:writeReleaseLintModelMetadata
> Task :llama-cpp:writeReleaseLintModelMetadata
> Task :material3:writeReleaseLintModelMetadata
> Task :material3:lintVitalAnalyzeRelease FROM-CACHE
> Task :mediagen:writeReleaseLintModelMetadata
> Task :mediagen:lintVitalAnalyzeRelease FROM-CACHE
> Task :oauth:lintVitalAnalyzeRelease FROM-CACHE
> Task :oauth:writeReleaseLintModelMetadata
> Task :searchmob:writeReleaseLintModelMetadata
> Task :search:writeReleaseLintModelMetadata
> Task :searchmob:lintVitalAnalyzeRelease FROM-CACHE
> Task :search:lintVitalAnalyzeRelease FROM-CACHE
> Task :speech:writeReleaseLintModelMetadata
> Task :terminal:lintVitalAnalyzeRelease FROM-CACHE
> Task :speech:lintVitalAnalyzeRelease FROM-CACHE
> Task :terminal:writeReleaseLintModelMetadata
> Task :ui:writeReleaseLintModelMetadata
> Task :ui:lintVitalAnalyzeRelease FROM-CACHE
> Task :workspace:writeReleaseLintModelMetadata
> Task :workspace:lintVitalAnalyzeRelease FROM-CACHE
> Task :common:generateReleaseLintVitalModel
> Task :document:generateReleaseLintVitalModel
> Task :material3:generateReleaseLintVitalModel
> Task :mediagen:generateReleaseLintVitalModel
> Task :oauth:generateReleaseLintVitalModel
> Task :searchmob:generateReleaseLintVitalModel
> Task :search:generateReleaseLintVitalModel
> Task :speech:generateReleaseLintVitalModel
> Task :terminal:generateReleaseLintVitalModel
> Task :workspace:generateReleaseLintVitalModel
> Task :ui:generateReleaseLintVitalModel
> Task :app:validateSigningGithubRelease
> Task :app:writeGithubReleaseAppMetadata
> Task :app:writeGithubReleaseSigningConfigVersions
> Task :app:collectGithubReleaseDependencies
> Task :app:sdkGithubReleaseDependencyData

> Task :web:buildWebUi
[32m✓[39m 2468 modules transformed.
rendering chunks...
computing gzip size...
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size4-Regular-Dl5lxZxV.woff2        [39m[1m[2m    4.93 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size2-Regular-Dy4dx90m.woff2        [39m[1m[2m    5.21 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Size1-Regular-mCD8mA8B.woff2        [39m[1m[2m    5.47 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Caligraphic-Regular-Di6jR-x-.woff2  [39m[1m[2m    6.91 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Caligraphic-Bold-Dq_IR9rO.woff2     [39m[1m[2m    6.91 kB[22m[1m[22m
[2mbuild/client/[22m[32m.vite/manifest.json                              [39m[1m[2m    8.95 kB[22m[1m[22m[2m │ gzip:   1.17 kB[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Script-Regular-D3wIWfF6.woff2       [39m[1m[2m    9.64 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_SansSerif-Regular-DDBCnlJ7.woff2    [39m[1m[2m   10.34 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Fraktur-Regular-CTYiF6lA.woff2      [39m[1m[2m   11.32 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Fraktur-Bold-CL6g_b3V.woff2         [39m[1m[2m   11.35 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_SansSerif-Italic-C3H0VqGB.woff2     [39m[1m[2m   12.03 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_SansSerif-Bold-D1sUS0GD.woff2       [39m[1m[2m   12.22 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Typewriter-Regular-CO6r4hn1.woff2   [39m[1m[2m   13.57 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Math-BoldItalic-CZnvNsCZ.woff2      [39m[1m[2m   16.40 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Math-Italic-t53AETM-.woff2          [39m[1m[2m   16.44 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Main-BoldItalic-DxDJ3AOS.woff2      [39m[1m[2m   16.78 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Main-Italic-NWA7e6Wa.woff2          [39m[1m[2m   16.99 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Main-Bold-Cx986IdX.woff2            [39m[1m[2m   25.32 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_Main-Regular-B22Nviop.woff2         [39m[1m[2m   26.27 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[32mKaTeX_AMS-Regular-BQhdFMY1.woff2          [39m[1m[2m   28.08 kB[22m[1m[22m
[2mbuild/client/[22m[2massets/[22m[35mmermaid-GHXKKRXX-oxd61a_B.css             [39m[1m[2m   44.67 kB[22m[1m[22m[2m │ gzip:  10.51 kB[22m
[2mbuild/client/[22m[2massets/[22m[35mroot-C6ST7jYf.css                         [39m[1m[2m  116.59 kB[22m[1m[22m[2m │ gzip:  18.38 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mhome-DqnL44kG.js                          [39m[1m[2m    0.15 kB[22m[1m[22m[2m │ gzip:   0.14 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mc._id-DqnL44kG.js                         [39m[1m[2m    0.15 kB[22m[1m[22m[2m │ gzip:   0.14 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mhighlighted-body-OFNGDK62-CazFneXM.js     [39m[1m[2m    0.51 kB[22m[1m[22m[2m │ gzip:   0.35 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mroot-DA0kPhXp.js                          [39m[1m[2m   18.97 kB[22m[1m[22m[2m │ gzip:   6.39 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mindex-DA3N0fFE.js                         [39m[1m[2m  127.36 kB[22m[1m[22m[2m │ gzip:  42.81 kB[22m
[2mbuild/client/[22m[2massets/[22m[36minput-91se3s8T.js                         [39m[1m[2m  174.80 kB[22m[1m[22m[2m │ gzip:  56.00 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mentry.client-ykuVUMf8.js                  [39m[1m[2m  186.73 kB[22m[1m[22m[2m │ gzip:  59.03 kB[22m
[2mbuild/client/[22m[2massets/[22m[36mmermaid-GHXKKRXX-euOzniLJ.js              [39m[1m[33m1,354.06 kB[39m[22m[2m │ gzip: 413.62 kB[22m
[32m✓ built in 11.20s[39m
[33m
(!) Some chunks are larger than 500 kB after minification. Consider:
- Using dynamic import() to code-split the application
- Use build.rollupOptions.output.manualChunks to improve chunking: https://rollupjs.org/configuration-options/#output-manualchunks
- Adjust chunk size limit for this warning via build.chunkSizeWarningLimit.[39m
[36mvite v7.3.3 [32mbuilding ssr environment for production...[36m[39m
transforming...
[33mapp/components/ui/sonner.tsx (1:0): Error when using sourcemap for reporting an error: Can't resolve original location of error.[39m
[32m✓[39m 32 modules transformed.
rendering chunks...
[2mbuild/server/[22m[32m.vite/manifest.json               [39m[1m[2m  0.23 kB[22m[1m[22m
[2mbuild/server/[22m[2massets/[22m[35mserver-build-C6ST7jYf.css  [39m[1m[2m116.59 kB[22m[1m[22m
[2mbuild/server/[22m[36mindex.js                          [39m[1m[2m 60.43 kB[22m[1m[22m

[32m✓[39m 1 asset cleaned from React Router server build.
[2mbuild/server/assets/server-build-C6ST7jYf.css[22m

SPA Mode: Generated [1mbuild/client/index.html[22m
Removing the server build in [32m/home/runner/work/ai-stack/ai-stack/rikkahub/web-ui/build/server[39m due to ssr:false
[32m✓ built in 805ms[39m
📦 Starting build output copy...
   Source: ./build/client
   Target: ../web/src/main/resources/static
🧹 Cleaned target directory
✅ Build output copied successfully!

> Task :web:preBuild
> Task :web:preReleaseBuild
> Task :web:mergeReleaseJniLibFolders
> Task :web:mergeReleaseNativeLibs NO-SOURCE
> Task :web:generateReleaseResources FROM-CACHE
> Task :web:processReleaseNavigationResources FROM-CACHE
> Task :web:copyReleaseJniLibsProjectOnly
> Task :web:javaPreCompileRelease FROM-CACHE
> Task :web:packageReleaseResources FROM-CACHE
> Task :web:extractReleaseSupportedLocales FROM-CACHE
> Task :web:parseReleaseLocalResources FROM-CACHE
> Task :web:generateReleaseRFile FROM-CACHE
> Task :app:generateGithubReleaseLocaleConfig FROM-CACHE
> Task :web:compileReleaseKotlin FROM-CACHE
> Task :web:compileReleaseJavaWithJavac NO-SOURCE
> Task :web:mergeReleaseGeneratedProguardFiles
> Task :web:exportReleaseConsumerProguardFiles
> Task :app:processGithubReleaseNavigationResources FROM-CACHE
> Task :web:bundleLibCompileToJarRelease
> Task :web:prepareReleaseArtProfile
> Task :app:mergeGithubReleaseArtProfile
> Task :web:writeReleaseAarMetadata
> Task :app:mergeGithubReleaseNativeLibs
> Task :llama-cpp:compileReleaseKotlin
> Task :llama-cpp:compileReleaseJavaWithJavac NO-SOURCE
> Task :llama-cpp:mergeReleaseGeneratedProguardFiles
> Task :app:packageGithubReleaseResources
> Task :llama-cpp:exportReleaseConsumerProguardFiles
> Task :app:checkGithubReleaseAarMetadata
> Task :app:compileGithubReleaseNavigationResources FROM-CACHE
> Task :llama-cpp:bundleLibCompileToJarRelease
> Task :web:extractDeepLinksRelease FROM-CACHE
> Task :app:stripGithubReleaseDebugSymbols
> Task :web:processReleaseManifest FROM-CACHE
> Task :app:parseGithubReleaseLocalResources
> Task :app:generateGithubReleaseRFile FROM-CACHE
> Task :app:processGithubReleaseMainManifest
> Task :app:processGithubReleaseManifest
> Task :app:processGithubReleaseManifestForPackage
> Task :web:mapReleaseSourceSetPaths
> Task :web:compileReleaseLibraryResources FROM-CACHE
> Task :llama-cpp:bundleLibRuntimeToJarRelease
> Task :web:bundleLibRuntimeToJarRelease
> Task :llama-cpp:processReleaseJavaRes
> Task :web:processReleaseJavaRes
> Task :web:mergeReleaseAssets
> Task :app:mergeGithubReleaseAssets
> Task :app:compressGithubReleaseAssets FROM-CACHE
> Task :llama-cpp:createFullJarRelease
> Task :llama-cpp:generateReleaseLintModel
> Task :web:createFullJarRelease
> Task :web:extractProguardFiles
> Task :web:generateReleaseLintModel
> Task :web:checkReleaseAarMetadata
> Task :web:extractDeepLinksForAarRelease FROM-CACHE
> Task :web:extractReleaseAnnotations FROM-CACHE
> Task :web:mergeReleaseConsumerProguardFiles
> Task :app:extractGithubReleaseNativeSymbolTables
> Task :web:mergeReleaseJavaResource
> Task :web:syncReleaseLibJars FROM-CACHE
> Task :web:bundleReleaseLocalLintAar
> Task :llama-cpp:mergeReleaseConsumerProguardFiles
> Task :llama-cpp:mergeReleaseJavaResource
> Task :llama-cpp:syncReleaseLibJars
> Task :llama-cpp:bundleReleaseLocalLintAar
> Task :app:mergeGithubReleaseNativeDebugMetadata
> Task :web:lintVitalAnalyzeRelease FROM-CACHE
> Task :web:writeReleaseLintModelMetadata
> Task :llama-cpp:generateReleaseLintVitalModel
> Task :web:generateReleaseLintVitalModel
> Task :app:mergeGithubReleaseResources
> Task :app:processGithubReleaseResources
> Task :llama-cpp:lintVitalAnalyzeRelease
> Task :app:kspGithubReleaseKotlin
> Task :app:compileGithubReleaseKotlin
> Task :app:processGithubReleaseJavaRes
> Task :app:compileGithubReleaseJavaWithJavac
> Task :app:mergeGithubReleaseGeneratedProguardFiles
> Task :app:mergeGithubReleaseJavaResource
> Task :app:generateGithubReleaseLintVitalReportModel
> Task :app:expandGithubReleaseArtProfileWildcards
> Task :app:produceGithubReleaseComposeMapping
> Task :app:reportGithubReleaseComposeMappingErrors
> Task :app:lintVitalAnalyzeGithubRelease
> Task :app:minifyGithubReleaseWithR8
> Task :app:lintVitalReportGithubRelease
> Task :app:lintVitalGithubRelease
> Task :app:convertShrunkResourcesToBinaryGithubRelease
> Task :app:optimizeGithubReleaseResources
> Task :app:mergeGithubReleaseComposeMapping
> Task :app:compileGithubReleaseArtProfile
> Task :app:packageGithubRelease
> Task :app:assembleGithubRelease
> Task :app:createGithubReleaseApkListingFileRedirect
> Task :app:uploadCrashlyticsMappingFileGithubRelease

BUILD SUCCESSFUL in 7m 20s
589 actionable tasks: 370 executed, 219 from cache
Configuration cache entry stored.
```

## warnings

```
Every 'w:' line of the assemble log, one per line.

(none)
```

## schemas

```
no new Room schemas; main already has every exported version
```

## publish

```
https://github.com/thekidwhodoshit/ai-stack/releases/tag/aistack/503
```

