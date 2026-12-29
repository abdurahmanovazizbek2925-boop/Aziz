from ov import *
SEK = 27.0
S = [0, 1.86, 4.04, 7.15, 9.94, 14.25, 15.8, 20.1, 22.3]
W_ = "Anvar:0 amaki:.37 pichirladi::.76 tog'da:1.88 men:2.22 bilan:2.44 yana:2.69 kimdir:2.94 yashardi.:3.24 U:4.04 ko'rinmaydi,:4.13 faqat:4.83 hushtakka:5.14 taqlid:5.81 qiladi.:6.2 Kim:7.18 unga:7.39 javob:7.64 bersa,:7.89 ovozini:8.32 olib:8.68 qo'yadi.:8.92 Shu:9.95 payt:10.14 eshik:10.45 ortidan:10.76 dadamning:11.08 ovozi:11.56 keldi::11.96 o'g'lim,:12.72 eshikni:13.17 och!:13.58 Men:14.31 eshik:14.69 tomon:14.93 yurdim.:15.24 Lekin:15.8 dadam:16.06 yonimda:16.36 yotardi.:16.76 U:17.52 gapirolmas,:17.64 faqat:18.35 bosh:18.72 chayqardi.:18.99 Birdan:20.13 sham:20.54 o'chdi.:20.84 Davomi:22.3 uchun:22.68 izoh:22.96 yozing:23.24 va:23.6 obuna:23.87 bo'ling!:24.29"
CAP = words(W_)
def ustki(im, t):
    im = im.resize((W, H), Image.LANCZOS)
    d = ImageDraw.Draw(im); a = max(0, t-K); i = max(n for n in range(len(S)) if a >= S[n]); u = a-S[i]; k = pop(u/.3)
    if i == 0: text(d, 110, 'OTAMNING HUSHTAGI', 66, YEL); text(d, 215, '3-QISM', 96)
    if i == 3: text(d, 190, "JAVOB BERMA!", 90, (255,160,50), k)
    if i == 4 and u > 2.7: text(d, 190, "\"ESHIKNI OCH!\"", 80, (255,90,80), pop((u-2.7)/.3))
    if i == 6 and u > 1.8: text(d, 190, "DADAM SHU YERDA!", 68, (150,220,255), pop((u-1.8)/.3))
    if i == 7 and u > .9: text(d, 190, "U KIRDI...", 100, (255,90,80), pop((u-.9)/.3))
    if i == 8:
        text(d, 170, 'DAVOMI BOR...', 90, YEL, k)
        card(d, 960, 'IZOH YOZING', (235,125,25), pop((u-.7)/.3)); card(d, 1045, "OBUNA BO'LING", (230,55,100), pop((u-1.1)/.3))
    caption(d, a, CAP, 1190)
    for s in (S[1], S[4], S[7]):
        if 0 <= a-s < .12: im = Image.blend(im, Image.new('RGB', im.size, WHITE), .45*(1-(a-s)/.12))
    return im
if __name__ == '__main__':
    audio(SEK, booms=(9.9, 20.5), dings=(0, 4.8, 23.0), dark=((1.86, 22.3),))
    mux(SEK, ustki, 'hushtak-3qism.mp4')
