set -e
mkdir -p app/src/main/assets
curl -fsS -o v.mp3 'https://elevenlabsusercontent.com/database/workspace/268422a4b99d4408abfcc397e2407af7/content_generation/h6MArVkV2aQlkCwkD4ew/sVwmmBrrppzEJa5myjcm/content.mp3?Expires=1798459200&KeyName=assets-cdn-key-1&Signature=ygB-hf1Bxj7gVmeIZMmnJhXbq9I='
i=0
for k in 0:1.9 2.65:3.7 4.08:5.55 5.9:7.15 7.34:8.45 8.6:10.0 10.12:11.45 11.66:12.95 13.16:15.65 15.8:17.04; do
  ffmpeg -y -loglevel error -i v.mp3 -ss ${k%:*} -to ${k#*:} -ar 44100 app/src/main/assets/s$i.mp3
  i=$((i+1))
done
