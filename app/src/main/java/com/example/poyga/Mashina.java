package com.example.poyga;

class Mashina {
    float x, z, burchak, tezlik;
    int idx, aylana, otgan;      // otgan: startdan beri bosib o'tilgan nuqtalar
    int tur;                     // 0 o'zim, 1 bot, 2 do'st
    float kuch = 1, chiziq;      // botlar uchun
    float nx, nz, nb;            // do'stning tarmoqdan kelgan holati
    boolean bor = true;
    float vaqt = -1;             // marraga yetgan vaqti
}
