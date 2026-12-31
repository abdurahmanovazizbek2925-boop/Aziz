# id: (nom, qism, uslub m=multik r=roblox, joy H=hovli X=xona, vaqt tong/oqshom/tun, satrlar "kim|harakat|matn")
import json
V = {}
def s(kod, nom, uslub, vaqt, qismlar, boshi=1):
    for n, (joy, m) in enumerate(qismlar, boshi):
        V['%s-%d' % (kod, n)] = (nom, '%d-QISM' % n, uslub, joy, vaqt, [x.split('|') for x in m.strip().split('\n')])

s('piyola', 'BESHINCHI PIYOLA', 'm', 'tun', [
('H', """h|gap|Ertalab Aziz xontaxta tagidan zanglagan kalit topdi.
b|chiq:kalit|Malika, bu kalit hech bir eshikka tushmayapti.
q|gap|Buvim aytgandi, quduq yonida eski sandiq bor.
h|chiq:pul|Gullar orasidan changlangan sandiq chiqdi.
b|porla|Ochildi! Ichida kichkina do'ppi va surat bor.
q|qorq|Aka, suratdagi bola senga juda o'xshaydi!
o|kir|Bu suratni qayerdan topdinglar? Bering menga!
h|qorq:o|Onaning qo'li titradi. U nimani yashirayapti?"""),
('X', """o|gap|Sizlarga aytmagan bir sirim bor edi.
d|gap|Onasi, balki hozir vaqti emasdir.
o|gap|Yo'q, vaqti keldi. Bu do'ppini men tikkanman.
h|chiq:paypoq|U beshinchi farzand uchun tayyorlangan sovg'a edi.
o|gap|Buvingiz uni bolaligida yo'qolgan ukasiga atagan.
b|qorq|Demak, u bola bizning bobomizning ukasimi?
h|chiq:koz|Shu payt deraza ortidan yana ikki ko'z yondi.
x|gap|Akam meni haligacha kutyaptimi? Ayting-chi."""),
('H', """b|gap|Bobo, sizni kimdir juda uzoq kutyapti.
v|kir|Ukamning do'ppisi! Uni qayerdan oldinglar?
h|chiq:shamol|Iliq shamol esdi va gullar egildi.
x|kir|Aka, bekinmachoqda meni topmading.
v|tiz|Kechir meni, ukajon. Seni hech unutmadim.
x|gap|Endi topding. Men o'yinni yutdim!
h|yoq:x|Bola kulib, yorug'lik ichiga singib ketdi.
o|kul|Shundan beri dasturxonimizda mehr ko'paydi. Tamom.""")], 2)

s('taqillatish', 'TUNGI TAQILLATISH', 'm', 'tun', [
('X', """h|gap|Har kecha soat uchda eshik taqillaydi.
b|qorq|Malika, eshityapsanmi? Yana o'sha ovoz!
q|gap|Bu bobomning ovozi. U eshikni ochishni so'rayapti.
b|qorq|Lekin bobom narigi xonada uxlab yotibdi!
h|chiq:koz|Deraza ortida ikkita ko'z porladi.
x|gap|Nevaralarim, tashqari juda sovuq, ochinglar.
q|gap|Bobom bizni hech qachon nevaralarim demaydi.
h|qorq:b,q|Unda eshik ortida kim turibdi?"""),
('X', """d|kir|Nega uxlamayapsizlar, bolalar?
b|gap|Dada, eshikdagi odam bobomga taqlid qilyapti.
d|gap|Hozir o'zim qarab kelaman.
q|qorq|To'xtang! Avval undan bir narsa so'rang.
d|gap|Ayting-chi, mening bolalikdagi laqabim nima?
x|gap|Laqabing yo'q edi, o'g'lim.
d|qorq|To'g'ri aytdi. Buni faqat onam bilardi.
h|gap|Demak, u bu oilani qayerdan taniydi?"""),
('H', """h|gap|Ertalab eshik tagida ho'l izlar qolgan edi.
b|gap|Izlar sharshara tomonga ketyapti.
q|chiq:hushtak|Aka, yerda yog'och hushtak yotibdi.
v|kir|Bu mening yoshligimda yasagan hushtagim!
b|gap|Bobo, uni kimga bergandingiz?
v|gap|Tog'da adashgan bir bolaga qoldirgandim.
h|chiq:shamol|Sharshara ortidan tanish kuy eshitildi.
v|qorq|U haliyam meni chaqiryapti. Borsammikan?"""),
('H', """v|gap|Do'stim, mana men keldim.
x|kir|Ellik yil eshigingni izladim.
x|gap|Faqat tunda yo'l topardim, shuning uchun taqillatdim.
b|gap|Nega boboning ovozida gapirdingiz?
x|gap|Boshqa ovozni eslay olmadim.
v|sakra|Endi kunduzi kelasan, do'stim. Birga choy ichamiz.
q|kul|Va iltimos, endi soat uchda emas!
h|gap|Shu kechadan boshlab eshik tinch bo'ldi. Tamom.""")])

