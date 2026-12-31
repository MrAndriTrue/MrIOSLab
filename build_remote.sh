#!/usr/bin/env bash
set -euo pipefail

DEVICE_IP="${1:?Укажи IP:порт, например: ./build_remote.sh 192.168.0.49:41141 app/build/outputs/apk/debug/app-debug.apk}"
APK_PATH="${2:?Укажи путь к APK}"

adb connect "$DEVICE_IP" >/dev/null
adb -s "$DEVICE_IP" wait-for-device

# Держим экран включённым на время установки, чтобы Wi-Fi ADB не отвалился
adb -s "$DEVICE_IP" shell "svc power stayon usb || true"
adb -s "$DEVICE_IP" install --no-streaming -r -t -d "$APK_PATH"

adb -s "$DEVICE_IP" logcat -c
adb -s "$DEVICE_IP" shell "am start -n com.mrandri.ioslab/.MainActivity"
adb -s "$DEVICE_IP" logcat -v time | grep -E "MrIOSLab|AndroidRuntime|DEBUG"
