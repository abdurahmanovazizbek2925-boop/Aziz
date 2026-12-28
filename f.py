from ov import *
SEK = 43.5
S = [0, 3.4, 7.85, 10.3, 14.45, 17.65, 19.45, 23.1, 25.85, 27.65, 30.0, 32.3, 35.0, 37.85]
CAP = words("Yuz:0 o'nta:.4 obunachi:.72 yig'ildi:1.24 va:1.92 kalit:2.24 bizda!:2.76 Temir:3.52 arra:3.84 bilan:4.16 bir:4.48 hafta:4.76 arraladim,:5.04 tirnoqdek:5.84 joy:6.6 shilindi,:6.76 xolos.:7.09 "
 "Tokli:7.92 arraning:8.32 tishlari:8.76 sinib:9.2 ketdi.:9.52 Ajdarlar:10.32 qiroli:10.88 bir:11.52 kun:11.72 olov:11.92 purkadi,:12.24 tomog'i:13.0 og'rib:13.36 qoldi.:13.68 "
 "Endi:14.52 kalitni:14.72 tiqaman:15.16 deganimda,:15.6 oramizga:16.36 chaqmoq:16.8 tushdi:17.2 va:17.76 men:17.96 hushimdan:18.24 ketdim.:18.72 Uyg'onsam,:19.48 osmondan:20.24 ikkita:20.8 ulkan:21.44 ko'z:21.76 qarab:22.0 turibdi.:22.32 "
 "Ulkan:23.12 qo'l:23.52 ajdarimni:23.92 olib:24.52 ketayotgan:24.72 edi.:25.32 Men:25.88 o'sha:26.08 qo'lga:26.35 sakrab:26.64 oldim.:27.04 Ko'zimni:27.63 ochsam,:28.04 ulkan:28.76 qasrdaman.:29.0 "
 "Ajdarim:30.0 qo'l:30.48 oyog'idan:30.72 zanjirlangan.:31.2 Kalitni:32.32 oldim,:32.76 shunda:33.32 u:33.76 tilga:34.0 kirdi.:34.4 Sizningcha,:35.04 u:35.88 nima:36.08 dedi?:36.32 Izohga:36.84 yozing!:37.24 "
 "Oxirgi:37.88 qism:38.28 ikki:38.72 yuzta:39.08 yangi:39.48 obunachidan:39.68 keyin!:40.32")
def ustki(im, t):
    im = im.resize((W, H), Image.LANCZOS)
    d = ImageDraw.Draw(im); a = max(0, t-K); i = max(n for n in range(len(S)) if a >= S[n]); u = a-S[i]; k = pop(u/.3)
    if i == 0:
        text(d, 110, '3-QISM', 100, YEL); text(d, 215, 'KALIT BIZDA!', 76)
    if i == 1: text(d, 190, '1 HAFTA ARRALADIM', 62, k=k); text(d, 280, 'faqat tirnoqdek iz...', 48, (150,220,255), pop((u-2.3)/.3))
    if i == 2 and u > 1.0: text(d, 200, 'TISHLARI SINDI!', 82, (255,90,80), pop((u-1)/.25))
    if i == 3:
        text(d, 190, '1 KUN OLOV!', 90, (255,160,50), k) if u < 2.6 else text(d, 190, "TOMOG'IM... OG'RIDI", 60, (150,220,255), pop((u-2.6)/.3))
    if i == 4 and u > 2.0: text(d, 220, 'CHAQMOQ!', 120, YEL, pop((u-2)/.25))
    if i == 7: text(d, 1040, "AJDARIMNI OLIB KETDI!", 58, (255,90,80), pop((u-1.2)/.3))
    if i == 9: text(d, 190, 'ULKAN QASR', 90, (200,170,255), k)
    if i == 12: text(d, 180, 'U NIMA DEDI?', 90, YEL, k); text(d, 290, 'IZOHGA YOZING 👇'[:-2], 58, k=pop((u-1)/.3))
    if i == 13:
        text(d, 170, 'OXIRGI QISM', 96, YEL, k); text(d, 280, '200 YANGI OBUNACHIDAN KEYIN', 50, k=pop((u-.5)/.3))
        card(d, 960, 'IZOH YOZING', (235,125,25), pop((u-1)/.3)); card(d, 1045, "OBUNA BO'LING", (230,55,100), pop((u-1.4)/.3))
    caption(d, a, CAP, 1190)
    for s in (S[2], S[6], S[9], S[13]):
        if 0 <= a-s < .12: im = Image.blend(im, Image.new('RGB', im.size, WHITE), .5*(1-(a-s)/.12))
    if 0 <= a-16.45 < .35: im = Image.blend(im, Image.new('RGB', im.size, WHITE), .85*(1-(a-16.45)/.35))
    if 18.6 <= a < 19.45: im = Image.blend(im, Image.new('RGB', im.size, (0,0,0)), min(1, (a-18.6)/.6))
    if 19.45 <= a < 20.0: im = Image.blend(im, Image.new('RGB', im.size, (0,0,0)), 1-(a-19.45)/.55)
    if 27.2 <= a < 27.65: im = Image.blend(im, Image.new('RGB', im.size, (0,0,0)), (a-27.2)/.45)
    if 27.65 <= a < 28.4: im = Image.blend(im, Image.new('RGB', im.size, (0,0,0)), 1-(a-27.65)/.75)
    return im
if __name__ == '__main__':
    audio(SEK, booms=(9.3, 11.4, 16.45, 16.7, 24.2), dings=(.0, 2.3, 32.4, 37.9), dark=((14.5, 32.3),))
    mux(SEK, ustki, 'tuxum-3qism.mp4')
