cmake_minimum_required(VERSION 3.22.1)
project(llamajni CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Install prefix of the llama.cpp build (built with the snapdragon preset in the same toolchain
# image); the bridge links llama + ggml, the backends live beside them. ggml-base is needed
# separately: libggml.so carries the registry (ggml_backend_dev_count/get) but the backend API
# (ggml_backend_dev_name) is compiled into ggml-base, and the NDK links with --no-undefined.
set(LLAMA_PKG "" CACHE PATH "install prefix of the llama.cpp build")

add_library(llamajni SHARED llama_jni.cpp)

target_include_directories(llamajni PRIVATE ${LLAMA_PKG}/include)

find_library(ANDROID_LOG_LIB log)

target_link_libraries(llamajni PRIVATE
    ${LLAMA_PKG}/lib/libllama.so
    ${LLAMA_PKG}/lib/libggml.so
    ${LLAMA_PKG}/lib/libggml-base.so
    ${ANDROID_LOG_LIB})
