# MEMORY — Mini Ninjas (Xbox 360) → native Android port

Language rule (owner): project text only in Russian and English.
Правило владельца: в тексте проекта только русский и английский.

Branch / Ветка: `arena/c2bc6c48-cvb` (base `d60409f`, `main`).
Last update / Последнее обновление: 2026-12-06.

---

## 1. Task / Задача

**EN.** Build a native Android port of Xbox 360 *Mini Ninjas* through GitHub Actions workflows.
The owner's requirements (session answers, 2026-12-06):
- Target: **Mini Ninjas**. Sonic 2006 (MarathonRecomp-Android) is only a *method* reference.
- Use proven approaches and settings from other ports; do not invent new ones.
- Copy the optimisation settings **fully** (with attribution and licence kept).
- Deliver through CI (`.github/workflows/*.yml`), with the full feature list.
- Features: FPS counter; GPU/CPU info for Adreno, Mali, Helio (all CPU cores); 30 FPS (max 30) and 60 FPS (60+ as high as possible); Vulkan and OpenGL; render scale 100 % / 85 % / 75 %.

**RU.** Нативный Android-порт Xbox 360 *Mini Ninjas* через workflow GitHub Actions.
Требования владельца (ответы от 2026-12-06):
- Цель: **Mini Ninjas**. Sonic 2006 (MarathonRecomp-Android) — только *референс методов*.
- Брать проверенные подходы и настройки из других портов, новых не придумывать.
- Оптимизационные настройки переносить **полностью** (с указанием источника и лицензии).
- Сборка через CI (`.github/workflows/*.yml`), полный набор функций.
- Функции: счётчик FPS; информация о GPU/CPU для Adreno, Mali, Helio (все ядра); 30 FPS (максимум 30) и 60 FPS (60+, насколько возможно); Vulkan и OpenGL; масштаб рендера 100 % / 85 % / 75 %.

## 2. Inputs / Входные данные

| Input | Status | Notes |
|---|---|---|
| `default.xex` (Mini Ninjas, 7 712 768 bytes) | Owner shared it via Drive link. Metadata checked: `application/octet-stream`, same size. **Not in sandbox, not in git.** | It is an Xbox 360 binary, not an APK. Needed for recompilation. The repo is **public**: never commit it, never write the Drive link into the repo. |
| Shader package `minininjas_shaders.dslib` | **BLOCKED**: release host not in sandbox allow-list | Needed to run the game. Owner upload needed (private place CI can read). |
| Full ISO | Not needed (owner) | — |
| `mini-ninjas-nx` (infriker) | Reference, GPLv3, Nintendo Switch / deko3d | Recompilation SDK (ReXGlue), codegen recipe, game-specific knowledge, Switch clock measurements. |
| `MarathonRecomp-Android` (SansNope) | Reference, GPLv3, Sonic 2006, Vulkan (Plume) | Android method: OS layer, Vulkan, Mali/Adreno fixes, thread pinning, tuning settings. |
| Google Drive APKs (20 files, no ISO) | Found earlier | Not chosen; not Mini Ninjas. |

## 3. Decisions / Решения

