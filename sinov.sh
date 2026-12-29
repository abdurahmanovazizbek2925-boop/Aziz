A=app/build/outputs/apk/debug/app-debug.apk
P=com.example.aziz.yordamchi2
echo "NATIJA-ORNATISH: $(adb install $A 2>&1 | tail -1)"
for r in RECORD_AUDIO READ_CONTACTS CALL_PHONE SEND_SMS POST_NOTIFICATIONS; do adb shell pm grant $P android.permission.$r; done
adb shell run-as $P mkdir -p shared_prefs
echo "<map><string name='ism'>Aziz</string><int name='yosh' value='20'/><string name='yordamchi'>Alisa</string></map>" | adb shell "run-as $P sh -c 'cat > shared_prefs/odam.xml'"
adb logcat -c
adb shell am start -W -n $P/com.example.aziz.yordamchi.MainActivity
sleep 45
adb exec-out screencap -p > e.png
set -- $(adb shell wm size | grep -oE "[0-9]+x[0-9]+" | tail -1 | tr x " "); echo "NATIJA-EKRAN: $1x$2"; adb shell input tap $(($1/2)) $(($2*30/100))
sleep 3
adb exec-out screencap -p > e2.png
sleep 14
adb shell uiautomator dump /sdcard/u.xml >/dev/null; echo "NATIJA-MATN: $(adb shell cat /sdcard/u.xml | grep -oE 'text="[^"]+"' | head -4 | tr "\n" " ")"
echo "NATIJA-JARAYON: $(adb shell pidof $P)"
adb logcat -d | grep -E "FATAL|AndroidRuntime:|Shar :|E Shar" | tail -30
python3 -m pip install -q pillow
python3 -c "
from PIL import Image
a,b=[Image.open(f).convert('RGB').resize((360,int(360*Image.open(f).height/Image.open(f).width))) for f in ('e.png','e2.png')]
c=Image.new('RGB',(730,a.height)); c.paste(a,(0,0)); c.paste(b,(370,0)); c.save('e.jpg',quality=60)"
echo RASM-BOSH; base64 -w 200 e.jpg | sed 's/^/R:/'; echo RASM-OXIR
