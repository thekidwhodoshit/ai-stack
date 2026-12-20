cmake_minimum_required(VERSION 3.22.1)
project(llamajni CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Install prefix of the llama.cpp build (built with the snapdragon preset in the same toolchain
# image); the bridge only links llama + ggml, the backends live beside them.
set(LLAMA_PKG "" CACHE PATH "install prefix of the llama.cpp build")

add_library(llamajni SHARED llama_jni.cpp)

target_include_directories(llamajni PRIVATE ${LLAMA_PKG}/include)

find_library(ANDROID_LOG_LIB log)

target_link_libraries(llamajni PRIVATE
    ${LLAMA_PKG}/lib/libllama.so
    ${LLAMA_PKG}/lib/libggml.so
    ${ANDROID_LOG_LIB})
