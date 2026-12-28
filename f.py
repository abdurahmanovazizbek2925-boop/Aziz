from ov import *
SEK = 29
S = [0, 1.84, 4.96, 9.36, 12.2, 13.72, 16.6, 21.48, 24.4]
CAP = words("Qo'llarim:0 yo'qolayotgan:.52 edi.:1.2 Eshikka:1.84 yugurdim,:2.24 lekin:2.96 u:3.36 qulflangan:3.6 edi.:4.28 Doskada:4.96 yozuv:5.4 paydo:5.76 bo'ldi::6.04 "
 "kim:6.8 ismini:7.04 unutsa,:7.48 yo'qoladi.:8.24 Men:9.36 ismimni:9.6 baland:10.0 aytdim::10.36 Azizbek!:11.16 Qo'llarim:12.2 qaytdi!:12.68 Kapyushonli:13.72 "
 "qichqirdi:14.36 va:14.96 orqaga:15.2 chekindi.:15.64 Shunda:16.6 ustoz:17.0 jurnalni:17.44 ochdi.:18.0 U:18.68 yerda:18.8 yana:19.28 bitta:19.63 ism:19.96 "
 "yozilayotgan:20.12 edi.:20.84 O'ttizinchi:21.48 o'quvchi.:22.16 Bu:23.12 kimning:23.32 ismi?:23.72 Keyingi:24.4 qismni:24.76 xohlasang,:25.08 o'ttiz:25.88 deb:26.36 yoz!:26.52")
def ustki(im, t):
    d = ImageDraw.Draw(im); a = max(0, t-K); i = max(n for n in range(9) if a >= S[n]); u = a-S[i]; k = pop(u/.3)
    if i == 0: text(d, 150, "29-O'QUVCHI", 92, YEL, pop(t/.35)); text(d, 250, '3-QISM: QULFLANGAN SINF', 46)
    if i == 1 and u > 1.4: text(d, 210, 'QULFLANGAN!', 90, (255,90,80), pop((u-1.4)/.3))
    if i == 2 and u > 1.6:
        text(d, 300, 'KIM ISMINI UNUTSA', 58, (255,90,80), pop((u-1.6)/.3)); text(d, 390, "- YO'QOLADI", 68, (255,90,80), pop((u-3.0)/.3))
    if i == 3 and a > 11.1: text(d, 210, 'AZIZBEK!', 118, YEL, pop((a-11.1)/.25))
    if i == 4: text(d, 210, "QO'LLARIM QAYTDI!", 68, (130,255,150), k)
    if i == 6 and u > 1.4:
        e = pop((u-1.4)/.35); y = 330
        d.rounded_rectangle((360-280*e, y-160*e, 360+280*e, y+160*e), 24, fill=(250,246,232), outline=(190,40,55), width=12)
        if e >= 1:
            f = font(46)
            d.text((130, y-95), 'JURNAL', font=font(40), anchor='lm', fill=(190,40,55))
            d.text((130, y-20), "29. Azizbek", font=f, anchor='lm', fill=INK)
            d.text((130, y+65), '30. ' + '???????'[:max(0, int((u-2.6)*4))], font=f, anchor='lm', fill=(200,30,30))
    if i == 7: text(d, 200, "30-O'QUVCHI...", 84, (255,70,60), pop((u-.7)/.3))
    if i == 8:
        text(d, 170, 'BU KIM?', 100, YEL, k)
        card(d, 290, '30 DEB YOZING!', (215,45,60), pop((u-1.4)/.3))
    caption(d, a, CAP)
    for s in (S[5], S[7]):
        if 0 <= a-s < .12: im = Image.blend(im, Image.new('RGB', im.size, (170,60,255)), .6*(1-(a-s)/.12))
    return im
if __name__ == '__main__':
    audio(SEK, booms=(3.2, 8.3, 11.2, 14.0, 22.0, 23.2), dings=(.0, 12.4, 18.6, 25.9, 26.5), dark=((0, 11.0), (21.4, 24.4)))
    mux(SEK, ustki, '29-3qism.mp4')
