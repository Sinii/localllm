cmake_minimum_required(VERSION 3.22.1)

project("llama-android")

# Use the locally vendored llama.cpp checkout
set(LLAMA_CPP_DIR ${CMAKE_SOURCE_DIR}/../../../../third_party/llama.cpp-android)

if (NOT EXISTS ${LLAMA_CPP_DIR}/CMakeLists.txt)
    message(FATAL_ERROR "llama.cpp source not found at ${LLAMA_CPP_DIR}")
endif()

add_subdirectory(${LLAMA_CPP_DIR} ${CMAKE_BINARY_DIR}/llama)

add_library(${CMAKE_PROJECT_NAME} SHARED
    llama-android.cpp
)

target_include_directories(${CMAKE_PROJECT_NAME}
    PRIVATE
        ${LLAMA_CPP_DIR}
        ${LLAMA_CPP_DIR}/common
)

target_link_libraries(${CMAKE_PROJECT_NAME}
    PUBLIC
        llama
        common
        android
        log
)

