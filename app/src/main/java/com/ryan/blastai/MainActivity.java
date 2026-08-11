package com.ryan.blastai;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    TextView status;
    SeekBar topBar, bottomBar;
    Button accessibility, start, stop;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32,32,32,32);

        TextView title = new TextView(this);
        title.setText("BlastAI v2.1");
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView info = new TextView(this);
        info.setText("\nBot 2048 Blast: baca papan 8×5 → cari kelompok → tap satu tile → baca ulang.\n\nPastikan game berada dalam posisi portrait dan papan terlihat penuh.");
        info.setTextSize(16);
        root.addView(info);

        status = new TextView(this);
        status.setText("Status: cek Accessibility...");
        status.setTextSize(16);
        root.addView(status);

        accessibility = new Button(this);
        accessibility.setText("Buka Pengaturan Accessibility");
        root.addView(accessibility);
        accessibility.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        TextView t1 = new TextView(this);
        t1.setText("\nBatas atas papan: 10% layar");
        root.addView(t1);

        topBar = new SeekBar(this);
        topBar.setMax(30);
        topBar.setProgress(12);
        root.addView(topBar);

        TextView t2 = new TextView(this);
        t2.setText("Batas bawah papan: 90% layar");
        root.addView(t2);

        bottomBar = new SeekBar(this);
        bottomBar.setMax(100);
        bottomBar.setProgress(82);
        root.addView(bottomBar);

        start = new Button(this);
        start.setText("START BOT");
        root.addView(start);
        start.setOnClickListener(v -> {
            BlastAccessibilityService.startBot(
                topBar.getProgress() / 100f,
                bottomBar.getProgress() / 100f
            );
            status.setText("Status: BOT AKTIF");
        });

        stop = new Button(this);
        stop.setText("STOP BOT");
        root.addView(stop);
        stop.setOnClickListener(v -> {
            BlastAccessibilityService.stopBot();
            status.setText("Status: BOT BERHENTI");
        });

        setContentView(root);
    }

    @Override protected void onResume() {
        super.onResume();
        status.setText(BlastAccessibilityService.isRunning()
                ? "Status: BOT AKTIF" : "Status: siap");
    }
}
