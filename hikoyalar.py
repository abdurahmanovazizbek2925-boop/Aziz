# Har bir video: id -> (sarlavha, qism, joy, cta, satrlar). Satr: "kim|harakat|matn"
# kim: h=hikoyachi d=dada o=ona b=Aziz q=Malika a=ajdar y=yordamchi m,n=masxarachilar x=nusxa u=ustoz
#      v=Anvar amaki c=sardor chumoli k=qirolicha z=chumolixo'r
import json
V = {}
def seriya(kod, nom, cta, qismlar):
    for n, (joy, matn) in enumerate(qismlar, 1):
        V['%s-%d' % (kod, n)] = (nom, '%d-QISM' % n, joy, cta, [s.split('|') for s in matn.strip().split('\n')])
def final(kod, nom, joy, matn):
    V[kod] = (nom, 'OXIRGI QISM', joy, 'layk', [s.split('|') for s in matn.strip().split('\n')])

# ================= ESKI HIKOYALARNING OXIRI =================
final('final-tuxum', 'SEHRLI TUXUM', 'qasr', """
h|chiq:zanjir|Qasrga kirganimda, ajdarim tilga kirdi.
a|gap|Men aslida birinchi ajdarlarning nabirasi bo'lganman.
a|gap:y|Manavi mening yordamchim. Meni muhrlab, shu ahvolga solib qo'ydi.
a|gap:b|Sen meni qutqarding. Do'stlaring ham yordam berdi.
a|chiq:kalit|Endi kalit bilan meni bu qulfdan ozod qil. Men uni yengaman!
y|kir|To'xta! U kalitni menga ber, bolakay!
m|kul|Ha, ha! Shu ozg'in kaltakesak ajdarmi?
n|kul|Bu hatto pashshani ham yengolmaydi!
b|och:a|Do'stim, men senga ishonaman!
h|porla:a|Zanjir uzildi va ajdarning kuchi qaytib keldi.
a|jang:y|Sen mendan hamma narsani tortib olding!
y|jang:a|Qurolim qo'limda ekan, meni hech kim yengolmaydi!
a|qurol:y|Kuch qurolda emas, do'stlikda!
h|tiz:m,n|Masxara qilganlar tiz cho'kdi.
m|gap|Kechir bizni, ulug' ajdar!
h|yiqil:y|Yordamchi yiqildi. Ajdar esa erkin bo'ldi. Tamom.
""")
final('final-chumoli', 'CHUMOLILAR', 'dala', """
h|chiq:maxluq|Chumolixo'r sardorning o'g'lini olib qochdi.
c|qorq|O'g'limni qaytar, yirtqich!
k|chiq:armiya|Yolg'iz bormaysan. Butun qo'shin sen bilan!
c|jang:z|Kichik bo'lsak ham, biz birga kuchlimiz!
h|sakra:c|Minglab chumolilar uning oyoqlarini qitiqlay boshladi.
z|yiqil:z|Voy, qitig'im keladi! Bo'ldi, bo'ldi!
h|sakra:k|Bola ozod bo'ldi va qishloqda bayram boshlandi. Tamom.
""")
final('final-hushtak', 'OTAMNING HUSHTAGI', 'tun', """
h|chiq:koz|Sham o'chdi va qorong'ida kimdir ichkariga kirdi.
d|chiq:hushtak|Dadam gapirolmasdi, lekin hushtagini menga uzatdi.
b|gap|Endi tushundim. U faqat ovozga taqlid qiladi!
b|porla|Unda men o'zimning emas, oilamizning kuyini chalaman!
v|kir|Men ham qo'shilaman. Akamning kuyi shu edi!
h|yoq:koz|Ikki hushtak birga yangradi va soya g'oyib bo'ldi.
d|sakra|O'g'lim! Ovozim qaytdi! Seni juda yaxshi ko'raman. Tamom.
""")
final('final-huss', 'HUSS HUSS', 'gor', """
h|chiq:koz|G'ordan o'zimning ovozim eshitildi: huss, huss, huss.
b|qorq|Sen kimsan? Ukamni qaytar!
h|chiq:shamol|Shamol kulib dedi: meni kulgiga aylantirsang, yo'qolaman.
b|kul|Unda hamma birga aytsin: huss, huss, huss!
q|kul|Huss, huss, huss! Juda qiziq so'z ekan!
h|yoq:shamol|Butun shahar kuldi va shamol kichkina shabadaga aylandi.
q|sakra|Aka, meni qutqarding! Tamom.
""")
final('final-29', "29-O'QUVCHI", 'maktab', """
h|gap:x|Sinfda ikkita Aziz turardi. Ustoz hayron edi.
u|gap|Haqiqiy Aziz aytsin: kecha nima uchun jazo oldingiz?
x|gap|Men hech qachon jazo olmaganman. Men a'lochiman!
b|kul|Men esa uy vazifasini mushugim yirtib tashlaganini aytganman.
m|kul|Ha, bu aniq bizning Aziz!
x|yiqil:x|Yo'q! Sirim ochildi!
h|sakra:b|Nusxa jurnal ichiga qaytdi. Sinfda yana yigirma to'qqiz o'quvchi. Tamom.
""")

