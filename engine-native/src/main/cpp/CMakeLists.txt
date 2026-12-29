cmake_minimum_required(VERSION 3.22.1)
project(forja_engine LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

option(FORJA_BUILD_TESTS "Compila os testes de host do nucleo" OFF)

set(FORJA_CORE_SOURCES
    core/Engine.cpp
    render/Camera2D.cpp
    render/SpriteBatch.cpp
    scene/Scene.cpp
)

add_library(forja_core STATIC ${FORJA_CORE_SOURCES})
target_include_directories(forja_core PUBLIC ${CMAKE_CURRENT_SOURCE_DIR})
target_compile_features(forja_core PUBLIC cxx_std_17)
target_compile_options(forja_core PRIVATE -Wall -Wextra)
set_target_properties(forja_core PROPERTIES POSITION_INDEPENDENT_CODE ON)

if(ANDROID)
    add_library(forja_engine SHARED
        jni_bridge.cpp
        render/GlRenderer.cpp
    )
    target_include_directories(forja_engine PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
    target_compile_features(forja_engine PRIVATE cxx_std_17)
    target_compile_options(forja_engine PRIVATE -Wall -Wextra)
    target_link_libraries(forja_engine PRIVATE forja_core android log GLESv3)
    target_link_options(forja_engine PRIVATE "-Wl,-z,max-page-size=16384")
endif()

if(FORJA_BUILD_TESTS AND NOT ANDROID)
    add_executable(forja_core_tests
        ${CMAKE_CURRENT_SOURCE_DIR}/../../test/cpp/core_tests.cpp
    )
    target_include_directories(forja_core_tests PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
    target_compile_features(forja_core_tests PRIVATE cxx_std_17)
    target_compile_options(forja_core_tests PRIVATE -Wall -Wextra)
    target_link_libraries(forja_core_tests PRIVATE forja_core)
endif()
