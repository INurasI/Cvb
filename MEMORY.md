# MEMORY / ПАМЯТЬ — Mini Ninjas (Xbox 360) → native Android port

> Language rule from the owner: **only Russian and English** in project text.
> Правило владельца: в тексте проекта **только русский и английский**.

Last update / Последнее обновление: 2026-12-06 (branch `arena/eed01942-cvb`, base `d60409f`).

---

## 1. Task / Задача

**EN.** Build a *native* Android port (not an emulator) of Xbox 360 *Mini Ninjas*,
based on static recompilation. Requirements from the owner:

- Recompilation source: `https://github.com/infriker/mini-ninjas-nx` (ReXGlue-based).
- Android base to reuse approaches from: `https://github.com/SansNope/MarathonRecomp-Android`.
- Launcher/in-app options: FPS counter; GPU and CPU info that works for **Adreno, Mali, Helio**
  on the whole CPU; frame-rate mode **30 FPS (max 30)** and **60 FPS (60+ as high as possible)**;
  **Vulkan** and **OpenGL**; optimisation options such as render scale **100 % / 85 % / 75 %**.
- Game input: `default.xex` (owner provided it). **Full ISO is not needed.**
- Use GitHub Actions workflow YAML for builds.
- Keep this memory file up to date with full progress.
- Owner said: "do not ask me anything more, just do it".

**RU.** Сделать *нативный* Android-порт (не эмулятор) Mini Ninjas с Xbox 360 на основе
статической рекомпиляции. Требования владельца:

- Рекомпиляция: `mini-ninjas-nx` (ReXGlue).
- Опора на подходы Android-порта `MarathonRecomp-Android`.
- Настройки/счётчики в приложении: счётчик FPS; информация о GPU и CPU для **Adreno, Mali, Helio**
  (все ядра CPU); режим **30 FPS (максимум 30)** и **60 FPS (60+, насколько возможно)**;
  **Vulkan** и **OpenGL**; оптимизации, например масштаб рендера **100 % / 85 % / 75 %**.
- Файл игры: `default.xex` (передан владельцем). **Полный ISO не нужен.**
- Сборка через GitHub Actions (yml).
- Этот файл памяти должен содержать полный прогресс.

---

## 2. Inputs and their status / Входные данные и статус

