import subprocess
from PIL import Image
import m

def sahna(a):
    if m.T[2] <= a < m.T[4]: return m.jurnal(a)
    return Image.open('kadr/%05d.jpg' % sahna.i).convert('RGB')
m.sahna = sahna

p = subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s','720x1280','-r','24','-i','-',
    '-i','ovoz.mp3','-f','lavfi','-i','aevalsrc=0.04*sin(2*PI*55*t)+0.025*sin(2*PI*82.5*t)*sin(2*PI*0.25*t):s=44100',
    '-filter_complex','[1:a]adelay=500:all=1,apad[v];[v][2:a]amix=inputs=2:duration=longest:normalize=0[a]',
    '-map','0:v','-map','[a]','-c:v','libx264','-pix_fmt','yuv420p','-crf','20','-c:a','aac','-t',str(m.SEK),'29-2qism.mp4'], stdin=subprocess.PIPE)
for i in range(int(m.SEK*24)):
    sahna.i = i
    p.stdin.write(m.kadr(i))
p.stdin.close(); assert p.wait() == 0