# ================= YANGI: DADA VA ONA (obuna) =================
seriya('hozir', 'DADAM: HOZIR KELAMAN', 'obuna', [
('hovli', """
d|gap|Men hozir kelaman, ikki daqiqa!
o|gap|Non olib keling, faqat tez bo'ling.
b|gap|Dada, menga muzqaymoq ham!
d|ket|Hozir, hozir!
h|gap:b|Oradan uch soat o'tdi. Dadam yo'q."""),
('bozor', """
b|kir|Onam meni dadamni qidirishga yubordi.
d|gap|Do'stimni uchratib qoldim, hozir boraman.
m|gap|Yana bitta gap bor, eshiting!
b|gap|Dada, non sovib qoldi!
d|qorq|Voy, nonni uyda kutishyapti-ku!"""),
('hovli', """
o|gap|Hozir degan soatingiz qachon tugaydi?
d|qorq|Onasi, yo'lda juda muhim ish chiqdi.
o|gap|Qanaqa ish?
d|chiq:pul|Sizga sovg'a tanladim!
o|qorq|Bu nima? Sovg'a qutisi qimirlayapti!"""),
('xona', """
h|chiq:mushuk|Qutidan kichkina mushukcha chiqdi.
o|kul|Mayli, bu safar kechiraman.
b|sakra|Ura! Endi mushugimiz bor!
o|gap|Men uni hozir yuvib kelaman.
d|kul|Ana, endi onang ham hozir dedi!""")])
seriya('tayyor', 'ONAM: IKKI DAQIQA', 'obuna', [
('xona', """
d|gap|Onasi, to'yga kech qolyapmiz!
o|gap|Ikki daqiqada tayyorman.
d|gap|Unda men mashinani qizdiraman.
o|gap|Qaysi ko'ylakni kiysam ekan?
h|qorq:d|Dadam devordagi soatga qarab qoldi."""),
('xona', """
b|gap|Dada, soqolingiz o'sib ketdi!
d|gap|Kutaverib qaridim, o'g'lim.
o|kir|Tayyorman! Faqat sumkamni topay.
q|gap|Sumka qo'lingizda, oyijon.
o|kul|Voy, rostdan ham!"""),
('hovli', """
o|gap|To'xtang, dazmolni o'chirdimmi?
d|qorq|Yana uyga qaytamizmi?
b|ket|Men tekshirib kelaman.
b|kir|Dazmol o'chiq, lekin dadam qozonni yoqib ketibdi!
d|qorq|Voy, osh!"""),
('hovli', """
h|chiq:shamol|Uydan tutun chiqdi, hamma yugurdi.
o|gap|Endi kim kech qoldiryapti?
d|tiz|Uzr, onasi. Men aybdorman.
o|kul|Ikki daqiqada tuzatasiz.
d|kul|Ikki daqiqami? Unda ertagacha vaqtim bor!""")])
seriya('daraxt', 'PUL DARAXTDA O\'SADIMI?', 'obuna', [
('hovli', """
b|gap|Dada, menga velosiped olib bering.
d|gap|Pul daraxtda o'sadimi?
b|gap|O'ssa olib berasizmi?
d|kul|O'ssa, ikkita olib beraman!
h|ket:b|Aziz bir tanga ko'mib, suv quydi."""),
('hovli', """
h|chiq:daraxt|Ertalab hovlida pul daraxti o'sib chiqdi!
b|sakra|Dada! Ikkita velosiped!
d|qorq|Ko'zimga ishonmayapman!
o|gap|Hech kimga aytmanglar.
m|kir|Qo'shni, hovlingizda nima yaltirayapti?"""),
('tun', """
h|chiq:daraxt|Kechasi daraxt oldiga ikki soya keldi.
m|gap|Bitta shoxini kesib olamiz.
n|gap|Tezroq, uyg'onib qolishadi.
h|chiq:koz|Daraxt birdan ko'zini ochdi.
m|qorq|Voy, daraxt tirik ekan!"""),
('hovli', """
h|chiq:daraxt|Daraxt dedi: ochko'zlikka pul bermayman.
h|yoq:daraxt|U sekin yerga kirib ketdi.
b|gap|Velosipedim nima bo'ladi?
d|gap|Birga mehnat qilib olamiz, o'g'lim.
b|sakra|Unda bugundan boshlaymiz!""")])
seriya('uyda', 'ONAM: UYDA GAPLASHAMIZ', 'obuna', [
('bozor', """
b|gap|Menga o'sha robotni olib bering!
o|gap|Bo'ldi, uyga borganda gaplashamiz.
b|qorq|Uyga borganda? Tamom bo'ldim.
q|kul|Aka, tayyorlaning!
h|gap:b|Aziz uyga bormaslik rejasini tuzdi."""),
('hovli', """
b|gap|Men buvimnikida yashayman.
q|gap|Buvim hozir bizning uyda.
b|qorq|Unda qayerga boraman?
d|kir|Nega rangingiz oqarib ketdi?
b|tiz|Dada, meni himoya qiling!"""),
('xona', """
b|gap|Idishlarni yuvdim, gilamni ham supurdim.
q|gap|U hatto darsini ham qildi!
d|kul|Bu bizning o'g'limizmi?
o|kir|Qani, endi gaplashamiz.
b|qorq|Onajon, men boshqa robot so'ramayman!"""),
('xona', """
o|gap|Aslida robotni kecha olib qo'ygandim.
o|chiq:pul|Tug'ilgan kuningga sovg'a edi.
b|qorq|Unda nimani gaplashmoqchi edingiz?
o|kul|Shuni! Sovg'ani qayerda ochasan, deb.
b|sakra|Onajon, siz eng zo'risiz!""")])
seriya('keyingi', 'DADAM: KEYINGI SAFAR', 'obuna', [
('bozor', """
q|gap|Dada, qo'g'irchoq olib bering.
d|gap|Keyingi safar, qizim.
q|gap|O'tgan safar ham shunday dedingiz.
d|gap|Demak, bu safar o'sha safar emas.
q|chiq:kalit|Malika yerdan eski kalit topib oldi."""),
('xona', """
h|chiq:kalit|Kalit shkafdagi sirli qutiga tushdi.
q|chiq:tuxum|Ichida yozuv bor: keyingi safar.
b|gap|Tegma, bu dadamning siri!
q|gap|Men baribir ochaman.
h|porla|Qutidan ko'zni qamashtiruvchi nur chiqdi."""),
('tun', """
h|chiq:tuxum|Nur ichida dadamning bolaligi ko'rindi.
q|gap|U ham qo'g'irchoq emas, mashinacha so'rayapti!
h|gap:v|Unga ham keyingi safar deyishardi.
b|gap|Dadam o'sha mashinachani hech olmaganmi?
q|gap|Unda biz olib beramiz!"""),
('xona', """
q|chiq:pul|Dada, bu sizga. Keyingi safar keldi.
d|qorq|Mening mashinacham!
d|tiz|Rahmat, bolalarim. Yig'lab yuboray dedim.
d|gap|Yur, qizim, qo'g'irchoq olamiz. Hozir!
o|kul|Yana hozir dedi!""")])

