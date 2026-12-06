#!/usr/bin/env bash
# Runs inside the GitHub Actions job after android-emulator-runner has booted
# the AVD. Collects device/memory facts, optionally installs and launches an
# APK (path in $APK_FILE), and writes everything to precheck-logs/.
set -euo pipefail

OUT="precheck-logs"
mkdir -p "$OUT"
SUMMARY="$OUT/summary.txt"
: > "$SUMMARY"
log() { echo "$*" | tee -a "$SUMMARY"; }

# Hard fail if the device never shows up.
timeout 300 adb wait-for-device

# Wait for the framework to finish booting.
boot=""
for _ in $(seq 1 120); do
  boot="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
  [ "$boot" = "1" ] && break
  sleep 5
done
if [ "$boot" != "1" ]; then
  log "FAIL: sys.boot_completed never reached 1"
  adb logcat -d > "$OUT/logcat-boot-failed.txt" || true
  exit 1
fi
log "OK: device booted"

# Device facts.
adb shell getprop > "$OUT/getprop.txt"
adb shell getprop ro.product.cpu.abi | tr -d '\r' | sed 's/^/abi: /' | tee -a "$SUMMARY"
adb shell getprop ro.build.version.release | tr -d '\r' | sed 's/^/android: /' | tee -a "$SUMMARY"
adb shell getprop ro.build.version.sdk | tr -d '\r' | sed 's/^/sdk: /' | tee -a "$SUMMARY"
adb shell cat /proc/meminfo > "$OUT/proc-meminfo.txt" || true
grep -E '^(MemTotal|MemAvailable)' "$OUT/proc-meminfo.txt" | tr -d '\r' | tee -a "$SUMMARY" || true
adb shell dumpsys meminfo > "$OUT/dumpsys-meminfo-before.txt" || true

if [ -z "${APK_FILE:-}" ]; then
  log "INFO: no APK supplied, boot-only pre-check"
  adb logcat -d > "$OUT/logcat.txt" || true
  log "DONE: boot-only pre-check passed"
  exit 0
fi

# Install the APK. adb may print Failure and still exit 0, so check the text.
pkgs_before="$(adb shell pm list packages -3 | tr -d '\r' | sort)"
install_out="$(adb install -r -g "$APK_FILE" 2>&1 | tr -d '\r' || true)"
echo "$install_out" > "$OUT/install.txt"
if ! grep -q '^Success' <<< "$install_out"; then
  log "FAIL: APK install failed: $install_out"
  adb logcat -d > "$OUT/logcat.txt" || true
  exit 1
fi
log "OK: APK installed"

pkgs_after="$(adb shell pm list packages -3 | tr -d '\r' | sort)"
pkg="$(comm -13 <(echo "$pkgs_before") <(echo "$pkgs_after") | sed 's/^package://' | head -n1)"
if [ -z "$pkg" ]; then
  log "FAIL: could not determine installed package name"
  exit 1
fi
log "package: $pkg"

# Launch the app's launcher activity and watch it for a while.
adb logcat -c
adb shell monkey -p "$pkg" -c android.intent.category.LAUNCHER 1 > "$OUT/launch.txt" 2>&1 || true
sleep 30

if adb shell pidof "$pkg" | tr -d '\r' | grep -q '[0-9]'; then
  log "OK: $pkg is running after 30 s"
  status=0
else
  log "FAIL: $pkg is not running after 30 s"
  status=1
fi

adb shell dumpsys meminfo "$pkg" > "$OUT/dumpsys-meminfo-app.txt" || true
adb logcat -d > "$OUT/logcat.txt" || true

if grep -q "FATAL EXCEPTION" "$OUT/logcat.txt" && grep -q "$pkg" "$OUT/logcat.txt"; then
  log "FAIL: crash for $pkg found in logcat (see $OUT/logcat.txt)"
  status=1
fi

if [ "$status" -eq 0 ]; then
  log "DONE: APK pre-check passed"
else
  log "DONE: APK pre-check failed"
fi
exit "$status"
