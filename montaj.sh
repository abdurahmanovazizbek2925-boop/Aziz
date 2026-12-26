set -e
# qism <rasm> <chiqish> <soniya> <zoom ifodasi> <qo'shimcha filtr>
qism() {
  n=$(python3 -c "print(round($3*30))")
  ffmpeg -y -loglevel error -i $1 -vf "scale=1440:2560:force_original_aspect_ratio=increase,crop=1440:2560,zoompan=z='$4':x='iw/2-iw/zoom/2':y='ih/2-ih/zoom/2':d=$n:s=720x1280:fps=30$5,fade=t=in:d=0.3,fade=t=out:st=$(python3 -c "print($3-0.3)"):d=0.3" -frames:v $n -c:v libx264 -pix_fmt yuv420p -crf 20 $2
}
qism 1.png a.mp4 7 '1+0.0008*on'
qism 2.png b.mp4 6.5 '1.18-0.0008*on'
qism 2.png c.mp4 4 '1.15+0.0008*on' ',eq=brightness=-0.18:saturation=0.7,colorbalance=bs=0.3:bm=0.25'
qism 3.png d.mp4 12.5 '1+0.0006*on'
printf "file a.mp4\nfile b.mp4\nfile c.mp4\nfile d.mp4\n" > list.txt
python3 - <<'P'
# ovoz 1.5-soniyadan boshlanadi
g=[(0.1,"Bu shaharda ikki aka-uka yashardi."),(2.76,"Bir kuni ular qizil varrak uchirishdi."),(5.36,"Birdan shamol turib, varrakni o'rmonga olib ketdi."),
(8.6,"Kichkina uka ortidan yugurdi va adashib qoldi."),(11.96,"Tun tushdi."),(13.04,"Akasi chiroq olib, uni qidirdi."),(15.16,"Va nihoyat topdi!"),
(16.92,"Varrak yo'qolsa, yangisini yasash mumkin."),(19.68,"Lekin uka bitta bo'ladi.")]
def v(t): return "00:00:%02d,%03d"%(int(t),round(t%1*1000))
with open('sub.srt','w') as f:
    for i,(a,s) in enumerate(g):
        b=g[i+1][0] if i+1<len(g) else 23
        f.write("%d\n%s --> %s\n%s\n\n"%(i+1,v(a+1.5),v(b+1.5),s))
P
ffmpeg -y -loglevel error -f concat -i list.txt -i ovoz.mp3 -vf "subtitles=sub.srt:force_style='Fontname=DejaVu Sans,Fontsize=14,Bold=1,Outline=2,MarginV=45'" -af "adelay=1500:all=1,apad" -t 30 -c:v libx264 -pix_fmt yuv420p -crf 21 -c:a aac anime.mp4