# ================= YANGI (layk, izoh, repost) =================
seriya('osh', 'ONAM: OVQATINGNI YE', 'layk', [
('xona', """
o|gap|Ovqatingni oxirigacha ye.
b|gap|Qornim to'q.
o|gap|Unda shirinlik ham yo'q.
b|gap|Shirinlikka boshqa qorin bor.
h|chiq:sabzi|Likopchadagi oxirgi sabzi gapira boshladi."""),
('xona', """
h|chiq:sabzi|Meni yemasang, shohimizga aytaman, dedi sabzi.
b|qorq|Sabzining ham shohi bormi?
h|chiq:sabzilar|Stol ostidan butun qo'shin chiqdi.
q|kir|Aka, ular seni qidiryapti!
b|qorq|Onajon!"""),
('dala', """
h|chiq:maxluq|Sabzavotlar shohi Azizni dalaga olib ketdi.
z|gap|Nega bizni yemaysan?
b|gap|Mazangiz yo'q-da.
z|gap|Onang bizni mehr bilan pishirgan!
b|tiz|Buni o'ylamagan ekanman."""),
('xona', """
h|gap:b|Aziz uyg'onib ketdi. Bu tush ekan.
b|gap|Onajon, ovqatingiz juda mazali.
o|qorq|Isitmang yo'qmi?
b|gap|Yana bir kosa bering.
d|kul|Menga ham shunday tush kerak ekan!""")])
seriya('yosh', 'DADAM: SENING YOSHINGDA', 'layk', [
('xona', """
d|gap|Men sening yoshingda besh chaqirim piyoda yurardim.
b|gap|Kecha uch chaqirim degandingiz.
d|gap|Yo'l uzayib ketgan.
b|chiq:kalit|Aziz o'tmishga olib boradigan soat kalitini topdi.
h|porla|Kalit burildi va hamma narsa aylanib ketdi."""),
('dala', """
b|qorq|Men qayerdaman?
h|kir:v|Qarshisidan kichkina bir bola chiqdi.
v|gap|Mening ismim dadangning ismi bilan bir xil.
b|qorq|Dada? Siz kichkinasiz!
v|qorq|Maktabga kech qoldim, yashir meni!"""),
('maktab', """
u|gap|Uy vazifasi qani?
v|gap|Uni echki yeb qo'ydi.
b|kul|Dada, siz ham shunaqa ekansiz!
u|gap|Ertaga ota-onang kelsin.
v|qorq|Meni qutqar, notanish bola!"""),
('xona', """
h|gap:b|Aziz bugunga qaytdi.
b|gap|Dada, echki vazifangizni yeganmidi?
d|qorq|Buni senga kim aytdi?
o|kul|Men ham eshitay!
d|tiz|Mayli, piyoda emas, eshakda borardim!""")])
seriya('shahar', 'BIZNING SHAHARDA', 'layk', [
('tun', """
h|chiq:shamol|Bizning shaharda har kecha g'alati ovoz eshitiladi.
h|gap|Huss, huss, huss!
d|gap|Bu shunchaki shamol.
h|chiq:koz|Derazadan ikkita ko'z qaradi.
d|qorq|Shamolning ko'zi bormidi?"""),
('hovli', """
o|gap|Ertalab butun shahar faqat huss deb gapirdi.
m|gap|Huss huss!
n|gap|Huss huss huss!
b|gap|Onam bilan men sog'lom qoldik.
q|kir|Huss, dedi singlim ham!"""),
('gor', """
b|kir|Ovoz tog'dagi g'ordan kelayotgan ekan.
h|chiq:maxluq|U yerda yolg'iz bir maxluq o'tirardi.
z|gap|Men bilan hech kim gaplashmaydi.
b|gap|Shuning uchun so'zlarni o'g'irladingmi?
z|gap|Huss. Ha."""),
('hovli', """
b|gap|Yur, shahrimizga. Do'st bo'lamiz.
z|sakra|Rostdanmi?
h|sakra:m,n|So'zlar egalariga qaytdi.
d|kir|Huss, salom mehmon!
o|kul|Dadasi, siz haliyam tuzalmadingizmi?""")])
seriya('paypoq', "ONAM: O'ZING TOPSANG-CHI", 'layk', [
('xona', """
b|gap|Onajon, paypog'im qani?
o|gap|O'zing qarasang-chi.
b|gap|Qaradim, yo'q.
o|gap|Men topsam nima qilay?
h|chiq:paypoq|Onam kelishi bilan paypoq joyida paydo bo'ldi."""),
('xona', """
q|gap|Onamda sehr bor, aytyapman-ku.
b|gap|Bugun uni kuzatamiz.
o|porla|Qani o'sha pult?
h|chiq:pult|Pult o'zi uchib, onamning qo'liga keldi.
b|qorq|Ko'rdingmi?"""),
('gor', """
h|chiq:paypoq|Yerto'lada yo'qolgan narsalar shohligi bor ekan.
q|gap|Mana dadamning ko'zoynagi!
h|chiq:maxluq|Paypoqxo'r maxluq yo'lni to'sdi.
z|gap|Faqat onangiz mendan qo'rqmaydi.
b|qorq|Unda onamni chaqiramiz!"""),
('gor', """
o|kir|Kim bu yerda paypoq yig'ib yotibdi?
z|tiz|Kechiring, xonim!
o|gap|Hammasini yuvib, joyiga qo'y.
z|gap|Xo'p bo'ladi.
d|kul|Onangizdan hatto maxluq ham qo'rqadi!""")])
seriya('pult', 'DADAM: PULTGA TEGMA', 'layk', [
('xona', """
d|gap|Nima qilsang qil, pultga tegma.
d|ket|Men choy ichib kelaman.
b|chiq:pult|Faqat bitta tugmani bosaman.
q|qorq|Aka, tegma!
h|porla|Dadam eshik oldida qotib qoldi."""),
('hovli', """
b|gap|Pult butun dunyoni boshqarar ekan!
q|gap|Ovozini o'chir tugmasini bos.
m|gap|Qo'shnining xo'rozi ham jim bo'ldi.
b|kul|Endi tezlashtirishni bosaman.
h|sakra:m,n,q|Hamma yugurib keta boshladi."""),
('tun', """
q|qorq|Aka, batareyka tugayapti!
b|qorq|Dadam hali ham qotib turibdi.
h|chiq:koz|Dunyo sekin o'cha boshladi.
q|gap|Onam batareykani qayerga qo'yadi?
b|gap|Buni hech kim bilmaydi!"""),
('xona', """
o|kir|Batareykani tishlab ko'ringlar.
h|porla|Pult yana ishladi.
d|kir|Pultga tegmadinglar-a?
b|gap|Yo'q, dada, umuman.
q|kul|Aka, mo'ylovi yashil bo'lib qolibdi!""")])

OXIR = {'obuna': ("Davomini ko'rish uchun obuna bo'ling!", "Yangi hikoyani o'tkazib yubormaslik uchun obuna bo'ling!"),
        'layk': ("Layk bosing, izoh yozing, repost qiling, obuna bo'ling va jo'nating!",)*2}
for k, (nom, qism, joy, cta, s) in V.items():
    s.append(['h', 'cta', OXIR[cta][qism in ('4-QISM', 'OXIRGI QISM')]])
if __name__ == '__main__':
    print(json.dumps(list(V)))
