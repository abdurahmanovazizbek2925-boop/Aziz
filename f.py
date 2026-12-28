from ov import *
SEK = 29.8
S = [0, 2.45, 6.4, 8.3, 12.7, 15.0, 17.7, 20.5, 24.82]
CAP = words("Tog'dan:0 javob:.48 bergan:.72 odam:1.04 pastga:1.36 tushdi.:1.76 Sochi:2.48 oppoq,:2.8 qo'lida:3.6 xuddi:4.04 meniki:4.4 kabi:4.76 yog'och:5.04 hushtak.:5.44 Men:6.44 Anvarman,:6.64 dedi:7.44 u.:7.68 "
 "O'ttiz:8.32 yil:8.8 akamning:9.04 hushtagini:9.52 eshitib:10.0 yashadim,:10.28 lekin:11.04 yo'l:11.32 topolmadim.:11.52 Biz:12.72 uni:13.0 dadamning:13.16 yoniga:13.68 olib:14.04 bordik.:14.2 Dadam:15.0 ko'zini:15.36 ochdi:15.8 "
 "va:16.24 hushtak:16.4 chaldi.:16.84 Shu:17.72 payt:17.92 tog'dan:18.24 yana:18.64 bitta:18.96 hushtak:19.2 eshitildi.:19.52 Anvarning:20.56 rangi:21.08 oqarib:21.4 ketdi::21.88 u:22.72 yerda:22.92 men:23.24 yolg'iz:23.4 emas:23.92 edim.:24.12 "
 "Davomi:24.84 uchun:25.36 izoh:25.72 yozing:26.0 va:26.52 obuna:26.72 bo'ling!:27.12")
def ustki(im, t):
    im = im.resize((W, H), Image.LANCZOS)
    d = ImageDraw.Draw(im); a = max(0, t-K); i = max(n for n in range(len(S)) if a >= S[n]); u = a-S[i]; k = pop(u/.3)
    if i == 0: text(d, 110, 'OTAMNING HUSHTAGI', 66, YEL); text(d, 215, '2-QISM', 96)
    if i == 2 and u > .3: text(d, 200, '"MEN ANVARMAN"', 76, YEL, pop((u-.3)/.3))
    if i == 3: text(d, 190, "30 YIL...", 110, (150,220,255), k)
    if i == 6 and u > .6: text(d, 190, 'YANA BITTA HUSHTAK?!', 62, (255,160,50), pop((u-.6)/.3))
    if i == 7 and u > 2.0: text(d, 190, "U YERDA KIM BOR?", 72, (255,90,80), pop((u-2)/.3))
    if i == 8:
        text(d, 170, 'DAVOMI BOR...', 90, YEL, k)
        card(d, 960, 'IZOH YOZING', (235,125,25), pop((u-.8)/.3)); card(d, 1045, "OBUNA BO'LING", (230,55,100), pop((u-1.2)/.3))
    caption(d, a, CAP, 1190)
    for s in (S[1], S[4], S[6]):
        if 0 <= a-s < .12: im = Image.blend(im, Image.new('RGB', im.size, WHITE), .45*(1-(a-s)/.12))
    return im
if __name__ == '__main__':
    audio(SEK, booms=(20.6, 22.8), dings=(.0, 6.5, 16.4, 19.2, 26.0), dark=((17.7, 24.8),))
    mux(SEK, ustki, 'hushtak-2qism.mp4')