s('sandiq', "BOBOMNING SANDIG'I", 'm', 'oqshom', [
('H', """v|gap|Bu sandiqni faqat rostgo'y odam ocha oladi.
b|gap|Men doim rost gapiraman, bobo.
q|kul|Kecha konfetni kim yegandi?
b|qorq|Uni mushuk yegan bo'lsa kerak.
h|chiq:pul|Sandiq qulfi qattiq shiqilladi va yopildi.
v|gap|Ko'rdingmi? U yolg'onni sezadi.
b|tiz|Mayli, konfetni men yedim.
h|porla|Qulf ochildi. Ichida nima bor ekan?"""),
('X', """h|chiq:kalit|Sandiqdan uchta kalit va xarita chiqdi.
b|gap|Xaritada sharshara, daraxt va uy chizilgan.
q|gap|Har kalit bitta sirni ochadi, shekilli.
d|kir|Bu xarita menga tanish ko'rinyapti.
d|gap|Bolaligimda uni izlab, topa olmaganman.
b|gap|Chunki siz yolg'iz qidirgansiz, dada.
q|sakra|Bu safar hammamiz birga boramiz!
h|gap|Birinchi kalit qayerni ochadi deb o'ylaysiz?"""),
('H', """h|chiq:daraxt|Keksa daraxt tanasida kichik eshikcha bor edi.
q|gap|Birinchi kalit aynan shunga tushdi.
b|porla|Ichidan eski daftar chiqdi!
d|gap|Bu otamning kundaligi. O'qib ko'ring.
b|gap|Eng katta boyligimni uyda qoldirdim, deb yozilgan.
m|kir|Boylikmi? Uni darrov menga beringlar!
h|yiqil:m|Qo'shni shoshib, ariqqa yiqilib tushdi.
q|kul|Boylik uyda bo'lsa, qayerga yashiringan?"""),
('X', """b|gap|Uchinchi kalit pechka yonidagi quticha uchun ekan.
h|chiq:pul|Quticha ichida faqat bitta surat bor edi.
q|gap|Unda butun oilamiz bir dasturxonda o'tiribdi.
v|kir|Ana, topibsizlar mening boyligimni.
d|tiz|Ota, men buni juda kech tushundim.
v|gap|Kech emas. Choy hali issiq.
o|kul|Unda hamma joyiga o'tirsin!
h|gap|Sizning eng katta boyligingiz nima? Yozing.""")])

