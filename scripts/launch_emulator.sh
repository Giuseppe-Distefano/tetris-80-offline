#!/usr/bin/env bash
set -euo pipefail

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
EMULATOR="$ANDROID_HOME/emulator/emulator"
AVD_NAME="${1:-tetris_phone}"

if [ ! -x "$EMULATOR" ]; then
  echo "Error: Android Emulator not found at $EMULATOR"
  exit 1
fi

echo "Starting Android Emulator ($AVD_NAME) with KVM acceleration..."
"$EMULATOR" -avd "$AVD_NAME" -gpu host -no-snapshot-load &
EMU_PID=$!

echo "Waiting for emulator boot to complete..."
adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do
  sleep 2
done

echo "Emulator ready! Installing APK..."
APK_RELEASE="$(dirname "$0")/../app/build/outputs/apk/release/app-release.apk"
APK_DEBUG="$(dirname "$0")/../app/build/outputs/apk/debug/app-debug.apk"

if [ -f "$APK_RELEASE" ]; then
  adb install -r "$APK_RELEASE"
  adb shell am start -n com.tetris80.offline/.MainActivity
elif [ -f "$APK_DEBUG" ]; then
  adb install -r "$APK_DEBUG"
  adb shell am start -n com.tetris80.offline.debug/com.tetris80.offline.MainActivity
else
  echo "No APK found: run ./gradlew assembleRelease or ./gradlew assembleDebug first."
fi

wait "$EMU_PID"
