package com.ryan.blastai;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    TextView status;
    @Override public void onCreate(Bundle b) { super.onCreate(b);
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(32,48,32,32);
        TextView title=new TextView(this); title.setText("Blast AI"); title.setTextSize(28); title.setTextColor(Color.BLACK); l.addView(title);
        TextView info=new TextView(this); info.setText("Bot ringan khusus 2048 Blast. Membaca papan dari layar lalu memilih pasangan angka yang sama."); info.setTextSize(16); l.addView(info);
        status=new TextView(this); status.setText("Status: belum diaktifkan"); status.setPadding(0,32,0,32); l.addView(status);
        Button access=new Button(this); access.setText("1. Aktifkan Accessibility"); access.setOnClickListener(v->{ startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }); l.addView(access);
        Button game=new Button(this); game.setText("2. Buka 2048 Blast"); game.setOnClickListener(v->{ try { Intent i=getPackageManager().getLaunchIntentForPackage("com.unicostudio.blast2048"); if(i!=null) startActivity(i); else Toast.makeText(this,"2048 Blast belum terpasang",Toast.LENGTH_LONG).show(); } catch(Exception e){} }); l.addView(game);
        Button start=new Button(this); start.setText("3. Mulai / Berhenti Bot"); start.setOnClickListener(v->{ BlastAccessibilityService.RUNNING=!BlastAccessibilityService.RUNNING; status.setText("Bot: "+(BlastAccessibilityService.RUNNING?"AKTIF":"BERHENTI")); }); l.addView(start);
        TextView note=new TextView(this); note.setText("Catatan: versi awal menggunakan computer vision ringan berbasis warna. Uji dulu beberapa langkah; jangan gunakan power-up otomatis."); note.setTextSize(13); note.setPadding(0,24,0,0); l.addView(note);
        setContentView(l);
    }
}
