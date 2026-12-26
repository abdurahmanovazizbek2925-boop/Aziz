set -e
curl -fsS -o v.mp3 'https://elevenlabsusercontent.com/database/workspace/268422a4b99d4408abfcc397e2407af7/content_generation/GGcTIzvVShLz3uDg8EFf/1W69TdYLtqhByfJueEPO/content.mp3?Expires=1798376400&KeyName=assets-cdn-key-1&Signature=OJTEUlZBRIzKw6D3zx0JcvtLnOY='
i=0
for k in 0:1.7 1.95:3.25 3.38:5.0 5.3:6.85 7.0:8.6; do
  ffmpeg -y -loglevel error -i v.mp3 -ss ${k%:*} -to ${k#*:} -ar 44100 app/src/main/assets/s$i.mp3
  i=$((i+1))
done
