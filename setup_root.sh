#!/usr/bin/env bash
set -euo pipefail

DEVICE_IP="${1:?Укажи IP:порт, например: ./setup_root.sh 192.168.1.42:40511}"

adb connect "$DEVICE_IP"
adb -s "$DEVICE_IP" wait-for-device

# 1. Выставляем текущее UTC-время через root (чтобы не отваливался TLS/доступ)
EPOCH_UTC="$(date -u +%s)"
adb -s "$DEVICE_IP" shell "su -c 'date -u @${EPOCH_UTC}'"

# 2. Создаём рабочую папку для образов и тестов
adb -s "$DEVICE_IP" shell "su -c 'mkdir -p /data/local/tmp/mrioslab && chmod 755 /data/local/tmp/mrioslab'"

# 3. Снимаем лимит на фоновые/дочерние процессы (важно для Android 16)
adb -s "$DEVICE_IP" shell "su -c 'device_config set_sync_disabled_for_tests persistent || true'"
adb -s "$DEVICE_IP" shell "su -c 'device_config put activity_manager max_phantom_processes 2147483647 || true'"

# 4. Проверяем память, ядро и SELinux
adb -s "$DEVICE_IP" shell "su -c 'df -h /data && uname -a && getenforce'"
