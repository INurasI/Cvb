# Cvb — Mini Ninjas (Xbox 360) → native Android port

**Status: early development / Статус: ранняя разработка.**
Playable build does not exist yet. See [MEMORY.md](MEMORY.md) for the full progress log.
Playable build пока не создан. Полный журнал прогресса — в [MEMORY.md](MEMORY.md).

## English

Goal: a native Android port (not an emulator) of *Mini Ninjas* for Xbox 360, based on static
recompilation of `default.xex`. The recompilation source is
[infriker/mini-ninjas-nx](https://github.com/infriker/mini-ninjas-nx) (Switch port, ReXGlue).
Android approaches are taken from [SansNope/MarathonRecomp-Android](https://github.com/SansNope/MarathonRecomp-Android).

What is in the repository now:

- `android/` — Gradle project of the launcher (Android 10+, API 29+):
  - device card: GPU, SoC brand (Qualcomm, MediaTek Helio, Exynos), GPU tier, CPU clusters, RAM, Vulkan level;
  - options: frame rate **30** (cap 30) or **60** (target 60, uncapped above); render scale **100 / 85 / 75 %**;
    graphics API **Vulkan** (default) or **OpenGL ES** (not implemented yet); FPS counter on/off;
  - writes `minininjas.toml` (`minininjas_fps_limit`, `minininjas_render_scale`, `minininjas_renderer`, `minininjas_show_fps`).
- `.github/workflows/android-build.yml` — JVM unit tests only. The project owner does not want test APKs, so CI builds none.
- `docs/OPTIMIZATIONS.md` — tuning settings copied from MarathonRecomp-Android and mini-ninjas-nx, with sources and status.

What is **not** in the repository: game files, ISO, shader packages, the native runtime, the Vulkan
renderer and the OpenGL ES renderer. The owner's game files stay outside git.

Run the launcher unit tests (CI does this automatically): `cd android && gradle :app:testDebugUnitTest`.

Measured FPS on real devices: **none yet.** Recommended settings are starting points, not results.

## Русский

Цель: нативный Android-порт (не эмулятор) Mini Ninjas с Xbox 360 на основе статической рекомпиляции
`default.xex`. Источник рекомпиляции — [infriker/mini-ninjas-nx](https://github.com/infriker/mini-ninjas-nx)
(порт на Switch, ReXGlue). Подходы для Android взяты из [SansNope/MarathonRecomp-Android](https://github.com/SansNope/MarathonRecomp-Android).

Что уже есть в репозитории:

- `android/` — Gradle-проект лаунчера (Android 10+, API 29+):
  - карточка устройства: GPU, бренд SoC (Qualcomm, MediaTek Helio, Exynos), класс GPU, кластеры CPU, RAM, уровень Vulkan;
  - настройки: частота кадров **30** (ограничение 30) или **60** (цель 60, выше — без ограничения);
    масштаб рендера **100 / 85 / 75 %**; API **Vulkan** (по умолчанию) или **OpenGL ES** (пока не реализовано);
    счётчик FPS вкл/выкл;
  - сохраняет `minininjas.toml` (`minininjas_fps_limit`, `minininjas_render_scale`, `minininjas_renderer`, `minininjas_show_fps`).
- `.github/workflows/android-build.yml` — только JVM-тесты. Тестовые APK не собираются по требованию владельца.
- `docs/OPTIMIZATIONS.md` — настройки оптимизации, скопированные из MarathonRecomp-Android и mini-ninjas-nx, с источниками и статусом.

Чего в репозитории **нет**: игровых файлов, ISO, shader-пакетов, нативного рантайма, Vulkan- и OpenGL ES-рендерера.
Файлы игры владельца остаются вне git.

Замеры FPS на реальных устройствах: **пока нет.** Рекомендуемые настройки — стартовые точки, а не результаты.
