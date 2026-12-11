package com.mywifi.hotspot;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import java.util.Random;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 60, 40, 40);

        TextView title = new TextView(this);
        title.setText("إدارة شبكة الواي فاي والكروت");
        title.setTextSize(22);

        Button btnOpen = new Button(this);
        btnOpen.setText("1. فتح الشبكة وتشغيل نظام الكروت");

        Button btnWifiSettings = new Button(this);
        btnWifiSettings.setText("2. الذهاب إلى إعدادات الواي فاي في الهاتف");

        Button btnNewCard = new Button(this);
        btnNewCard.setText("3. توليد كرت جديد");

        TextView tvCards = new TextView(this);
        tvCards.setTextSize(16);
        tvCards.setPadding(0, 30, 0, 0);
        tvCards.setText("الكروت المعتمدة الجاهزة:\n" + HotspotEngine.cards.toString());

        btnOpen.setOnClickListener(v -> {
            HotspotEngine.startFirewall("192.168.43.1");
            if (!HotspotEngine.isRunning) {
                new HotspotEngine().start();
            }
            Toast.makeText(this, "تم تفعيل السيرفر! تأكد من تشغيل نقطة الاتصال (Hotspot)", Toast.LENGTH_LONG).show();
        });

        btnWifiSettings.setOnClickListener(v -> {
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        });

        btnNewCard.setOnClickListener(v -> {
            String newCode = String.valueOf(100000 + new Random().nextInt(900000));
            HotspotEngine.cards.add(newCode);
            tvCards.setText("تم إضافة الكرت: " + newCode + "\n\nالكروت المعتمدة الجاهزة:\n" + HotspotEngine.cards.toString());
        });

        layout.addView(title);
        layout.addView(btnOpen);
        layout.addView(btnWifiSettings);
        layout.addView(btnNewCard);
        layout.addView(tvCards);
        setContentView(layout);
    }
}
