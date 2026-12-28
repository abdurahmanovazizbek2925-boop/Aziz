A=app/build/outputs/apk/debug/app-debug.apk
P=com.example.aziz.yordamchi2
echo "NATIJA-ORNATISH: $(adb install $A 2>&1 | tail -2)"
for r in RECORD_AUDIO READ_CONTACTS CALL_PHONE SEND_SMS POST_NOTIFICATIONS; do adb shell pm grant $P android.permission.$r; done
adb shell run-as $P mkdir -p shared_prefs
echo "<map><string name='ism'>Test</string><int name='yosh' value='20'/><string name='yordamchi'>Alisa</string></map>" | adb shell "run-as $P sh -c 'cat > shared_prefs/odam.xml'"
adb logcat -c
adb shell am start -W -n $P/com.example.aziz.yordamchi.MainActivity
sleep 60
echo "NATIJA-JARAYON: $(adb shell pidof $P)"
adb logcat -d | grep -E "FATAL|AndroidRuntime|yordamchi|Vosk|VoskAPI" | tail -40
