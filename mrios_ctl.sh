#!/usr/bin/env bash
set -euo pipefail

DEVICE_IP="${1:?Укажи IP:порт, например: ./mrios_ctl.sh 192.168.0.49:41141 status}"
CMD="${2:-status}"
FILE_PATH="${3:-}"

adb connect "$DEVICE_IP" >/dev/null
adb -s "$DEVICE_IP" wait-for-device

case "$CMD" in
  status)
    adb -s "$DEVICE_IP" shell "su -c 'id; date -u; getenforce; ls -la /data/local/tmp/mrioslab'"
    ;;
  push)
    [[ -n "$FILE_PATH" && -f "$FILE_PATH" ]] || { echo "Укажи существующий файл 3-м аргументом"; exit 1; }
    NAME="$(basename "$FILE_PATH")"
    adb -s "$DEVICE_IP" push "$FILE_PATH" "/data/local/tmp/mrioslab/$NAME"
    adb -s "$DEVICE_IP" shell "su -c 'chmod 755 /data/local/tmp/mrioslab/$NAME && ls -la /data/local/tmp/mrioslab/$NAME'"
    ;;
  logs)
    adb -s "$DEVICE_IP" shell "su -c 'dmesg | tail -n 40'"
    echo "--- LOGCAT ---"
    adb -s "$DEVICE_IP" logcat -d -v time | tail -n 50
    ;;
  *)
    echo "Команды: status | push <файл> | logs"
    exit 1
    ;;
esac
