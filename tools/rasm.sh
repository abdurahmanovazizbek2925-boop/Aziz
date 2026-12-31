#!/bin/sh
# emulyatorda o'yinni ochib, har bir sahnadan skrinshot oladi
mkdir -p rasm
adb install app/build/outputs/apk/debug/app-debug.apk
adb shell settings put secure immersive_mode_confirmations confirmed
for n in 1 2 3 4 5; do
  adb shell am force-stop com.example.namangan
  adb logcat -c
  adb shell am start -n com.example.namangan/.MainActivity --ei kadr $n
  sleep 45
  adb exec-out screencap -p > rasm/$n.png
  adb logcat -d | grep -E "AndroidRuntime|Poyga|FATAL|OutOfMemory" | head -20
done