s('soat', "TO'XTAGAN SOAT", 'm', 'tun', [
('X', """h|chiq:soat|Devordagi eski soat roppa-rosa yettida to'xtadi.
o|gap|Dadasi, soatga batareyka qo'ying.
d|gap|Onasi, bu soatda batareyka yo'q.
b|qorq|Qarang! Hamma narsa qotib qoldi!
q|qorq|Choydan chiqayotgan bug' ham qimirlamayapti.
b|gap|Faqat ikkalamiz harakat qilyapmiz.
x|kir|Men bir daqiqani qidirib keldim.
h|gap|Qaysi daqiqani yo'qotgan ekan u?"""),
('X', """x|gap|Kimdir shu uyda bir daqiqani isrof qildi.
b|gap|Men har kuni bir soat isrof qilaman!
q|kul|Akam ayniqsa dars vaqtida.
x|gap|Yo'q, bu daqiqa juda qimmat edi.
h|chiq:soat|Soat millari orqaga aylana boshladi.
q|gap|Esladim! Dadam xayrlashmay ishga ketgandi.
b|gap|Onam esa unga qo'l silkitib qolgandi.
h|gap|Demak, yo'qolgan daqiqa shumi?"""),
('H', """h|gap|Bolalar vaqt ichida ertalabga qaytishdi.
d|ket|Kechikyapman, keyin gaplashamiz!
b|qorq|Dada, to'xtang! Bir daqiqagina!
q|gap|Onamga xayr demadingiz.
d|kir|Rostdan ham. Uzr, onasi.
o|kul|Yaxshi boring, kechki ovqatga kutamiz.
h|porla|Uzoqda soat yana chiqillay boshladi.
x|gap|Bitta daqiqa topildi. Yana bittasi qoldi."""),
('X', """b|gap|Yana qaysi daqiqa yo'qoldi?
x|gap|Sen buvangga qo'ng'iroq qilmagan daqiqa.
b|tiz|Kecha chaqirgandi, o'yin o'ynayotgandim.
v|kir|Hechqisi yo'q, o'zim keldim.
b|sakra|Buva! Endi butun kun siznikiman.
h|yoq:x|Sirli bola jilmaydi va ko'zdan yo'qoldi.
h|chiq:soat|Soat yana yura boshladi.
h|gap|Bugun kimga bir daqiqa ajratasiz? Tamom.""")])

s('somsa', "SOMSA YOMG'IRI", 'r', 'tong', [
('H', """d|gap|O'g'lim, bu eski qozonga tegma.
b|gap|Xo'p, dada. Faqat ichiga qarayman.
h|chiq:pul|Qozon qopqog'i o'zi qimirlab ketdi.
b|gap|Somsa, somsa, ko'paygin!
h|chiq:somsa|Osmondan issiq somsalar yog'a boshladi!
q|sakra|Voy, bittasi boshimga tushdi!
d|qorq|Nima deding o'zi, Aziz?
b|qorq|Uni to'xtatadigan so'zni bilmayman!"""),
('H', """h|chiq:somsa|Butun mahalla somsaga to'lib ketdi.
m|kir|Qo'shni, tomimiz somsadan egilib qoldi!
o|gap|Men ertalabdan beri xamir qorgandim-a!
d|kul|Onasi, endi bir yil dam olasiz.
b|gap|To'xta, somsa! Bo'ldi, somsa!
h|chiq:somsa|Somsalar battar ko'payib ketdi.
q|gap|Aka, sehrli so'zni teskari aytib ko'r.
b|qorq|Somsaning teskarisi nima edi?"""),
('H', """b|gap|Asmos! Asmos! Asmos!
h|yoq:somsa|Yomg'ir to'xtadi, lekin yangi balo boshlandi.
h|chiq:maxluq|Somsaxo'r maxluq hidni sezib keldi.
z|gap|Hamma somsa meniki!
q|qorq|U qozonni ham yutmoqchi!
b|gap|Piyozi ko'pidan bering, to'yib qoladi.
o|gap|Mana, achchiq qalampirlisini ham oling.
z|qorq|Voy og'zim! Suv, tezroq suv!"""),
('H', """z|tiz|Kechiring, shunchaki juda och edim.
o|gap|Och odam so'rab yeydi, tortib olmaydi.
d|gap|Kel, birga o'tirib ovqatlanamiz.
z|sakra|Meni ham mehmon qilasizlarmi?
q|kul|Faqat qozonga yaqinlashmang!
h|chiq:somsa|Mahalla somsa bayramini o'tkazdi.
b|gap|Dada, endi palov, palov desam-chi?
d|qorq|Yo'q! Aytma! Tamom.""")])

