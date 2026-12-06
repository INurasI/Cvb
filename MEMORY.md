# MEMORY — Android emulator pre-check (Linux, low memory, GitHub Actions)

Language rule (owner): project text only in Russian and English.
Правило владельца: в тексте проекта только русский и английский.

Branch / Ветка: `arena/c2bc6c48-cvb` (base `d60409f`, `main`).
Last update / Последнее обновление: 2026-12-06.

---

## 1. Task / Задача

**EN.** Make a GitHub Actions workflow that boots a low-memory Android emulator on a
Linux runner, so an APK can be pre-checked before release. The APK is used from where
it is stored (URL or repo path); it is not copied into git. Use proven approaches from
other projects instead of inventing new ones.

**RU.** Сделать workflow GitHub Actions, который поднимает Android-эмулятор с малым
объёмом памяти на Linux-раннере, чтобы заранее проверить APK перед релизом. APK
используется из места хранения (URL или путь в репозитории) и не копируется в git.
Опираться на проверенные подходы других проектов, а не придумывать свои.

## 2. Decisions / Решения

| Topic | Choice | Source / Why |
|---|---|---|
| Emulator launcher | `reactivecircus/android-emulator-runner@v2` (v2.38.0 at time of writing) | Standard action for Linux KVM runners; its README documents the KVM udev step and the `ram-size`, `heap-size`, `emulator-options` inputs. |
| KVM | udev rule `99-kvm4all.rules` | Same snippet as the action README. |
| Image | API 34, `target: default`, `arch: x86_64` | Smallest common x86_64 image; no Google Play services (less RAM). |
| RAM | `ram-size: 2048M`, `heap-size: 512M`, `cores: 2` | Low-memory default; configurable through `workflow_dispatch` inputs. |
| Graphics | `-gpu swiftshader_indirect` | Software GPU; works without a GPU on the runner (from the action's default options). |
| Snapshot | `-no-snapshot` | Clean boot each run, no stale state. |
| APK source | `apk_url` (https) or `apk_path` (relative, inside repo), optional `apk_sha256` | "Use from where it is". Big APKs stay out of git. |
| Result | Logs in `precheck-logs/` uploaded as artifact `emulator-precheck-logs`; APK is never uploaded | Logs only. |

## 3. Files / Файлы

- `.github/workflows/android-emulator-precheck.yml` — the workflow (manual dispatch + push to `arena/**` when the workflow or script changes).
- `.github/scripts/emulator-precheck.sh` — runs after boot: waits for `sys.boot_completed`, saves device facts and memory info, installs `$APK_FILE` (`adb install -r -g`), launches the app with `monkey`, checks that it stays alive for 30 s, scans logcat for `FATAL EXCEPTION` of that package.
- `MEMORY.md` — this file.

## 4. Checks done in the sandbox / Проверки в песочнице

- [x] `bash -n` and `shellcheck` on `emulator-precheck.sh`: clean.
- [x] YAML of the workflow parses; triggers `workflow_dispatch` and `push`; steps listed.
- [x] Reference action inputs read from `ReactiveCircus/android-emulator-runner` `action.yml` (via GitHub API).
- [ ] Real emulator boot in the sandbox: **not possible** — no `/dev/kvm`, 2 vCPU, no Android SDK.
- [x] First run on GitHub (boot-only, no APK): run `47636810161`, conclusion **success**. Emulator step 62 s, artifact `emulator-precheck-logs` ~300 KB (script reached the log stage). Logs themselves are not downloadable from the sandbox (results-receiver host blocked), so the summary text was not read.

## 5. Constraints / Ограничения (facts, not self-imposed rules)

- Sandbox: 2 vCPU, ~3.9 GB RAM, no KVM, no Java/SDK/adb. Outbound hosts: github.com, api.github.com, codeload, registry.npmjs.org, pypi.org, files.pythonhosted.org.
- Repository `INurasI/Cvb` is **public**. Anything pushed (APK, ISO, keys, Drive links) is publicly visible and stays in git history after deletion. Therefore APK/ISO files are not committed.
- Google Drive (connected) holds APK files, but the connector returns binaries inline as base64; the sandbox cannot forward them to CI. CI cannot read Drive without credentials. So the APK must be given to CI as an https URL (e.g. a GitHub Release asset) or as a repo path.
- Drive contains 20 APK files (for example `RaymanOrigins-0.5.0.apk`, `OpenJade_0.3.apk`, `CallofRecomp_0.2.4.apk`, `shrek2-apk-118.apk`, `tmnt2007-debug-arm64.apk`, `Наң.apk`). No `.iso` files were found. **Which APK to test is not yet chosen by the owner.**
- Old notes from another project (uploaded `MEMORY.md`, branch `arena/eed01942-cvb`) contained the rule "never produce test APKs". That rule belongs to that project. This branch's task explicitly asks for APK pre-checks, so it does not apply here. It is not carried over as a restriction.

## 6. Next steps / Следующие шаги

1. Done: boot-only run `47636810161` is green.
2. Owner: choose the APK and its source:
   - an https URL (e.g. GitHub Release asset of this repo, or any link the runner can reach), plus optionally its SHA-256; or
   - a path inside the repo (only for small, non-sensitive APKs).
   Then run: `gh workflow run android-emulator-precheck.yml --ref arena/c2bc6c48-cvb -f apk_url=<https-url> -f apk_sha256=<sha256>`.
3. If the boot time is too long, consider the snapshot cache pattern from the reference README (`actions/cache` on `~/.android/avd`).
4. If the app crashes under low RAM, raise `ram_size` in steps (2048M → 3072M) and record the result here.

## 7. Journal / Журнал

### 2026-12-06 — session 1 (this branch)
- [x] Read the uploaded `MEMORY.md` (it describes another project, branch `arena/eed01942-cvb`; not used for design).
- [x] Searched Google Drive for APK/ISO: 20 APK, 0 ISO. APK IDs are not stored in the repo.
- [x] Took the approach from `reactivecircus/android-emulator-runner` (KVM + `emulator-options` from its README).
- [x] Added workflow, pre-check script and this memory file. Syntax checked (YAML, bash, shellcheck).
- [x] Pushed `5c142d1`; first GitHub run `47636810161` green (boot-only).
- [ ] Owner picks the APK and its source (URL or repo path).
