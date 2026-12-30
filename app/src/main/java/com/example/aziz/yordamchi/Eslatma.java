package com.example.aziz.yordamchi;

import android.app.*;
import android.content.*;
import android.os.Build;

/** Reja yoki namoz vaqti kelganda: bildirishnoma va ovozli eslatma. */
public class Eslatma extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        String ish = i.getStringExtra("ish");
        NotificationManager n = c.getSystemService(NotificationManager.class);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            n.createNotificationChannel(new NotificationChannel("eslatma", "Eslatmalar", NotificationManager.IMPORTANCE_HIGH));
            b = new Notification.Builder(c, "eslatma");
        } else b = new Notification.Builder(c);
        try { n.notify((int) System.currentTimeMillis(), b.setSmallIcon(R.mipmap.ic_launcher).setContentTitle("AI Aziz").setContentText(ish).build()); }
        catch (Exception ignored) { }
        PendingResult r = goAsync();
        Ovoz o = new Ovoz(c);
        o.gapir(ish, false, () -> { o.yop(); r.finish(); });
    }
}
