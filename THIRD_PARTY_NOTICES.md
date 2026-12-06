# Third-party notices / Уведомления о сторонних компонентах

This project is licensed under GPL-3.0 (see `LICENSE`).
Этот проект распространяется под GPL-3.0 (см. `LICENSE`).

## Reference projects / Проекты-референсы

| Project | Licence | Used for / Используется для | Where it is copied |
|---|---|---|---|
| [SansNope/MarathonRecomp-Android](https://github.com/SansNope/MarathonRecomp-Android) | GPL-3.0 | Android port methods, tuning settings, Mali/Adreno fixes, thread pinning, render-pass optimisations | `docs/OPTIMIZATIONS.md` (values and descriptions); code copied later will be listed here with file paths |
| [infriker/mini-ninjas-nx](https://github.com/infriker/mini-ninjas-nx) | GPL-3.0 | Mini Ninjas recompilation recipe, game-specific tuning, codegen patches | `docs/OPTIMIZATIONS.md`; code copied later will be listed here with file paths |
| [nx-mod/rexglue-sdk-nx](https://github.com/nx-mod/rexglue-sdk-nx) | see upstream | ReXGlue SDK used for recompilation (to be fetched at a pinned commit in CI) | not copied; fetched at build time |

### ReXGlue SDK Android patch

`android/sdk/rexglue-android.patch` changes files of the ReXGlue SDK at commit `678f3ff` (BSD-3-Clause; Copyright (c) 2026 Tom Clay; portions derived from Xenia, Copyright (c) 2022 Ben Vanik and the Xenia project contributors). The patch keeps the existing copyright headers and adds Android support: ANativeWindow surface, AArch64 fibers, device API level, `content://` file access, and CMake without X11/Wayland/pthread/rt for Android. The SDK itself is fetched at build time, not copied into this repository.

Rule / Правило: every copied file gets a header comment with its origin (repository, commit, path) and keeps the original copyright notice.
Каждый скопированный файл получает заголовок с источником (репозиторий, коммит, путь) и сохраняет исходное уведомление об авторских правах.

## Runtime and tools / Среда и инструменты

- Android SDK / NDK, Gradle, JUnit (Apache-2.0 / EPL) — build tools, not redistributed.
- Vulkan (Plume, from the reference project) — licence as in the reference project, listed when copied.

## Game data / Игровые данные

Game files (`default.xex`, shader packages) are **not** part of this project and are not redistributed in the source tree. Game data is provided by the user and checked by SHA-256 in CI.
Игровые файлы (`default.xex`, пакеты шейдеров) **не** входят в проект и не распространяются в дереве исходников. Их предоставляет пользователь, CI проверяет SHA-256.