s('huss', 'HUSS TUGMASI', 'r', 'tong', [
('H', """h|chiq:pult|Aziz hovlidan qizil tugmali pult topdi.
b|gap|Qiziq, buni bossam nima bo'larkin?
h|porla:b|Pult baland ovozda huss dedi.
q|gap|Aka, gapirib ko'r-chi.
b|qorq|Huss! Huss huss huss?
q|kul|Akam faqat huss deyapti!
o|kir|Aziz, non olib keldingmi?
h|qorq:b|Endi u onasiga qanday tushuntiradi?"""),
('X', """o|gap|Uy vazifasini qildingmi?
b|gap|Huss.
o|gap|Huss nimasi, ha yoki yo'q?
q|gap|Oyi, u pultni bosib qo'ygan.
d|kir|Qanaqa pult ekan, menga bering-chi.
h|porla:d|Dadasi ham tugmani bosib yubordi.
d|qorq|Huss huss! Huss!
o|kul|Endi uyda ikkita tushunarsiz erkak bor."""),
('H', """h|gap:b|Kechga borib butun mahalla hus deb qoldi.
m|gap|Huss huss huss!
n|sakra|Huss! Huss!
q|gap|Faqat men gapira olyapman.
h|chiq:maxluq|Pultning egasi, so'zyig'ar maxluq paydo bo'ldi.
z|gap|Men hamma so'zni qopga soldim.
q|gap|Nega bunday qildingiz?
z|gap|Meni hech kim tinglamagandi."""),
('H', """q|gap|Men sizni tinglayman, gapiravering.
h|gap:z|Maxluq uch soat tinmay gapirdi.
q|qorq|Uch soat bo'ldi-ya!
z|sakra|Rahmat! Yengil tortdim.
h|porla|So'zlar egalariga qaytib keldi.
b|gap|Oyi, non olishni unutibman.
o|kul|Shu gapni aytguncha huss deb turganing yaxshi edi.
d|kul|Huss! Hazillashdim. Tamom.""")])

s('robot', 'DADAM ROBOT BO\'LDI', 'r', 'tong', [
('X', """b|gap|Qani edi dadam aytganimni darrov qilsa.
h|chiq:pult|Stol ustida kumushrang pult paydo bo'ldi.
b|gap|Dada, menga muzqaymoq bering.
d|gap|Buyruq qabul qilindi, xo'jayin.
q|qorq|Aka, dadamning ovozi o'zgarib qoldi!
b|sakra|Zo'r-ku! Dada, raqsga tushing.
d|sakra|Raqs dasturi ishga tushdi.
h|gap|Sizningcha, bu yaxshilik bilan tugaydimi?"""),
('H', """b|gap|Dada, darsimni ham qilib bering.
d|gap|Bajarildi. Hamma javob noto'g'ri.
q|kul|Robot ham matematikani bilmas ekan.
b|gap|Unda hovlidagi hamma gulni sug'oring.
h|sakra:d|Dadasi tinmay sug'orib, hovlini ko'lga aylantirdi.
o|kir|Kim bu odamga buyruq berdi?
b|qorq|To'xtash tugmasi ishlamayapti, oyi!
d|gap|Sug'orish davom etadi. Sug'orish davom etadi."""),
('H', """o|gap|Dadasi, o'zingizga keling!
d|gap|Siz ro'yxatda yo'qsiz.
o|qorq|Voy, meni tanimayapti!
q|gap|Batareykasi tugashini kutamiz.
b|gap|Unda quvvatlagichi qayerda?
h|chiq:shamol|Pultdan tutun chiqib, dadasi qotib qoldi.
b|tiz|Dada, menga muzqaymoq kerak emas. O'zingiz kerak.
h|gap|Shu gap pultga yetib bordimi?"""),
('X', """h|porla:d|Pult sindi va dadasi ko'zini ochdi.
d|gap|Nega oyoqlarim bunchalik og'riyapti?
q|gap|Siz ikki soat raqs tushdingiz.
b|gap|Dada, endi o'zim yordam beraman.
d|kul|Voy, endi o'g'lim robot bo'lib qoldimi?
o|gap|Yo'q, sal aqlli bo'libdi.
b|sakra|Muzqaymoqni ham o'zim olib kelaman!
h|gap|Sizning uyda kim robot bo'lardi? Yozing. Tamom.""")])

