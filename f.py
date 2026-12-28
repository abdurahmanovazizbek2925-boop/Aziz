from ov import *
SEK = 34.8
S = [0, 4.62, 9.65, 13.25, 17.75, 19.3, 23.95, 27.75, 30.5]
CAP = words("Bizning:0 shaharda:.4 kechasi:1.04 soat:1.52 o'n:1.84 ikkidan:2.0 keyin:2.48 hech:2.88 kim:3.2 ko'chaga:3.36 chiqmaydi.:3.72 Chunki:4.68 shamol:4.96 bilan:5.44 birga:5.68 bir:6.08 ovoz:6.32 keladi::6.72 "
 "hus,:7.6 hus,:8.36 hus.:8.96 Buvim:9.76 aytardi::10.08 javob:10.96 bersang,:11.28 seni:11.84 olib:12.08 ketadi.:12.32 Bir:13.28 kecha:13.44 ukam:13.84 derazani:14.24 ochdi:14.76 va:15.12 dedi::15.28 "
 "hus,:16.08 hus,:16.64 hus.:17.32 Chiroqlar:18.0 o'chdi.:18.52 Yonganida:19.32 ukam:20.0 yo'q:20.32 edi,:20.56 derazada:21.2 esa:21.76 ho'l:22.08 qo'l:22.48 izi:22.84 qolgandi.:23.0 Uzoqdan:23.96 yana:24.48 eshitildi::24.84 "
 "hus,:25.84 hus,:26.6 hus.:27.16 Lekin:27.84 bu:28.24 safar:28.36 ukamning:28.88 ovozi:29.44 edi.:29.88 Davomi:30.53 uchun:30.96 obuna:31.36 bo'ling!:31.76")
HUS = ((7.6, 200, 250), (8.36, 500, 330), (8.96, 330, 430), (16.08, 210, 260), (16.64, 510, 350), (17.32, 340, 440), (25.84, 190, 250), (26.6, 520, 340), (27.16, 340, 440))
def ustki(im, t):
    im = im.resize((W, H), Image.LANCZOS)
    d = ImageDraw.Draw(im); a = max(0, t-K); i = max(n for n in range(len(S)) if a >= S[n]); u = a-S[i]; k = pop(u/.3)
    if i == 0: text(d, 140, 'BIZNING SHAHARDA...', 66, YEL); text(d, 250, '00:00', 120, (150,220,255))
    for s, x, y in HUS:
        if 0 <= a-s < .9:
            q = a-s
            text(d, y - 40*q + 3*math.sin(q*40), 'HUS...', 92, (185,225,255), pop(q/.2), x + 8*math.sin(q*31))
    if i == 2 and u > 1.2: text(d, 190, 'JAVOB BERMA!', 88, (255,90,80), pop((u-1.2)/.3))
    if i == 5 and u > 1.9: text(d, 190, "HO'L QO'L IZI...", 80, (150,220,255), pop((u-1.9)/.3))
    if i == 7 and u > 1.0: text(d, 190, 'UKAMNING OVOZI!', 70, (255,90,80), pop((u-1)/.3))
    if i == 8:
        text(d, 170, 'DAVOMI BOR...', 90, YEL, k); card(d, 1045, "OBUNA BO'LING", (230,55,100), pop((u-.7)/.3))
    caption(d, a, CAP, 1190)
    if 17.75 <= a < 18.3: im = Image.blend(im, Image.new('RGB', im.size, (0,0,0)), .7*((a*14) % 2 < 1))
    if 19.3 <= a < 19.6: im = Image.blend(im, Image.new('RGB', im.size, WHITE), .7*(1-(a-19.3)/.3))
    return im
if __name__ == '__main__':
    audio(SEK, booms=(7.6, 17.9, 21.8, 28.9), dings=(.0, 31.4), dark=((4.6, 30.4),))
    mux(SEK, ustki, 'hus-hus.mp4')
