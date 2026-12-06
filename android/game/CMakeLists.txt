# Mini Ninjas (Xbox 360) for Android arm64-v8a: the game's translated code and game logic on the
# patched ReXGlue SDK (Vulkan, SDL3). Adapted from mini-ninjas-nx v1.0.8 (GPL-3.0, Copyright infriker),
# CMakeLists.txt. The Switch-only parts (deko3d, libnx NRO, GCC LTO/PGO, deko shader library) are not used.
cmake_minimum_required(VERSION 3.25)
project(minininjas_android LANGUAGES C CXX)

set(CMAKE_CXX_STANDARD 23)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

if(NOT ANDROID)
  message(FATAL_ERROR "Configure with the Android NDK toolchain and ANDROID_ABI=arm64-v8a")
endif()
if(NOT ANDROID_ABI STREQUAL "arm64-v8a")
  message(FATAL_ERROR "Only arm64-v8a is supported (got ${ANDROID_ABI})")
endif()

# The runtime, the GPU plugin and the game all end up in one libmain.so: position-independent code.
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

set(REXSDK_DIR "" CACHE PATH "ReXGlue SDK with android/sdk/rexglue-android.patch applied")
set(MINININJAS_SRC_DIR "" CACHE PATH "mini-ninjas-nx v1.0.8 checkout (src/, shaders/)")
set(MINININJAS_GENERATED_DIR "" CACHE PATH "Generated translation (sources.cmake, minininjas_init.h)")
foreach(var REXSDK_DIR MINININJAS_SRC_DIR MINININJAS_GENERATED_DIR)
  if(NOT EXISTS "${${var}}")
    message(FATAL_ERROR "${var} is not set or missing: '${${var}}'")
  endif()
endforeach()
if(NOT EXISTS "${MINININJAS_GENERATED_DIR}/sources.cmake")
  message(FATAL_ERROR "Generate the game first: ${MINININJAS_GENERATED_DIR}/sources.cmake is missing")
endif()

# Vulkan renderer on Android (the SDK's Xenos GPU plugin + SDL3 window). No Tracy, no perf counters
# in the release build, as in the upstream Switch build.
set(REXGLUE_PLATFORM_SWITCH OFF CACHE BOOL "" FORCE)
set(REXGLUE_USE_VULKAN ON CACHE BOOL "" FORCE)
set(REXGLUE_ENABLE_TRACY OFF CACHE BOOL "" FORCE)
set(REXGLUE_ENABLE_PERF_COUNTERS OFF CACHE BOOL "" FORCE)
add_subdirectory("${REXSDK_DIR}" rexglue-sdk)

include("${MINININJAS_GENERATED_DIR}/sources.cmake")
if(NOT GENERATED_SOURCES)
  message(FATAL_ERROR "Generated source list is empty")
endif()
set_property(DIRECTORY APPEND PROPERTY CMAKE_CONFIGURE_DEPENDS "${MINININJAS_GENERATED_DIR}/sources.cmake")

# The translated game: every generated translation unit, including the guest tables.
add_library(minininjas_recomp OBJECT ${GENERATED_SOURCES})
target_include_directories(minininjas_recomp PRIVATE
  "${MINININJAS_GENERATED_DIR}" "${MINININJAS_SRC_DIR}/src")
target_link_libraries(minininjas_recomp PRIVATE rex::runtime)
rexglue_apply_target_settings(minininjas_recomp)
if(EXISTS "${MINININJAS_GENERATED_DIR}/minininjas_pch.h")
  target_precompile_headers(minininjas_recomp PRIVATE "${MINININJAS_GENERATED_DIR}/minininjas_pch.h")
endif()

# Game logic that does not depend on the Switch GPU or heap (upstream src/).
add_library(minininjas_game OBJECT
  "${MINININJAS_SRC_DIR}/src/minininjas_native.cpp"
  "${MINININJAS_SRC_DIR}/src/minininjas_coroutines.cpp"
  "${MINININJAS_SRC_DIR}/src/minininjas_worker_barrier.cpp")
target_include_directories(minininjas_game PRIVATE
  "${MINININJAS_GENERATED_DIR}" "${MINININJAS_SRC_DIR}/src")
target_link_libraries(minininjas_game PRIVATE rex::runtime)
rexglue_apply_target_settings(minininjas_game)
set_source_files_properties("${MINININJAS_SRC_DIR}/src/minininjas_native.cpp" PROPERTIES
  COMPILE_OPTIONS "-fno-strict-aliasing;-ffp-contract=off")

# The executable of the Android app: libmain.so, loaded by SDLActivity (SDL3's default main library).
# Entry: rexglue_configure_target adds the SDL3 entry point (windowed_app_main_sdl.cpp) and rex_app.cpp.
add_library(main SHARED
  "${MINININJAS_SRC_DIR}/src/main.cpp"
  $<TARGET_OBJECTS:minininjas_recomp>
  $<TARGET_OBJECTS:minininjas_game>)
target_include_directories(main PRIVATE "${MINININJAS_GENERATED_DIR}" "${MINININJAS_SRC_DIR}/src")
target_link_libraries(main PRIVATE rex::runtime rex::ui rexgpu-xenos)
rexglue_configure_target(main)
