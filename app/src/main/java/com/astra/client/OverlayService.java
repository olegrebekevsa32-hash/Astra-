package com.astra.client;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private LinearLayout root;
    private LinearLayout panel;
    private WindowManager.LayoutParams params;

    @Override public void onCreate() {
        super.onCreate();
        startAsForeground();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.END);
        root.setPadding(8, 8, 8, 8);

        Button bubble = new Button(this);
        bubble.setText("✦ A");
        bubble.setTextColor(Color.WHITE);
        bubble.setTextSize(18);
        bubble.setAllCaps(false);
        bubble.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(112, 93, 220)));
        root.addView(bubble, new LinearLayout.LayoutParams(dp(58), dp(54)));

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.rgb(15, 17, 31));
        panel.setVisibility(LinearLayout.GONE);
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("  ASTRA CLIENT  •  IN-GAME MENU");
        title.setTextColor(Color.WHITE);
        title.setTextSize(13);
        bar.addView(title, new LinearLayout.LayoutParams(0, dp(42), 1));
        Button close = new Button(this);
        close.setText("×");
        bar.addView(close, new LinearLayout.LayoutParams(dp(48), dp(42)));
        panel.addView(bar);
        WebView web = new WebView(this);
        web.setBackgroundColor(Color.rgb(12, 14, 25));
        web.getSettings().setJavaScriptEnabled(true);
        web.setWebViewClient(new WebViewClient());
        panel.addView(web, new LinearLayout.LayoutParams(dp(350), dp(470)));
        web.loadUrl("file:///android_asset/index.html");
        root.addView(panel);
        bubble.setOnClickListener(v -> panel.setVisibility(panel.getVisibility() == LinearLayout.VISIBLE ? LinearLayout.GONE : LinearLayout.VISIBLE));
        close.setOnClickListener(v -> panel.setVisibility(LinearLayout.GONE));

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.RIGHT;
        params.x = dp(12);
        params.y = dp(90);
        windowManager.addView(root, params);
    }

    private void startAsForeground() {
        String channel = "astra_overlay";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(channel, "ASTRA overlay", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(c);
            Notification n = new Notification.Builder(this, channel)
                .setContentTitle("ASTRA CLIENT")
                .setContentText("Плавающее меню готово")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build();
            startForeground(731, n);
        }
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public int onStartCommand(Intent intent, int flags, int startId) { return START_STICKY; }

    @Override public void onDestroy() {
        if (root != null && root.getParent() != null) windowManager.removeView(root);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
