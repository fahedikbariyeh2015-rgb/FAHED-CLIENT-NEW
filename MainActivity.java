package com.fahed.client;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(24),dp(36),dp(24),dp(24)); root.setBackgroundColor(0xFF080B16);
        TextView title = new TextView(this); title.setText("FAHED CLIENT"); title.setTextColor(0xFFFFFFFF); title.setTextSize(28); title.setGravity(Gravity.CENTER); title.setTypeface(null,1);
        TextView sub = new TextView(this); sub.setText("Android floating client prototype\n\nAllow display over other apps, then start the floating button. Open Minecraft and tap FAHED to open your client window."); sub.setTextColor(0xFFB9C2D8); sub.setTextSize(16); sub.setGravity(Gravity.CENTER); sub.setPadding(0,dp(20),0,dp(24));
        Button permission = new Button(this); permission.setText("ALLOW DISPLAY OVER OTHER APPS"); permission.setOnClickListener(v -> { Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())); startActivity(i); });
        Button start = new Button(this); start.setText("START FAHED FLOATING BUTTON"); start.setOnClickListener(v -> { if (Settings.canDrawOverlays(this)) { Intent i = new Intent(this, OverlayService.class); startForegroundService(i); finish(); } else { permission.performClick(); } });
        root.addView(title); root.addView(sub); root.addView(permission); root.addView(start); setContentView(root);
    }
}
