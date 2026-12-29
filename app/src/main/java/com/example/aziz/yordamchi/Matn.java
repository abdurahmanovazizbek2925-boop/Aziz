package com.example.aziz.yordamchi;

import java.util.Locale;

/** O'zbekcha matnni solishtirish uchun yordamchi. */
final class Matn {
    private Matn() { }

    private static final String[][] KIRIL = {
            {"а","a"},{"б","b"},{"в","v"},{"г","g"},{"д","d"},{"е","e"},{"ё","yo"},{"ж","j"},{"з","z"},{"и","i"},
            {"й","y"},{"к","k"},{"л","l"},{"м","m"},{"н","n"},{"о","o"},{"п","p"},{"р","r"},{"с","s"},{"т","t"},
            {"у","u"},{"ф","f"},{"х","x"},{"ц","ts"},{"ч","ch"},{"ш","sh"},{"ъ",""},{"ы","i"},{"ь",""},{"э","e"},
            {"ю","yu"},{"я","ya"},{"ў","o"},{"қ","q"},{"ғ","g"},{"ҳ","h"}};

    static String toza(String s) {
        if (s == null) return "";
        s = s.toLowerCase(Locale.ROOT);
        for (String[] k : KIRIL) s = s.replace(k[0], k[1]);
        s = s.replaceAll("['`\u2018\u2019\u02BB\u02BC]", "");
        return s.replaceAll("[^a-z0-9+ ]", " ").replaceAll("\\s+", " ").trim();
    }

    /** inglizcha nomlarni aytilishiga yaqinlashtiradi */
    static String ohang(String s) {
        return toza(s).replace("ck", "k").replace("ch", "#").replace("c", "k").replace("#", "ch")
                .replace("w", "v").replace("ph", "f").replace("ee", "i").replace("oo", "u")
                .replaceAll("(.)\\1", "$1");
    }

    /** 0..1 - ikki nom qanchalik o'xshash */
    static double oxshash(String izlangan, String nom) {
        String a = toza(izlangan).replace(" ", ""), b = toza(nom).replace(" ", "");
        if (a.isEmpty() || b.isEmpty()) return 0;
        if (a.equals(b)) return 1;
        double eng = nisbat(a, b);
        for (String soz : toza(nom).split(" ")) {
            if (soz.equals(a)) return 0.95;
            eng = Math.max(eng, nisbat(a, soz) * 0.93);
        }
        if (a.length() >= 3 && b.startsWith(a)) eng = Math.max(eng, 0.88);
        else if (a.length() >= 3 && b.contains(a)) eng = Math.max(eng, 0.78);
        return eng;
    }

    private static final String[] BIRLIK = {"nol", "bir", "ikki", "uch", "tort", "besh", "olti", "yetti", "sakkiz", "toqqiz"};
    private static final String[] ONLIK = {"on", "yigirma", "ottiz", "qirq", "ellik", "oltmish", "yetmish", "sakson", "toqson"};

    private static int qaysi(String[] a, String s) {
        for (int i = 0; i < a.length; i++)
            if (s.equals(a[i]) || s.equals(a[i] + "ga") || s.equals(a[i] + "ni")) return i;
        return -1;
    }

    static int sonSozlari(String t) {
        int n = 0;
        for (String s : t.split(" "))
            if (qaysi(BIRLIK, s) >= 0 || qaysi(ONLIK, s) >= 0 || s.equals("yuz")) n++;
        return n;
    }

    /** "qirq besh oltmish yetti" -> "45 67", "toqqiz yuz toqson sakkiz" -> "998" */
    static String raqamla(String t) {
        StringBuilder o = new StringBuilder();
        int son = -1;
        for (String s : t.split(" ")) {
            int b = qaysi(BIRLIK, s), on = qaysi(ONLIK, s);
            if (s.equals("yuz")) son = son > 0 && son < 10 ? son * 100 : qosh(o, son, 100);
            else if (on >= 0) {
                int v = (on + 1) * 10;
                son = son >= 100 && son % 100 == 0 ? son + v : qosh(o, son, v);
            } else if (b >= 0) {
                if (b > 0 && son >= 10 && son % 10 == 0) son += b;
                else son = qosh(o, son, b);
            } else {
                if (son >= 0) o.append(son).append(' ');
                son = -1;
                o.append(s).append(' ');
            }
        }
        if (son >= 0) o.append(son);
        return o.toString().trim();
    }

    private static int qosh(StringBuilder o, int oldingi, int yangi) {
        if (oldingi >= 0) o.append(oldingi).append(' ');
        return yangi;
    }

    static double nisbat(String a, String b) {
        int[] oldin = new int[b.length() + 1], hozir = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) oldin[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            hozir[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int f = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                hozir[j] = Math.min(Math.min(hozir[j - 1] + 1, oldin[j] + 1), oldin[j - 1] + f);
            }
            int[] x = oldin; oldin = hozir; hozir = x;
        }
        return 1.0 - (double) oldin[b.length()] / Math.max(a.length(), b.length());
    }
}
