A=app/build/outputs/apk/debug/app-debug.apk
P=com.example.aziz.yordamchi2
C=com.example.aziz.yordamchi
echo "NATIJA-ORNATISH: $(adb install $A 2>&1 | tail -1)"
for r in RECORD_AUDIO READ_CONTACTS CALL_PHONE SEND_SMS POST_NOTIFICATIONS; do adb shell pm grant $P android.permission.$r; done
adb shell run-as $P mkdir -p shared_prefs
echo "<map><string name='ism'>Aziz</string><int name='yosh' value='20'/><string name='google'>a@gmail.com</string><string name='yordamchi'>Alisa</string></map>" | adb shell "run-as $P sh -c 'cat > shared_prefs/odam.xml'"
echo "<map><string name='kalit'>SINOVKALITI000000000000000</string><boolean name='qulf_korildi' value='true'/></map>" | adb shell "run-as $P sh -c 'cat > shared_prefs/sozlama.xml'"
adb logcat -c
n=0
surat() { n=$((n+1)); adb exec-out screencap -p > s$n.png; }
adb shell am start -W -n $P/$C.MainActivity; sleep 40; surat
adb shell am start -W -n $P/$C.Sozlama; sleep 5; surat
adb shell am start -W -n $P/$C.Chat; sleep 5; surat
adb shell am start -W -n $P/$C.Video --ei sinov 1
for i in $(seq 1 66); do sleep 10; adb logcat -d | grep -qE "Video *: (tayyor|eksport 540)" && break; done
sleep 6; surat
adb exec-out run-as $P cat cache/tayyor.mp4 > b.mp4
adb logcat -d | grep -E 'Video *: rasm' | sed 's/^/NATIJA-RASM: /'
adb shell am force-stop $P
adb shell am start -W -n $P/$C.Video --ei sinov 2; sleep 100; surat
adb shell run-as $P ls -l cache | sed 's/^/NATIJA-FAYL: /'
adb exec-out run-as $P cat cache/tayyor.mp4 > t.mp4
echo "NATIJA-VIDEO: $(ffprobe -v error -show_entries format=duration,size:stream=codec_type,width,height -of compact t.mp4 | tr '\n' ' ')"
which ffmpeg || { sudo apt-get update -qq; sudo apt-get install -y -qq ffmpeg >/dev/null; }
echo "NATIJA-VIDEO2: $(ffprobe -v error -show_entries format=duration:stream=codec_type,width,height -of compact t.mp4 | tr "\n" " ")"
ffmpeg -v error -ss 3 -i t.mp4 -frames:v 1 k1.png; ffmpeg -v error -ss 9 -i t.mp4 -frames:v 1 k2.png
echo "NATIJA-JARAYON: $(adb shell pidof $P)"
adb logcat -d | grep -E "FATAL|AndroidRuntime:|E Video|I Video|E AndroidRuntime" | tail -40
python3 -m pip install -q pillow
python3 -c "
from PIL import Image
import os
f=[x for x in ['s1.png','s2.png','s3.png','s4.png','s5.png','k1.png','k2.png'] if os.path.exists(x) and os.path.getsize(x)]
a=[Image.open(x).convert('RGB') for x in f]; a=[i.resize((270,int(270*i.height/i.width))) for i in a]
c=Image.new('RGB',(1120,2*max(i.height for i in a)))
for n,i in enumerate(a): c.paste(i,(n%4*280,n//4*max(x.height for x in a)))
c.save('e.jpg',quality=55); print('NATIJA-RASMLAR', f)"
echo RASM-BOSH; base64 -w 200 e.jpg | sed 's/^/R:/'; echo RASM-OXIR
which ffmpeg >/dev/null || sudo apt-get install -y -qq ffmpeg >/dev/null
ffmpeg -v error -y -i b.mp4 -vf scale=360:640 -c:v libx264 -crf 30 -c:a aac -b:a 48k -movflags +faststart bk.mp4
echo "NATIJA-BIRINCHI: $(ffprobe -v error -show_entries format=duration,size:stream=codec_type,width,height -of compact bk.mp4 | tr "\n" " ")"
base64 -w 200 bk.mp4 | sed 's/^/V:/'