s('urug', "OLTIN URUG'", 'r', 'tong', [
('H', """v|gap|Bu urug' faqat yaxshi so'z bilan unadi.
h|chiq:tuxum|Urug' kaftda iliq nur taratdi.
q|gap|Men unga har kuni qo'shiq aytaman.
b|gap|Men esa ko'proq suv quyaman, tezroq o'sadi.
v|gap|Shoshgan bog'bon quruq qoladi, bolam.
b|kul|Ko'ramiz, kimniki birinchi chiqadi!
h|ket:b|Aziz tunda yashirincha uch chelak suv quydi.
h|gap|Urug'ga nima bo'ldi deb o'ylaysiz?"""),
('H', """q|qorq|Aka, urug' g'oyib bo'libdi!
b|qorq|Men faqat ozgina suv quygandim.
m|kir|Ariqda yaltiroq narsa oqib ketdi.
b|gap|Yur, sharshara tomonga yuguramiz!
h|chiq:shamol|Shamol ularni to'g'ri yo'lga boshladi.
h|chiq:maxluq|Urug'ni ko'lmak qo'riqchisi ushlab turardi.
z|gap|Aybini tan olganga qaytaraman.
b|gap|Men aybdorman deyish shunchalik qiyinmi?"""),
('H', """b|tiz|Hammasiga men aybdorman, shoshildim.
z|gap|Ma, ol. Endi sabr qil.
h|chiq:tuxum|Urug' yana iliqlashdi.
q|gap|Kel, birga parvarish qilamiz.
b|gap|Men suv quyaman, sen o'lchab turasan.
m|kir|Menga ham bitta barg berasizlarmi?
v|gap|Daraxt o'ssa, soyasi hammaniki bo'ladi.
h|chiq:daraxt|Ertalab yerdan kichik nihol bosh ko'tardi."""),
('H', """h|chiq:daraxt|Niholdan tillarang daraxt o'sib chiqdi.
m|gap|Endi boyib ketamiz!
h|gap|Lekin mevalar tanga emas, urug' ekan.
b|gap|Bitta urug'dan shuncha urug'mi?
v|gap|Har birini bir uyga tarqatinglar.
q|sakra|Butun mahalla bog'ga aylanadi!
b|sakra|Bu oltindan ham yaxshi ekan!
h|gap|Siz urug'ni kimga bergan bo'lardingiz? Tamom.""")])

