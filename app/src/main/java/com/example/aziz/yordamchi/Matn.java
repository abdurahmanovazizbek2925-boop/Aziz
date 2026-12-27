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

    private static double nisbat(String a, String b) {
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
