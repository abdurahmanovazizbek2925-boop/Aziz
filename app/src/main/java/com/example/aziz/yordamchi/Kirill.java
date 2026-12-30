package com.example.aziz.yordamchi;

import java.util.regex.*;

/** Lotin o'zbekchani (raqamlar bilan) ovoz modeli uchun kirillga o'giradi. */
final class Kirill {
    private static final String[] BIR = {"", "bir", "ikki", "uch", "to'rt", "besh", "olti", "yetti", "sakkiz", "to'qqiz"};
    private static final String[] ON = {"", "o'n", "yigirma", "o'ttiz", "qirq", "ellik", "oltmish", "yetmish", "sakson", "to'qson"};

    static String son(long n) {
        if (n == 0) return "nol";
        StringBuilder s = new StringBuilder();
        if (n >= 1000000) { s.append(son(n / 1000000)).append(" million "); n %= 1000000; }
        if (n >= 1000) { s.append(son(n / 1000)).append(" ming "); n %= 1000; }
        if (n >= 100) { s.append(BIR[(int) (n / 100)]).append(" yuz "); n %= 100; }
        s.append(ON[(int) (n / 10)]).append(' ').append(BIR[(int) (n % 10)]);
        return s.toString().trim();
    }

    static String ogir(String m) {
        Matcher r = Pattern.compile("\\d+").matcher(m);
        StringBuffer b = new StringBuffer();
        while (r.find()) r.appendReplacement(b, r.group().length() < 10 ? " " + son(Long.parseLong(r.group())) + " " : "");
        r.appendTail(b);
        String s = b.toString().toLowerCase().replaceAll("[‘’ʻʼ`´]", "'")
                .replace("o'", "ў").replace("g'", "ғ").replace("sh", "ш").replace("ch", "ч")
                .replace("yo", "ё").replace("yu", "ю").replace("ya", "я").replace("ye", "е")
                .replaceAll("(?<![a-zа-яўғ])e", "э").replace("'", "ъ");
        String lotin = "abdefghijklmnopqrstuvxyzcw", kir = "абдэфгҳижклмнопқрстувхйзсв";
        StringBuilder o = new StringBuilder();
        for (char h : s.toCharArray()) {
            int i = lotin.indexOf(h);
            o.append(h == 'e' ? 'е' : i >= 0 ? kir.charAt(i) : h);
        }
        return o.toString();
    }
}
