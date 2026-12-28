import subprocess, numpy as np
from ov import *
SEK = 36.5
S = [0, 4.0, 6.76, 9.08, 12.36, 13.96, 19.17, 21.64, 23.08, 25.24, 27.6, 30.24, 32.6]
# "katta ajdar emas" qismi (9.08-10.44) kesiladi
CAP = words("Ikki:0 yuz:.32 o'n:.4 ikki:.72 layk,:1.04 ikki:1.68 yuz:2.0 o'n:2.32 ikkita:2.48 bolg'a:2.88 zarbasi!:3.2 Oltmish:4.0 ikki:4.4 komment,:4.76 o'n:5.32 ikkita:5.52 olov:5.84 shari!:6.12 "
 "Tosh:6.76 tuxum:7.08 yorildi!:7.48 Lekin:8.32 ichidan:8.72 terisi:9.12 suyagiga:9.48 yopishgan:9.96 kichkina:10.48 ajdarcha:11.12 chiqdi.:11.56 Bo'ynida:12.36 zanjir:12.8 bor:13.2 edi.:13.36 "
 "Bir:13.96 yuz:14.16 o'nta:14.48 obuna!:14.8 Ajdarlar:15.64 malikasi:16.16 keldi,:16.68 unga:17.32 rahmi:17.52 kelib:17.92 kuch:18.24 berdi.:18.48 "
 "Lekin:19.17 zanjir:19.52 sal:20.12 darz:20.32 ketdi,:20.64 xolos.:20.88 Yana:21.64 yordamingiz:21.88 kerak!:22.56 "
 "Bitta:23.08 layk,:23.44 bitta:24.03 temir:24.32 arra.:24.72 To'rtta:25.24 komment,:25.6 bitta:26.27 tokli:26.56 arra.:27.04 "
 "Bitta:27.6 repost,:27.84 ajdar:28.52 qirolining:28.88 olovi.:29.44 Bitta:30.24 jo'natish,:30.48 ajdarchaga:31.12 ovqat.:31.84 "
 "Yuz:32.6 obuna:32.88 kelsa,:33.28 zanjir:33.88 kaliti:34.16 beriladi!:34.56")
def ustki(im, t):
    d = ImageDraw.Draw(im); a = max(0, t-K); i = max(n for n in range(13) if a >= S[n]); u = a-S[i]; k = pop(u/.3)
    if i == 0:
        text(d, 100, '2-QISM', 54, YEL)
        text(d, 215, str(min(212, int(a/3.0*212)))+' LAYK', 108, (255,90,120)); text(d, 325, "= BOLG'A ZARBASI", 56)
    if i == 1: text(d, 200, '62 KOMMENT', 90, (255,160,50), k); text(d, 310, '= 12 OLOV SHARI', 60, k=pop((u-1.2)/.3))
    if i == 2 and u > .7: text(d, 220, 'YORILDI!', 110, YEL, pop((u-.7)/.25))
    if i == 3 and u > 1.0: text(d, 190, 'BECHORA AJDARCHA...', 62, (150,220,255), pop((u-1)/.3))
    if i == 4: text(d, 200, "BO'YNIDA ZANJIR!", 72, (255,90,80), k)
    if i == 5: text(d, 180, '110 OBUNA', 104, k=k); text(d, 290, 'MALIKA KUCH BERDI', 56, (255,130,210), pop((u-2.2)/.3))
    if i == 6 and u > .5: text(d, 210, 'ZANJIR DARZ KETDI!', 66, (255,160,50), pop((u-.5)/.3))
    if i == 7: text(d, 200, 'YORDAM BERING!', 82, YEL, k)
    for n, (nom, sov, col) in ((8, ('1 LAYK', '= TEMIR ARRA', (255,90,120))), (9, ('4 KOMMENT', '= TOKLI ARRA', (255,160,50))),
                               (10, ('1 REPOST', '= AJDAR QIROLI OLOVI', (255,90,40))), (11, ("1 JO'NATISH", '= AJDARCHAGA OVQAT', (130,255,150)))):
        if i == n: text(d, 180, nom, 100, k=k); text(d, 290, sov, 58, col, pop((u-.5)/.3))
    if i == 12:
        text(d, 150, '100 OBUNA', 100, YEL, k); text(d, 250, '= ZANJIR KALITI', 62, k=pop((u-.4)/.3))
        for n, (lab, col) in enumerate((('1 LAYK = TEMIR ARRA', (230,55,100)), ('4 KOMMENT = TOKLI ARRA', (235,125,25)), ('REPOST = QIROL OLOVI', (200,60,35)),
                                        ("JO'NATISH = OVQAT", (40,150,80)), ('100 OBUNA = KALIT', (135,70,215)))):
            card(d, 800+n*78, lab, col, pop((u-1.6-n*.2)/.3))
    caption(d, a, CAP, 1215)
    for s in (S[3], S[5], S[8], S[10]):
        if 0 <= a-s < .12: im = Image.blend(im, Image.new('RGB', im.size, WHITE), .6*(1-(a-s)/.12))
    if 0 <= a-7.5 < .3: im = Image.blend(im, Image.new('RGB', im.size, WHITE), .85*(1-(a-7.5)/.3))
    return im
if __name__ == '__main__':
    R = 44100
    raw = subprocess.run(['ffmpeg','-v','error','-i','ovoz.mp3','-f','f32le','-ac','1','-ar',str(R),'-'], capture_output=True, check=True).stdout
    x = np.frombuffer(raw, '<f4'); x = np.concatenate([x[:int(9.08*R)], x[int(10.44*R):]])
    subprocess.run(['ffmpeg','-y','-v','error','-f','f32le','-ac','1','-ar',str(R),'-i','-','-b:a','192k','kesilgan.mp3'], input=x.tobytes(), check=True)
    import os; os.replace('kesilgan.mp3', 'ovoz.mp3')
    audio(SEK, booms=(.4, .8, 1.2, 1.6, 2.0, 2.4, 2.8, 4.7, 5.5, 7.5, 19.8, 28.5), dings=(.0, 4.0, 14.0, 23.1, 25.25, 27.6, 30.25, 32.6, 33.6, 34.2), dark=((8.3, 14.0), (19.2, 23.0)))
    mux(SEK, ustki, 'tuxum-2qism.mp4')