| Input | Where | Status | Notes |
|---|---|---|---|
| `default.xex` | Google Drive (owner's file; ID kept out of the public repo) | **Present in Drive, NOT yet inside the sandbox** | Size **7 712 768 bytes** = exactly the supported size from mini-ninjas-nx docs. Drive md5 `45b080cfa7d75e7febc51a604b3c898f`. Required SHA-256 `2747afb17badc9832ca6fbc8d06ddb309b23205410902180b525a5373c8bdce6` (not verified yet — bytes not in sandbox). |
| `Fpl.zip` | Drive (owner's file, 21 MB) | Partial ISO files, some folders empty | Owner: **not needed**. Ignored. |
| Full ISO | — | Not found in Drive (search by name `iso`, `ninja`, `xex`, mime iso9660) and not in sandbox | Owner: **not needed**. |
| Recompilation source | `github.com/infriker/mini-ninjas-nx` | Cloned to `/home/user/ref/mini-ninjas-nx` (outside repo, not committed) | Input for ReXGlue codegen. |
| Shader package `minininjas_shaders.dslib` | Release asset of mini-ninjas-nx v1.0.8 (`mini-ninjas-runtime.zip`) | **BLOCKED**: release assets are served from `release-assets.githubusercontent.com`, which is **not** in the sandbox allow-list | Needed to *run* the game (not needed to build). Expected SHA-256 `9f9f3a51fce53fa3989099b1a3cb9cbdfc6141b80c215511979479a4fb5938cb`. |

**Important technical fact / Важный факт.** The Google Drive connector returns binary files
inline as base64 (`download_file`). The 7.7 MB `default.xex` would be ~10 MB of text inside
the chat, so the bytes were **not** pulled into the sandbox. Safe way for the owner: put
`default.xex` into a **private** GitHub Release asset of this repository (or another private
store) and let the CI workflow download it with `GITHUB_TOKEN`. Never commit game files.

**RU.** Коннектор Drive отдаёт бинарники base64 внутри чата; 7.7 МБ — это ~10 МБ текста,
поэтому файл в песочницу не перенесён. Безопасный путь: положить `default.xex` в **приватный**
GitHub Release этого репозитория и скачивать его в CI через `GITHUB_TOKEN`. Игровые файлы в git
не коммитить.

---

## 3. Reference research / Исследование референсов

### 3.1 mini-ninjas-nx (source of the game recompilation)
- Target: **Nintendo Switch** (AArch64, libnx, deko3d renderer). **Not Android.** The renderer
  (`src/minininjas_gpu.cpp`, ~1050 lines) is deko3d-specific and cannot be reused as is.
- Engine: **ReXGlue SDK** pinned at `nx-mod/rexglue-sdk-nx` commit `678f3ff20ef4229b2653410da7e8328973b2f081`,
  with 10 SHA-checked patches in `patches/` (depth bias, partial submit, audio lifetime, stack sampler...).
- Codegen: `minininjas.toml` (`[entrypoint] file_path = assets/game/default.xex`, guest function list with
  sizes), `scripts/generate.sh` (checks hash `2747afb1...`, runs `rexglue codegen`, patches coroutines,
  `optimize_codegen.cjs`). Codegen runs on **Linux x86-64** host — good for GitHub Actions.
- Game-specific knowledge worth keeping (documented, portable):
  - FPS limiter `minininjas_fps_limit` (default 30; `0` = uncapped → "60 target"). Limiter paces
    guest Swap, does not change guest time (`src/minininjas_frame_limiter.h`).
  - 1280×720, native 4× MSAA, single full-screen scene region instead of four 320-px strips.
  - Depth bias for main prepass must be the game's own bias (shadow bias broke trunk depth test).
  - Refraction coordinates fixed for full-frame scene; coroutine transition bridging; XMA loop endpoint rule.
  - Measured Switch clocks: 30 FPS ≈ 1020 MHz CPU / 307–460 MHz GPU; 60 FPS target ≈ 1785 MHz / 614 MHz.
- Runtime knobs in `resources/runtime/minininjas.toml`: `minininjas_fps_limit`, `deko_partial_submit_draws`,
  `minininjas_worker_wait`, `minininjas_local_regs`.

### 3.2 MarathonRecomp-Android (approach to copy for Android)
Read from `docs/android/TECHNICAL.md` and code. Key transferable parts:
- **Build**: PowerShell scripts on Windows, NDK 29, CMake + Ninja, vcpkg triplet `arm64-android-29-release`,
  host tools (XenonRecomp, XenosRecomp) built for the build machine. For us: do the same on Linux in CI.
- **Vulkan through Plume** (`thirdparty/plume`), RGBA back buffer, surface recreation on background,
  pre-rotation swap chain, `ANativeWindow_setFrameRate`.
- **Resolution scale** applied to scene render targets only; HUD/back buffer stay full-size
  (upstream scaled everything → cropped/enlarged HUD on phones). Verified at 60 % and 125 %.
- **Adreno**: bundled Mesa Turnip builds, driver import (`.so`/AdrenoTools `.zip`), boot recovery marker.
- **Mali / PowerVR** (no BC texture support): BC→ETC2/EAC re-encode at load (bcdec + etcpak), cached under
  XXH3 hash; fallback to RGBA. Mali fixes: descriptor sets 5→4 remap, `SV_ClipDistance` strip,
  Texture2DArray views, dense vertex locations. **Their Mali path is still untested on device (per their docs).**
- **Performance**: thread pinning to big cores (`cpu_capacity` based), ADPF session, render-pass load-op
  clears on tile GPUs, XenonRecomp group-1 options (`CTR/XER/CR` as locals), `merge_rounding_overrides`
  (FPCR writes halved CPU time on Mali-G710 test).
- **Diagnostics**: `log.txt` with GPU/driver/limits, `[fps]` line every minute, optional overlay,
  perf logs, crash report with signal + PC/LR, share-log button.
- **Launcher** (`android-apk/`): game folder via SAF, render mode, driver choice, recommended settings
  from `DeviceHardwareProfile.java` (classifies Adreno / Mali / PowerVR from GL vendor/renderer,
  SoC model, Vulkan level, RAM). Our Java launcher re-implements this classification (see §5).
- License: GPL-3.0 (same as ours).

### 3.3 What is missing in every reference / Чего нет ни в одном референсе
- **OpenGL ES backend.** Both references render with Vulkan only. The owner asked for OpenGL as a
  selectable option → must be written (large task). Currently the setting exists, but the native side is
  not implemented.
- **Helio** as a named target: MediaTek Helio SoCs use Mali-G5x/G7x or PowerVR GE8320 GPUs. No reference
  has a Helio-specific path; detection is by SoC string (`mt67xx`/`mt68xx`/`mt69xx`) + GPU renderer.
- **Mini Ninjas on Android**: no project exists. The game-specific layer must be ported from mini-ninjas-nx
  and the platform/renderer layer from MarathonRecomp-Android.

---

## 4. Architecture plan / План архитектуры

```
default.xex (private, CI secret/release)
   │  ReXGlue codegen (Linux host, from mini-ninjas-nx SDK patches)   [CI job 1]
   ▼
generated C++ (PowerPC → C++)           shader lib (dslib/SPIR-V)      [owner-provided]
   │                                         │
   ▼                                         ▼
Android native runtime  ── OS layer (copy of MarathonRecomp-Android os/android: storage, logger,
   │                       threads, audio, input)
   │                    ── Renderer:  Vulkan (Plume, from MarathonRecomp-Android)   ← default
   │                                  OpenGL ES (to be written)                      ← option
   │                    ── Options: fps limit (30 / 0=uncapped), render scale 100/85/75, FPS counter
   ▼
Android app (android/, Java/Kotlin launcher + SDL/native activity)  [this repo, now]
   - GPU/SoC classification: Adreno / Mali / PowerVR / Helio (MediaTek) / Qualcomm / Exynos
   - CPU info (all cores, big.LITTLE), RAM, Vulkan level
   - Settings → minininjas.toml (keys compatible with mini-ninjas-nx: minininjas_fps_limit, …)
```

Decisions / Решения:
- **30 FPS** → `minininjas_fps_limit = 30` (never above 30).
- **60 FPS** → `minininjas_fps_limit = 0` (uncapped; target 60, runs as high as the device allows) — same
  meaning as mini-ninjas-nx "60 FPS target".
- **Render scale** 100 / 85 / 75 % → scene targets only (MarathonRecomp-Android lesson).
- **Renderer** default Vulkan; OpenGL ES selectable but "not implemented yet" until native code exists.
- **Recommended defaults** by GPU tier (recommendation, *not* a measurement):
  HIGH (Adreno ≥650, Mali ≥G70) → 60 FPS / 100 %; MID (Adreno <650, Mali G52–G68, Helio G-series) → 30 FPS / 85 %;
  LOW / unknown (PowerVR, unknown Mali) → 30 FPS / 75 %.

---

## 5. Progress log / Журнал прогресса

### 2026-12-06 — session 1
- [x] Read repo state: `main` `d60409f` contains only `README.md` ("# Cvb").
- [x] Cloned references (outside repo): `mini-ninjas-nx` (v1.0.8, 15 commits), `MarathonRecomp-Android` (985 commits).
- [x] Read mini-ninjas-nx docs (building, installing, performance, porting) and key source files.
- [x] Read MarathonRecomp-Android `docs/android/TECHNICAL.md`, launcher `DeviceHardwareProfile.java` classification.
- [x] Google Drive connected. Identified `default.xex` (7 712 768 bytes) and `Fpl.zip` (21 MB, partial ISO → not needed).
- [x] Searched Drive for ISO: none found. Owner confirmed ISO is not needed.
- [x] Checked GitHub Release asset host: **blocked** in sandbox → shader package cannot be downloaded here.
- [ ] Transfer `default.xex` into a place the CI can read (private release asset) — **owner action** or next step.
- [x] Android launcher skeleton in `android/` with GPU/SoC classifier, settings model, toml writer, FPS counter, unit tests.
- [x] GitHub Actions workflow `.github/workflows/android-build.yml` (unit tests; APK build removed later by owner rule).
- [x] **CI verified green**: run `47629783232` (branch `arena/eed01942-cvb`, commit `0722a53`):
      JVM unit tests passed, debug APK built, artifact `mini-ninjas-android-debug` (20 KB) uploaded.
      Earlier runs `47629565782` and `47629632519` failed and were fixed:
      1. `android-actions/setup-android@v3` step failed → replaced by the SDK preinstalled on `ubuntu-24.04`.
      2. `GpuProfile.displayName()` returned `UNKNOWN` instead of `Unknown GPU` → fixed, test passes.
      3. Added `android/tools/ci_annotate.py`: failing tests/log lines are echoed as GitHub annotations,
         because job logs and artifacts are not downloadable from the sandbox (blob host blocked).
- [x] Native-free code: `GpuProfile`, `PortSettings`, `MiniNinjasToml`, `CpuInfo`, `FpsCounter` (pure Java, unit tested).
- [x] Java syntax checked with `javalang` in the sandbox; full compile and tests run in CI.
- [ ] ReXGlue codegen job in CI (needs the SDK build; long, ~hours on 2 vCPU → use GitHub large runner or self-hosted).
- [ ] Android native runtime (OS layer + Vulkan/Plume) — not started.
- [ ] OpenGL ES renderer — not started.
- [ ] On-device tests (Adreno / Mali-G57 / Helio) — impossible from the sandbox; owner must test.

### Known limits of this sandbox / Ограничения песочницы
- 2 vCPU, 3.8 GB RAM, 21 GB disk. No Java, no Android SDK/NDK, no Gradle (CI provides them).
- Outbound hosts only: github.com, codeload, api.github.com, registry.npmjs.org, pypi, files.pythonhosted.
  `release-assets.githubusercontent.com` and Google Drive download endpoints are **not** reachable.
- No Android device → no FPS, GPU or thermal measurements can be made here.

---

## 6. Rules I follow / Правила работы

0. **Owner rule (2026-12-06): never produce test APKs.** CI runs unit tests only. Do not add `assembleDebug`, APK uploads or APK artifacts.
   Правило владельца: **никогда не делать тестовые APK.** CI — только unit-тесты.
1. Never commit `default.xex`, ISO, extracted game files, or shader libraries.
2. Adaptation code: GPL-3.0 (same as MarathonRecomp-Android). Third-party code keeps its license; list it in `THIRD_PARTY_NOTICES.md` when copied.
3. Do not claim FPS numbers that were not measured on a device. Use "recommended", "target", "untested".
4. Work only on branch `arena/eed01942-cvb`.
5. Keep this file updated after each significant step.

---

### 2026-12-06 — session 2 (owner re-sent the default.xex link; asked to copy tuning from other ports)
- [x] Owner confirmed: copying optimisation settings from other ports is a good, reliable idea.
- [x] Re-checked default.xex: still only in Drive metadata; bytes not transferred (connector returns base64 inline, 7.7 MB too large).
- [x] Catalogued every tuning setting of MarathonRecomp-Android (TECHNICAL.md, Configure-Android.ps1) and mini-ninjas-nx
      (minininjas.toml, performance.md) in `docs/OPTIMIZATIONS.md`, with source, default and portability status.
- [x] `MiniNinjasToml` now writes the copied tuning defaults (worker wait, local regs, thread pinning, caches,
      ADPF, render-pass optimisations, prerotation, Mali workarounds = auto). Experimental switches stay off.
- [x] Test `tuningDefaultsMatchReferenceDefaults` added.
- [x] CI green for this change: run `47630768828` (commit `f36179c`), unit tests and debug APK passed.
- Not copied on purpose: deko3d-only keys (`deko_partial_submit_draws`, `deko_msaa_minimo_pitch_muestras`).

### Blockers right now / Текущие блокеры
- **B1. default.xex is not in the sandbox.** Drive returns binaries inline (base64); 7.7 MB is too large for the chat.
  Fix: owner uploads it to a private GitHub Release asset (or any store the CI can read with a token).
- **B2. Shader package (`minininjas_shaders.dslib`) cannot be downloaded.** Release host blocked. Needed only to run the game.
- **B3. No device, no NDK in sandbox.** FPS, GPU and thermal results cannot be measured here.
- **B4. Native runtime not started.** The biggest part: ReXGlue codegen on Linux + Android OS layer + Vulkan (Plume) + OpenGL ES.
- **B5. CI logs/artifacts not readable from the sandbox.** Work around with annotations (`ci_annotate.py`).

## 7. Next steps (ordered) / Следующие шаги

1. ~~Verify `android-build.yml` run on GitHub.~~ Done (green).
2. Owner: upload `default.xex` to a **private** Release asset `default.xex` of this repo (or tell the agent another
   secure method). CI job: check SHA-256 `2747afb1…bdce6`.
3. CI job: build host tools of ReXGlue SDK (`rexglue-sdk-nx` @ `678f3ff`, patches from mini-ninjas-nx) and run codegen.
4. Port OS layer and Vulkan renderer (Plume) from MarathonRecomp-Android; connect to generated code.
5. Add FPS counter overlay (native frame timing → JNI → Java/overlay), CPU/GPU info, render scale in renderer.
6. Implement OpenGL ES renderer path as an option.
7. Mali/Helio path: BC→ETC2 fallback and the Mali descriptor/ClipDistance fixes from MarathonRecomp-Android.
8. Owner on-device tests: report `log.txt` (FPS, GPU string, SoC) for Adreno, Mali-G57, Helio, PowerVR.

---

# Memory — RU summary / Кратко по-русски

- Цель: нативный Android-порт Mini Ninjas (Xbox 360) по рекомпиляции `mini-ninjas-nx`, опираясь на `MarathonRecomp-Android`.
- `default.xex` есть на Drive (размер совпадает с поддерживаемой версией), но в песочницу не перенесён; ISO не нужен (`Fpl.zip` — частичный, не нужен).
- Shader-пакет из релиза недоступен из песочницы (хост релизов заблокирован).
- Сделано: исследование, этот файл, Android-каркас с определением GPU (Adreno/Mali/PowerVR/Helio), настройками
  (30 / 60 FPS, масштаб 100/85/75 %, Vulkan/OpenGL, счётчик FPS), генератор `minininjas.toml`, тесты, CI-workflow.
- Не сделано: нативный рантайм, Vulkan-рендерер на Android, OpenGL ES, замеры FPS на устройствах.
- Честно: 60 FPS на Mali-G57/Helio **не подтверждён**; замеров не было.

### 2026-12-06 — session 3 (owner: never make test APKs; asked about putting the Google Drive link into YAML)
- [x] Removed the APK build step and the APK artifact upload from `android-build.yml`. CI runs JVM unit tests only.
- [ ] Earlier test-APK artifacts `mini-ninjas-android-debug` (runs 47629783232, 47630768828) still exist: the sandbox token got HTTP 403 on artifact delete. **Owner action:** delete them in GitHub → Actions → run → Artifacts, or they expire automatically.
- [x] CI after the change: run `47633259930` — unit tests passed, no APK built.
- [x] Answered: a Drive file link is not a credential, but the file is private; the CI runner cannot download it without
      Google credentials. Recommended path: owner uploads `default.xex` to a private GitHub Release of this repo (CI uses GITHUB_TOKEN).
      Alternative: a Google service account stored in a GitHub Secret, with the file shared to that account.
      The raw Drive link must not be hard-coded as a secret or copied into public places.

### 2026-12-06 — session 4 (owner: "I wrote the rules, I may change them")
- [x] Checked repository visibility: **`INurasI/Cvb` is PUBLIC** (`isPrivate = false`).
- [x] Correction to session 3 advice: a GitHub Release asset in a PUBLIC repo is downloadable by anyone. A "private release" is only private if the repository itself is private, or the asset lives in a separate private repository.
- [x] The "no game files in git" rule is the agent's own rule (this file §6, `.gitignore`), not a rule from the task. The owner may change it. Any change needs explicit owner instruction. Even then, git history keeps a pushed file after deletion.
- [ ] Owner decision needed: (a) make this repo private, (b) keep it public and use a separate private repo or Drive service account for `default.xex`.
- Unchanged blocker: `default.xex` cannot be transferred into the sandbox (connector returns base64 inline; 7.7 MB is too large).

### 2026-12-06 — session 5 (owner: "the link is already public, I just keep it")
- [x] Drive permissions checked: `default.xex` has `anyone` / `reader` (link sharing ON, discovery OFF). Anyone with the link can download it.
- [x] Owner decided to keep the link as it is. The agent does not change Drive sharing or repository visibility without an explicit instruction.
- [x] Drive file IDs removed from `MEMORY.md`, because the repository is public and an ID with open sharing is effectively the link.
- [x] The Drive link is NOT written into any YAML, script or doc in this repository.
- Open risk (owner informed): a public repository plus a link-shared game file. Recommended fix remains: make the repo private, or use a service account with the file restricted.
