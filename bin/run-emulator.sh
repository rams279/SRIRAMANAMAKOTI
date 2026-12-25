#!/usr/bin/env bash
# Start emulator (if needed), install debug APK, launch welcome activity.
# Usage:
#   bin/run-emulator.sh              # default AVD (Medium_Phone_API_37.0, or the only AVD)
#   bin/run-emulator.sh <avd-name>
#   bin/run-emulator.sh --list
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEFAULT_AVD="Medium_Phone_API_37.0"
BOOT_TIMEOUT_SECONDS=180
APP_ID="com.atharva.rama.sriramakoti"
LAUNCHER="${APP_ID}/.SriRamaJayamWelcomeActivity"

read_sdk_dir() {
  local file="$ROOT/local.properties"
  [[ -f "$file" ]] || return 1
  local line dir
  line="$(grep -E '^sdk\.dir=' "$file" | tail -n 1 || true)"
  [[ -n "$line" ]] || return 1
  dir="${line#sdk.dir=}"
  dir="${dir//\\:/:}"
  dir="${dir//\\\\/\\}"
  printf '%s' "$dir"
}

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [[ -z "$SDK" ]]; then
  SDK="$(read_sdk_dir || true)"
fi
if [[ -z "$SDK" ]]; then
  if [[ -d "$HOME/Library/Android/sdk" ]]; then
    SDK="$HOME/Library/Android/sdk"
  elif [[ -d "$HOME/Android/Sdk" ]]; then
    SDK="$HOME/Android/Sdk"
  fi
fi

EMULATOR="${SDK:-}/emulator/emulator"
ADB="${SDK:-}/platform-tools/adb"

if [[ ! -x "$EMULATOR" || ! -x "$ADB" ]]; then
  echo "Android SDK emulator not found." >&2
  echo "Set sdk.dir in local.properties, or set ANDROID_SDK_ROOT." >&2
  echo "Expected: \$SDK/emulator/emulator and \$SDK/platform-tools/adb" >&2
  exit 1
fi

mapfile -t AVDS < <("$EMULATOR" -list-avds)
if [[ ${#AVDS[@]} -eq 0 ]]; then
  echo "No Android Virtual Devices found. Create one in Android Studio Device Manager." >&2
  exit 1
fi

if [[ "${1:-}" == "--list" || "${1:-}" == "-l" ]]; then
  printf '%s\n' "${AVDS[@]}"
  exit 0
fi

AVD="${1:-$DEFAULT_AVD}"
found=0
for name in "${AVDS[@]}"; do
  if [[ "$name" == "$AVD" ]]; then
    found=1
    break
  fi
done
if [[ $found -eq 0 ]]; then
  if [[ -z "${1:-}" && ${#AVDS[@]} -eq 1 ]]; then
    AVD="${AVDS[0]}"
    echo "Default AVD $DEFAULT_AVD is not installed. Using $AVD."
  else
    echo "AVD '$AVD' is not installed. Available:" >&2
    printf '  %s\n' "${AVDS[@]}" >&2
    exit 1
  fi
fi

install_and_launch() {
  echo "Building and installing debug APK..."
  if [[ -x "$ROOT/gradlew" ]]; then
    (cd "$ROOT" && ./gradlew installDebug)
  elif [[ -f "$ROOT/gradlew.bat" && -n "${WINDIR:-}" ]]; then
    (cd "$ROOT" && cmd.exe //c gradlew.bat installDebug)
  elif command -v gradle >/dev/null 2>&1; then
    (cd "$ROOT" && gradle installDebug)
  else
    echo "No Gradle wrapper or gradle on PATH." >&2
    exit 1
  fi
  echo "Launching $APP_ID..."
  "$ADB" shell am start -n "$LAUNCHER"
  echo "App started."
}

"$ADB" start-server >/dev/null

running_serial=""
while read -r serial state _; do
  [[ "$serial" == emulator-* && "$state" == "device" ]] || continue
  running_name="$("$ADB" -s "$serial" emu avd name 2>/dev/null | head -n 1 | tr -d '\r' || true)"
  if [[ -z "${1:-}" || "$running_name" == "$AVD" ]]; then
    running_serial="$serial"
    break
  fi
done < <("$ADB" devices | awk 'NR>1 && $1 != "" { print $1, $2 }')

if [[ -n "$running_serial" ]]; then
  echo "Emulator already running: $running_serial ($AVD)"
  install_and_launch
  exit 0
fi

LOG_DIR="$ROOT/build"
mkdir -p "$LOG_DIR"
LOG="$LOG_DIR/emulator.log"

echo "Starting $AVD"
echo "Log: $LOG"
nohup "$EMULATOR" -avd "$AVD" >"$LOG" 2>&1 &
disown || true

echo "Waiting for the emulator to boot (up to ${BOOT_TIMEOUT_SECONDS}s)..."
"$ADB" wait-for-device

deadline=$((SECONDS + BOOT_TIMEOUT_SECONDS))
booted=""
while [[ $SECONDS -lt $deadline ]]; do
  booted="$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
  if [[ "$booted" == "1" ]]; then
    serial="$("$ADB" devices | awk '/^emulator-.*device$/{ print $1; exit }')"
    echo "Emulator ready: ${serial:-emulator} ($AVD)"
    install_and_launch
    exit 0
  fi
  sleep 2
done

echo "Emulator process started, but boot did not finish within ${BOOT_TIMEOUT_SECONDS}s." >&2
echo "See $LOG" >&2
exit 1