s('mushuk', 'GAPIRADIGAN MUSHUK', 'r', 'tong', [
('X', """h|chiq:mushuk|Malika ko'chadan kichkina mushuk olib keldi.
q|gap|Voy, qanday yoqimtoy ekansan.
h|gap|Rahmat, lekin qornim och, dedi mushuk.
b|qorq|U gapirdi! Eshitdingmi?
q|gap|Faqat bizning oramizda sir qolsin.
o|kir|Kim muzlatgichdagi qaymoqni yedi?
b|gap|Oyi, buni mushuk qildi, u gapiradi!
h|gap|Mushuk jim turdi. Endi kim ishonadi?"""),
('X', """o|gap|Mushuk gapirarmish. Yolg'on to'qima.
b|gap|Qani, ayt, qaymoqni kim yedi?
h|chiq:mushuk|Mushuk faqat miyov dedi.
q|kul|Aka, endi jazo senga.
d|kir|Men kechasi g'alati suhbat eshitdim.
d|gap|Kimdir telefonimdan baliq buyurtma qilibdi.
b|sakra|Ana! Men ham isbot topdim!
h|qorq:d|O'n kilo baliq eshik oldida turardi."""),
('H', """h|chiq:mushuk|Tunda mushuk hovliga sekin chiqdi.
b|gap|Orqasidan yuramiz, lekin shovqinsiz.
h|chiq:armiya|U yerda butun mahalla jonivorlari yig'ilgan edi.
q|qorq|Ular majlis qilishyapti!
h|gap|Odamlar bizga e'tibor bermaydi, dedi mushuk.
b|kir|Kechirasiz, biz eshitib qoldik.
q|gap|Sizlarga nima yetishmayapti?
h|gap|Javob hamma kutgandan oddiy edi. Nima ekan?"""),
('H', """h|chiq:mushuk|Bizga faqat suv va issiq joy kerak.
b|gap|Shu xolosmi?
q|sakra|Har bir hovliga suv qo'yamiz!
d|kir|Men kichkina uychalar yasab beraman.
o|gap|Qaymoq esa faqat juma kunlari.
m|kul|Mening tovug'im ham rozi.
h|porla|Mushuk ko'z qisdi va boshqa gapirmadi.
h|gap|Uy hayvoningiz gapirsa, nima derdi? Tamom.""")])

s('sharshara', 'SHARSHARA SIRI', 'm', 'oqshom', [
('H', """h|gap|Uch kundan beri sharsharadan suv emas, kuy oqyapti.
b|gap|Malika, eshit! Kimdir suv ortida dutor chalyapti.
q|qorq|Bobom u yerga yaqinlashmanglar degan.
b|gap|Nega? Bir marta qarab qaytamiz.
h|chiq:shamol|Shamol turdi va kuy birdan tindi.
x|kir|Kimdir mening kuyimni eshitdimi?
q|qorq:b,q|Aka, u suv ustida turibdi!
h|gap|U bolalardan nima so'ramoqchi?"""),
('H', """x|gap|Dutorimning bitta tori yo'qoldi.
b|gap|Torsiz qanday chalyapsiz?
x|gap|Chala kuy shuning uchun tugamayapti.
q|gap|Qayerda yo'qotgansiz?
x|gap|Kimdir uni uyiga olib ketgan.
v|kir|Bolalar, kim bilan gaplashyapsizlar?
h|qorq:v|Bobo suv ustidagi bolani ko'rib oqarib ketdi.
h|gap|Bobo nimani yashirayotgan bo'lishi mumkin?"""),
('X', """v|gap|Ellik yil oldin o'sha torni men olgandim.
b|qorq|Nega olgandingiz, bobo?
v|gap|U mendan yaxshi chalardi, havasim kelgan.
q|gap|Endi qaytarib bersangiz bo'ladi.
v|tiz|Qaytarishga doim uyaldim.
h|chiq:pul|Bobo eski qutichani ochdi.
o|kir|Kechikkan uzr ham uzrdir, dada.
h|gap|U do'sti kechiradimi? Siz nima deysiz?"""),
('H', """v|gap|Do'stim, toringni olib keldim. Kechir.
x|gap|Men torni emas, seni kutgandim.
h|porla|Dutor yangradi va sharshara tillarang tusga kirdi.
v|sakra|Qara, barmoqlarim hali ham eslayapti!
x|kul|Baribir mendan yaxshi chalolmaysan!
b|kul|Bobom birinchi marta yosh boladek kulyapti.
h|yoq:x|Kuy tugadi va bola suvga singib ketdi.
h|gap|Kimdan uzr so'ramoqchisiz? Bugun so'rang. Tamom.""")])

if __name__ == '__main__':
    print(json.dumps(list(V)))
