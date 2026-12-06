# Optimization settings copied from reference ports / Настройки оптимизации из референсов

Status: **catalogue and defaults only. Nothing here is measured on an Android device yet.**
Статус: **каталог и значения по умолчанию. Ничего из этого пока не измерено на устройстве Android.**

Sources / Источники:
- **MR-A** — [SansNope/MarathonRecomp-Android](https://github.com/SansNope/MarathonRecomp-Android), `docs/android/TECHNICAL.md` and `android/scripts/Configure-Android.ps1` (GPLv3).
- **MN-NX** — [infriker/mini-ninjas-nx](https://github.com/infriker/mini-ninjas-nx), `resources/runtime/minininjas.toml`, `docs/performance.md`, `src/` (GPLv3).

Rule: a setting is copied only with its source named here and its licence kept. A setting proven in another port is **not** proven for Mini Ninjas until our own tests pass.
Правило: настройка копируется только с указанием источника и лицензии. Настройка, проверенная в другом порте, **не** считается проверенной для Mini Ninjas, пока не пройдены наши тесты.

## 1. Runtime settings (`minininjas.toml`, written by the launcher)

These are read by the native runtime, which is not written yet. The launcher writes them now so the file format is fixed.
Их читает нативный рантайм, которого пока нет. Лаунчер уже пишет их, чтобы формат файла был зафиксирован.

| Key / Ключ | Default here | Source | What it does / Что делает | Status / Статус |
|---|---|---|---|---|
| `minininjas_fps_limit` | `30` or `0` (from UI) | MN-NX | Pacing of guest Swap. `0` = uncapped. | Copied as-is |
| `minininjas_worker_wait` | `true` | MN-NX | Audio workers sleep instead of spinning. | Copied as-is (Switch-tested, portable idea) |
| `minininjas_local_regs` | `true` | MN-NX | PowerPC registers kept in host registers in hot routines (Dante's Inferno method). | Copied as-is |
| `minininjas_foliage_fast_alpha` | `true` | MN-NX | Grass shader alpha test before colour work. | Copied as-is; needs the Vulkan shader path |
| `minininjas_native_ramp` | `false` | MN-NX | NEON version of a VMX routine. Shipped **off** because it was slower in their test. | Copied as **off** |
| `minininjas_render_scale` | `100 / 85 / 75` (from UI) | MR-A | Scales scene render targets only; HUD and back buffer stay full size. | Copied rule (MR-A lesson) |
| `minininjas_thread_affinity` | `true` | MR-A | Pins game, render and worker threads to big cores. Used only if little cores exist and ≥3 other cores remain. | Copied as-is (Adreno and Mali/Tensor tests in MR-A) |
| `minininjas_thread_affinity_main_render` | `true` | MR-A | Main and render thread also pinned (Pixel 7 Pro tests). | Copied as-is |
| `minininjas_precise_frame_limiter` | `false` | MR-A | Sleeps until 0.5 ms before the deadline instead of 2 ms. Experiment in MR-A, so off. | Copied as **off** |
| `minininjas_pipeline_cache` | `true` | MR-A | Saves Vulkan pipeline cache to disk. | Copied as-is |
| `minininjas_texture_cache` | `true` | MR-A | Stores BC→ETC2 converted textures under an XXH3 hash. | Copied as-is; only used on GPUs without BC |
| `minininjas_performance_hint` | `true` | MR-A | ADPF session (not on all devices). | Copied as-is |
| `minininjas_render_pass_optimizations` | `true` | MR-A | Load-op clears and barrier masks for tile GPUs (Mali). | Copied as-is |
| `minininjas_prerotation` | `true` | MR-A | Swap chain pre-rotation for portrait panels. | Copied as-is |
| `minininjas_mali_workarounds` | `"auto"` | MR-A | Descriptor-set compaction, `SV_ClipDistance` strip, dense vertex locations. `auto` = on for Mali. | Copied; `true`/`false` forces it |

Not copied / Не скопировано:
- `deko_partial_submit_draws`, `deko_msaa_minimo_pitch_muestras` (MN-NX) — deko3d/Switch only. Android uses Vulkan.
- `precise_frame_limiter` is **off** on purpose; turn on only for a test.

## 2. Build-time settings (native CMake, not in the TOML)

| Option / Опция | Value | Source | Notes |
|---|---|---|---|
| `MARATHON_RECOMP_PPC_CTR_AS_LOCAL` | `ON` | MR-A `Configure-Android.ps1` | XenonRecomp: CTR as a local. Machine code −13.5 % in MR-A. |
| `MARATHON_RECOMP_PPC_XER_AS_LOCAL` | `ON` | MR-A | XER as a local. |
| `MARATHON_RECOMP_PPC_RESERVED_AS_LOCAL` | `ON` | MR-A | Reservation as a local. |
| `MARATHON_RECOMP_PPC_CR_AS_LOCAL` | `ON` | MR-A | CR as a local. |
| `MARATHON_RECOMP_PPC_MERGE_ROUNDING` | `ON` | MR-A | Fewer FPCR writes; 33 → 3 in one hot function, about half the game-thread CPU time in their Pixel test. Checked by their tool. |
| GCC LTO + PGO (`MINININJAS_LTO`, `train`/`use`) | ON for release | MN-NX `docs/building.md` | PGO needs recorded profiles from a real playthrough. |

Important / Важно: these XenonRecomp flags are proven on MarathonRecomp's code generation. Mini Ninjas code generation must be re-checked with the same test tool before it is trusted.

## 3. Lessons from reference measurements / Выводы из замеров референсов

- MR-A, Pixel 7 Pro (Mali-G710): 24–31 FPS at 25 % scale in v0.1.6; 45–55 FPS in v0.2.0 development builds (thread pinning, FPCR fix, render-pass changes). Their numbers, not ours.
- MR-A, POCO F5 (Adreno 725): GPU needs ~15.5 of 16.7 ms at 60 % scale in the hub. Render scale is the main GPU knob.
- MN-NX: 30 FPS and 60 FPS targets were tested on Switch with fixed clocks. Clocks are not comparable with phones.
- MN-NX: `minininjas_fps_limit` paces only the frame submissions; it does not change game time.

Conclusion for the owner: the 100 / 85 / 75 % scale is the first lever to test on each device. The thread-pinning and FPCR settings are the second.

## 4. Attribution / Атрибуция

Code and ideas from MR-A and MN-NX are GPLv3 and keep their licences. The original notices are in those repositories. When native code is copied, add it to `THIRD_PARTY_NOTICES.md`.