- **Licence (decided 2026-12-06):** GPL-3.0, chosen by the owner's instruction "always choose quality". `LICENSE` (official text from GitHub API) and `THIRD_PARTY_NOTICES.md` added. Reference code (MarathonRecomp-Android, mini-ninjas-nx) is GPL-3.0 too, so copying is allowed with attribution per file.
- **Settings:** `docs/OPTIMIZATIONS.md` (catalogue from the other branch) lists each setting, source, default and status. Imported to this branch.
- **Launcher:** Java launcher skeleton (`android/`): GPU classification (Adreno/Mali/PowerVR/Helio), CPU info, FPS counter, settings model, `minininjas.toml` writer, unit tests. Imported from branch `arena/eed01942-cvb` (read-only, no branch switch).
- **CI:** `android-build.yml` runs JVM unit tests and builds a **debug APK of the launcher** as artifact `mini-ninjas-android-debug`. This changes the old rule "no test APKs" (from another project's memory); the owner asked for APK builds through workflows now.
- **Emulator pre-check:** `android-emulator-precheck.yml` + `.github/scripts/emulator-precheck.sh`. Low-memory x86_64 API 34 AVD on KVM runner, APK from https URL or repo path, install + launch + crash scan. Boot-only run `47636810161`: success.
- **Native runtime:** not started. It needs ReXGlue codegen on Linux (hours), an OS layer and a Vulkan renderer (Plume), an OpenGL ES renderer, and the shader package.

## 4. Progress / Журнал

### 2026-12-06 — session 1 (emulator pre-check)
- [x] Workflow + script for low-memory emulator; syntax checked (YAML, bash, shellcheck).
- [x] GitHub run `47636810161` (push, boot-only): success, emulator step 62 s, artifact ~300 KB. Summary text not readable from sandbox.

### 2026-12-06 — session 2 (native port via CI)
- [x] Target confirmed: Mini Ninjas; Sonic 2006 and MarathonRecomp-Android = method reference.
- [x] Imported launcher skeleton, tests, `android-build.yml`, `docs/OPTIMIZATIONS.md` from `arena/eed01942-cvb`.
- [x] Added `.gitignore` (game data, shaders, APK build output).
- [x] Added debug APK build + artifact to `android-build.yml`.
- [x] CI run `47638314818` (commit `e54db58`): unit tests and debug APK build **green**. Artifact `mini-ninjas-android-debug` uploaded.
- [x] Licence: GPL-3.0 (`LICENSE`, `THIRD_PARTY_NOTICES.md`).
- [ ] Owner: upload `default.xex` and shader package to a private place CI can read (not a public release, not git).
- [ ] Native runtime: codegen job (ReXGlue, mini-ninjas-nx patches), OS layer, Vulkan (Plume), OpenGL ES.
- [ ] Device tests (Adreno, Mali-G57, Helio, PowerVR). The sandbox cannot run them.

### 2026-12-06 — session 3 (game data via release + password secret)
- [x] Owner shared `default.zip` (7 710 873 bytes, application/zip) on Drive. Metadata only was read. Drive is not used by CI.
- [x] Added `.github/workflows/game-data-check.yml`: checks secret `MN_Password`, downloads the release asset, extracts with 7z, verifies `default.xex` SHA-256. Never prints the password or the game file; never uploads it as artifact.
- [x] (resolved) Run `47641211054`: failed at "Secret MN_Password is missing or empty" — the Actions run cannot see the secret. Owner to check it is a repository secret (Settings → Secrets and variables → Actions → Repository secrets), not an environment or Codespaces secret.
- [x] Run `47642869131` (after the owner added `MN_Password` to the repository): secret check **passed**. Download step fails because release `game-data-v1` does not exist yet.
- [x] Owner created release `game-data-v1` with `default.zip` (7 710 873 bytes).
- [x] Run `47643368350` **green**: secret present, archive extracted with `MN_Password`, `default.xex` SHA-256 matches `2747afb1…bdce6`. Fix in `f11c8a3`: default tag/asset when the run is a push (inputs are empty there).
- Note: the password was pasted in chat once. Treat it as exposed; change it if reused.

### 2026-12-06 — session 6 (Android SDK probe, patch)
- [x] Archive password rotated by the user. CI check `game-data-check` on `6c9056f` (run `47652808364`) **success**: the current `MN_Password` opens the archive and `default.xex` matches.
- [x] Decision (quality): native runtime = ReXGlue SDK on Vulkan (the SDK has Vulkan; no OpenGL backend exists in the SDK), windowing and input through SDL3 (supports Android). Shader package: fetched from upstream release with SHA-256 check, no re-upload.
- [x] `android-sdk-probe.yml`: NDK 29.0.14206865, SDK `678f3ff` (no Switch patches) + `android/sdk/rexglue-android.patch` (SHA-256 in `SHA256SUMS`). Configure and build of rexcore, rexfilesystem, rexinput, rexaudio, rexui, rexgpu-xenos, rexruntime for arm64-v8a with Vulkan: **success** on run `47656248598` (commit `29984ff`). The runtime library links, but NOTHING IS RUN yet.
- Patch contents: `surface_android.h/.cpp` (AndroidNativeWindowSurface); `window_sdl.cpp` takes ANativeWindow from SDL; no X11/Wayland pkg-config for Android; fibers use `fiber_switch.cpp` (AArch64 asm) because bionic has no ucontext; `main_android.h/.cpp` (GetAndroidApiLevel via ro.build.version.sdk); robust mutexes off on Android; no -lpthread/-lrt; `filesystem_android.cpp` (content:// via ContentResolver over JNI, JNI_GetCreatedJavaVMs via dlsym).
- Tooling notes: workflow push triggers must include `android/sdk/**`; artifacts and logs are not downloadable from the sandbox; read errors via annotations (`probe-errors`, `probe-failed-targets`, `probe-configure`).
- Not done: game code (generated C++ for the game) is not yet compiled for Android; no Android app glue (SDL Activity, JNI entry into `windowed_app_main_sdl`); no FPS/GPU info UI; no 30/60 FPS or render-scale wiring; no OpenGL backend (needs new work); no device or emulator run of the runtime.

### 2026-12-06 — session 5 (reference toolchain, shader package)
- [x] Codegen fixed in `8d07abc` (`[ [` typo gone). Run `47644376711` on `8d07abc`: all steps green (prepare-sdk, build-host, generate).
- [x] Reference toolchain (MarathonRecomp-Android `323ed5f`) run `47650937597`: success on `windows-2025`. Official LLVM 19.1.7 x64 archive in `C:\LLVM19`, MSVC 14.44.x toolset (MSVC 14.52 needs Clang 22+). Host tools built with `Build-HostTools.ps1`. The 32-bit installer and Chocolatey LLVM are not used.
- [x] Shader package found: upstream release `infriker/mini-ninjas-nx` v1.0.8, `mini-ninjas-runtime.zip` (SHA-256 checked against upstream `SHA256SUMS.txt`). It contains `minininjas_shaders.dslib` with SHA-256 `9f9f3a51…5938cb` (matches the required hash), `minininjas.toml`, `shadercache_dksh.bin` (Switch deko3d cache, not usable on Android), and `LICENSES/` + `NOTICE`. 26 files. Run `47651533503` (`shader-package-check.yml`) confirms this. Source is a public GPL-3.0 release, so CI can fetch it without a new upload.
- Note: job logs are not downloadable from the sandbox (EOF). Read results through `check-runs/<job>/annotations` (`::notice::` with `%0A`).

### 2026-12-06 — session 4 (codegen in CI)
- [x] Licence GPL-3.0 chosen (quality option); `LICENSE`, `THIRD_PARTY_NOTICES.md` added.
- [x] `.github/workflows/codegen.yml`: verified `default.xex` (SHA-256 `2747afb1…bdce6`) from release `game-data-v1`, pinned mini-ninjas-nx `v1.0.8` = commit `7c83f00`, upstream `tools/Dockerfile`, then `prepare-sdk.sh` (SDK `678f3ff` + 13 patches, checksummed), `build-host.sh` (host `rexglue`, Vulkan ON), `generate.sh` (codegen + coroutine patch + perf pass).
- [x] Run `47644376711`: all steps green in 5m44s. Generated C++ stays on the runner and is not uploaded (it is derived from the game).
- Finding: the SDK host build already enables Vulkan (`REXGLUE_USE_VULKAN=ON`). That is the most likely starting point for the Android renderer, not a full rewrite.
- Risk: the SDK fork (`nx-mod/rexglue-sdk-nx`) and mini-ninjas-nx target Switch (libnx, deko3d). The Android runtime is not started.

## 5. Blockers / Блокеры

- **B1.** Licence choice (GPL-3.0 vs re-implement). Blocks copying reference code.
- **B2.** `default.xex` is in release `game-data-v1` (password-protected, CI verified). The shader package is in the public upstream release (`mini-ninjas-runtime.zip`, CI verified). Drive is not used by CI.
- **B3.** No NDK, no device, no KVM in the sandbox. Only CI can build and boot.
- **B4.** Native runtime not started. It is the biggest part.
- **B5.** CI job logs are not downloadable from the sandbox (results-receiver host blocked). Use `gh run view`, job steps and artifacts sizes.

## 6. Next steps / Следующие шаги

1. Done: CI green (`47638314818`).
2. Owner decisions: licence (B1), private location for `default.xex` and shader pack (B2).
3. Done: codegen job in CI (`codegen.yml`, run `47644376711`). Done: reference toolchain (`47650937597`), shader package check (`47651533503`).
4. Port the OS layer and Vulkan renderer from the reference method; connect generated code.
5. Add OpenGL ES renderer as the second option.
6. Then device tests; owner sends `log.txt` (FPS, GPU string, SoC) for each device.

## 7. Known facts / Известные факты

- Sandbox: 2 vCPU, ~3.9 GB RAM, no KVM, no Java/SDK/NDK, no adb. Outbound: github.com, api.github.com, codeload, registry.npmjs.org, pypi.org, files.pythonhosted.org.
- `INurasI/Cvb` is **public**. Anything pushed stays in history after deletion.
- Reference numbers (MarathonRecomp-Android, Pixel 7 Pro / POCO F5) are **their** measurements, not ours. Nothing is measured on our app yet.
- Helio: no reference port has a Helio-specific path; detection is by SoC string + GPU renderer (`GpuProfile`).

## 8. Session 7 (2026-12-06): Android app build / Сессия 7

- Done: the game's Android build compiles and links. Game probe run `47662021053` on `6f32777`: `build exit=0`, `[889/890]`, `failed targets: none`, `no compiler errors`, and the debug APK assembles (Gradle steps succeed). `libmain.so` = runtime (static) + game + SDL3 entry.
- SDK patch `android/sdk/rexglue-android.patch` (SHA in `SHA256SUMS`) now also: runtime and GPU plugin static on Android; `SDL_main` exported on Android; in-library app lookup (`WindowedApp::GetSoleCreator`); no install/export on Android (`CMakeLists.txt` `PROJECT_IS_TOP_LEVEL AND NOT ANDROID`).
- Upstream game patch `android/game/patches/mini-ninjas-nx-android.patch` (SHA in `SHA256SUMS`), applied in CI on `mini-ninjas-nx` v1.0.8: no deko3d graphics on Android, data root from `MININJAS_GAME_ROOT`, Switch-only hooks guarded (`EnableBuiltinOverlays`, `input_service_shortcuts`).
- Lesson: the pinned clean SDK lacks some hooks that upstream adds via Switch patches (`rexglue-nx.patch`). Any upstream API used on Android must be checked against the clean SDK, not assumed.
- Lesson: `gh run list` filtered by a name must match the workflow `name:` field. A name change breaks it. Filter by `headSha` and check the workflow name.
- Open: the APK is NOT uploaded. It contains game-derived native code (`libmain.so`). Only the user can decide on a protected channel (see Task). Not run on a device. Game files (`default.xex`, shaders) are not yet in the APK path. The FPS/GPU UI, 30/60 FPS and render scale are not wired to the native build.

### Session 7, later: ISO in place / сессия 7, позже: ISO на месте

- Decision (user, 2026-12-06): the player picks the game disc image (ISO) on the device; the app reads it in place through a `content://` URI (SAF), never copies it. The APK does NOT contain `default.zip` any more (the earlier "encrypted archive in APK" plan is dropped).
- Decision (user): the APK ships as a zip encrypted with the MN_Password secret (AES-256), as the prerelease asset `mini-ninjas-android-debug.zip` of release `game-build-v1` (uploaded with `--clobber` on each successful build).
- SDK patch: `DiscImageDevice` maps `content://` via `OpenForAndroidContentUri`; `Runtime::SetupVfs` mounts a disc image (file or URI) as GDFX at `\Device\Harddisk0\Partition1` (game:/d:), read-only.
- Game patch: `OnConfigurePaths` reads `MININJAS_GAME_IMAGE` (image) and `MININJAS_GAME_ROOT` (writable app folder for user data, cache and `minininjas.toml`).
- Launcher: "Choose game disc image (ISO)" via ACTION_OPEN_DOCUMENT, persistable read permission, URI passed to `MiniNinjasActivity` as an intent extra.
- Verified in CI: run `47665068469` on `c30b32c`: `build exit=0`, `[889/890]`, `failed targets: none`, encrypted zip uploaded.
- Not verified: on a device (ISO read, boot, rendering). Not done: in-game FPS counter, 30/60 FPS limiter, render scale and renderer switch are not implemented natively (the `minininjas_*` keys from `MiniNinjasToml` have no native cvars yet, except the four tuning cvars in `main.cpp`), GPU/CPU info is only in the launcher, optimisation settings from MarathonRecomp-Android are not wired.
- Risk: the native code is generated from `default.xex` SHA-256 `2747afb1…`. A different disc revision can crash silently. A check of the ISO's `default.xex` is not implemented yet.

## 9. Session 8 (2026-12-06): Android launcher settings → native / сессия 8: настройки лаунчера → нативный код

- Found: the launcher already has the settings UI (`MainActivity`: FPS 30/60, scale 100/85/75, renderer, FPS counter) and writes `minininjas.toml` to `<external>/MiniNinjas`, the same folder the game reads as `config_path` (`MININJAS_GAME_ROOT`). `LoadConfig` runs in `SetupEnvironment`, before `OnPreSetup`, so the toml keys are cvars with no extra mapping.
- SDK (`android/sdk/rexglue-android.patch`): `frame_limit_fps` cvar (0 = off) and `CommandProcessor::PaceSwap()` before `IssueSwap` (VdSwap). Sleeps to a fixed schedule; a stall of more than a frame restarts the schedule, no catch-up burst. `show_debug_overlay` cvar: the SDK `DebugOverlayDialog` shows from start (F3 still toggles). Off by default.
- Game (`android/game/patches/mini-ninjas-nx-android.patch`), `__ANDROID__` only: cvars `minininjas_fps_limit`, `minininjas_render_scale`, `minininjas_renderer`, `minininjas_show_fps` in `main.cpp`, declared in `minininjas_app.h`. `OnPreSetup` maps the first two to `frame_limit_fps` and `show_debug_overlay`. Warns in the log for renderer `opengles` and scale != 100.
- Do not duplicate `minininjas_fps_limit`: `src/minininjas_gpu.cpp` already defines it for Switch (`minininjas::FrameLimiter`). That file is not in the Android `CMakeLists`, so there is no clash. The Switch limiter lives on the deko3d path and is not reused.
- Not done: render scale 85/75 (SDK `resolution_scale` is an int; needs a fractional scale in the SDK). OpenGL ES (deferred; the launcher label says so).
- Not verified: on a device. Built only by CI (no cmake in the sandbox).
- Lesson: `git diff` skips untracked files. Use `git add -N` before generating a patch that adds files, then check the `new file` count against the old patch.
- Lesson: after regenerating a patch, copy and re-hash the repo file. Earlier this session an incomplete patch was copied into the repo and only caught by a later check.
- Decision (user, 2026-12-06, "choose the quality options"): archive stays zip with AES-256 (`7z -tzip -mem=AES256`, verified with `7z t`). Render scale 85/75 % and OpenGL ES are shown but disabled and labelled "not implemented yet". Recommendations use 100 % and Vulkan for every tier; FPS still follows the tier. Saved unimplemented values are replaced by `PortSettings.applicable()`. Reason: a fractional SDK render scale touches the render targets, viewport/scissor, texture cache and shader constants, and cannot be verified without a device.
- CI: the game probe now has a gate step after the report that fails when `build exit != 0`. The build step keeps `continue-on-error` only so the diagnostics run. Verified: run `47675009794` on `32d3eb7`: success, `build exit=0`, `[889/890]`, zip `68610723` bytes. Unit tests run `47673371861` on `a4f4c15`: success.
