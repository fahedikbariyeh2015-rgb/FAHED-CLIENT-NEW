package com.fahed.client;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Collections;
import java.util.List;

public class MainActivity extends Activity {

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(25), dp(18), dp(18));
        root.setBackgroundColor(0xFF080B16);

        TextView title = new TextView(this);
        title.setText("FAHED CLIENT");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);

        TextView subtitle = new TextView(this);
        subtitle.setText("CHOOSE AN APP TO OPEN");
        subtitle.setTextColor(0xFF22D3EE);
        subtitle.setTextSize(14);
        subtitle.setPadding(0, dp(18), 0, dp(12));

        Button permission = new Button(this);
        permission.setText("ALLOW DISPLAY OVER OTHER APPS");
        permission.setOnClickListener(v -> {
            Intent i = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(i);
        });

        TextView appsTitle = new TextView(this);
        appsTitle.setText("YOUR INSTALLED APPS");
        appsTitle.setTextColor(0xFFFFFFFF);
        appsTitle.setTextSize(16);
        appsTitle.setPadding(0, dp(16), 0, dp(8));

        ScrollView scroll = new ScrollView(this);
        LinearLayout appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);

        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();
        List<ResolveInfo> apps =
            pm.queryIntentActivities(query, 0);

        Collections.sort(apps, (a, b) ->
            a.loadLabel(pm).toString().compareToIgnoreCase(
                b.loadLabel(pm).toString()
            )
        );

        int count = 0;

        for (ResolveInfo app : apps) {
            String packageName = app.activityInfo.packageName;

            if (packageName.equals(getPackageName())) {
                continue;
            }

            String appName = app.loadLabel(pm).toString();

            Button appButton = new Button(this);
            appButton.setText("▶  " + appName);
            appButton.setTextSize(14);

            appButton.setOnClickListener(v -> openSelectedApp(packageName));

            appList.addView(appButton);
            count++;
        }

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("No launchable apps found.");
            empty.setTextColor(0xFFFFFFFF);
            appList.addView(empty);
        }

        scroll.addView(appList);

        root.addView(title);
        root.addView(subtitle);
        root.addView(permission);
        root.addView(appsTitle);
        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        setContentView(root);
    }

    private void openSelectedApp(String packageName) {

        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(i);
            return;
        }

        Intent service = new Intent(this, OverlayService.class);
        startForegroundService(service);

        new Handler().postDelayed(() -> {
            Intent launch = getPackageManager()
                .getLaunchIntentForPackage(packageName);

            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launch);
            }
        }, 500);
    }
}
