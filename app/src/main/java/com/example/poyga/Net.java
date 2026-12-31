package com.example.poyga;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Wi-Fi (yoki hotspot) orqali do'stlar bilan o'ynash, UDP. 4 kishigacha. */
class Net {
    static final int PORT = 47777;
    final boolean host;
    volatile boolean boshlandi = false;
    volatile int men = -1, karta = 0, odam = 1;
    private DatagramSocket s;
    private final ArrayList<InetSocketAddress> mijoz = new ArrayList<>();
    private volatile InetSocketAddress server;
    private final ConcurrentLinkedQueue<String> navbat = new ConcurrentLinkedQueue<>();
    private final ExecutorService yuboruvchi = Executors.newSingleThreadExecutor();
    private volatile boolean yopiq = false;
    private long oxirgi = 0;

    Net(boolean host, int karta) throws Exception {
        this.host = host;
        this.karta = karta;
        s = host ? new DatagramSocket(PORT) : new DatagramSocket();
        s.setBroadcast(true);
        if (host) men = 0;
        new Thread(this::tinglash).start();
        if (!host) new Thread(this::qidirish).start();
    }

    private void qidirish() {
        while (!yopiq && !boshlandi) {
            try {
                ArrayList<InetAddress> manzil = new ArrayList<>();
                manzil.add(InetAddress.getByName("255.255.255.255"));
                for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces()))
                    for (InterfaceAddress a : n.getInterfaceAddresses())
                        if (a.getBroadcast() != null) manzil.add(a.getBroadcast());
                for (InetAddress a : manzil) jonat("SALOM", new InetSocketAddress(a, PORT));
                Thread.sleep(700);
            } catch (Exception ignored) { }
        }
    }

    private void tinglash() {
        byte[] b = new byte[1024];
        while (!yopiq) {
            try {
                DatagramPacket p = new DatagramPacket(b, b.length);
                s.receive(p);
                String x = new String(p.getData(), 0, p.getLength(), "UTF-8");
                InetSocketAddress kim = (InetSocketAddress) p.getSocketAddress();
                String[] q = x.split(" ");
                if (host && q[0].equals("SALOM")) {
                    synchronized (mijoz) {
                        if (!mijoz.contains(kim) && mijoz.size() < 3 && !boshlandi) mijoz.add(kim);
                        odam = mijoz.size() + 1;
                        int n = mijoz.indexOf(kim);
                        if (n >= 0) jonat("SEN " + (n + 1) + " " + karta, kim);
                    }
                } else if (!host && q[0].equals("SEN")) {
                    server = kim;
                    men = Integer.parseInt(q[1]);
                    karta = Integer.parseInt(q[2]);
                } else {
                    if (!host && q[0].equals("H")) boshlandi = true;
                    if (navbat.size() < 200) navbat.add(x);
                }
            } catch (Exception e) {
                if (yopiq) return;
            }
        }
    }

    private void jonat(String x, InetSocketAddress kimga) {
        try {
            byte[] b = x.getBytes("UTF-8");
            s.send(new DatagramPacket(b, b.length, kimga));
        } catch (Exception ignored) { }
    }

    /** kelgan xabarlarni o'yinga qo'llaydi */
    void qabul(Game g) {
        String x;
        while ((x = navbat.poll()) != null) {
            try {
                String[] q = x.split(" ");
                if (q[0].equals("M") && host) oqi(g, Integer.parseInt(q[1]), q, 2);
                if (q[0].equals("H") && !host)
                    for (int i = 0, k = 1; i < Game.SONI; i++, k += 4)
                        if (i != men) oqi(g, i, q, k);
            } catch (Exception ignored) { }
        }
    }

    private void oqi(Game g, int i, String[] q, int k) {
        Mashina c = g.m[i];
        if (host) c.tur = 2;
        c.nx = Float.parseFloat(q[k]);
        c.nz = Float.parseFloat(q[k + 1]);
        c.nb = Float.parseFloat(q[k + 2]);
        c.tezlik = Float.parseFloat(q[k + 3]);
    }

    void yubor(Game g) {
        long t = System.currentTimeMillis();
        if (t - oxirgi < 50) return;
        oxirgi = t;
        final String x;
        if (host) {
            if (!boshlandi) return;
            StringBuilder sb = new StringBuilder("H");
            for (Mashina c : g.m) sb.append(holat(c));
            x = sb.toString();
        } else {
            if (server == null || !boshlandi) return;
            x = "M " + men + holat(g.m[men]);
        }
        yuboruvchi.execute(() -> {
            if (host) synchronized (mijoz) { for (InetSocketAddress a : mijoz) jonat(x, a); }
            else jonat(x, server);
        });
    }

    private static String holat(Mashina c) {
        return " " + c.x + " " + c.z + " " + c.burchak + " " + c.tezlik;
    }

    void yop() {
        yopiq = true;
        yuboruvchi.shutdown();
        s.close();
    }
}
