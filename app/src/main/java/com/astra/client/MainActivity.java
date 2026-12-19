package com.astra.client;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.net.Uri;
import android.view.KeyEvent;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;
    private boolean menuVisible = true;
    private static final int OVERLAY_PERMISSION_REQUEST = 731;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        webView.setBackgroundColor(0xFF090B12);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.addJavascriptInterface(new AndroidBridge(), "Android");
        webView.setWebViewClient(new WebViewClient());
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    public class AndroidBridge {
        @JavascriptInterface
        public void launchMinecraft() {
            runOnUiThread(() -> {
                Intent launchIntent = getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
                if (launchIntent == null) {
                    Toast.makeText(MainActivity.this,
                        "Minecraft Bedrock не найден. Установи игру и попробуй снова.",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                if (!Settings.canDrawOverlays(MainActivity.this)) {
                    Toast.makeText(MainActivity.this,
                        "Разреши ASTRA CLIENT отображаться поверх других приложений.",
                        Toast.LENGTH_LONG).show();
                    Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                    startActivityForResult(permission, OVERLAY_PERMISSION_REQUEST);
                    return;
                }
                startAstraAndMinecraft(launchIntent);
            });
        }
    }

    private void startAstraAndMinecraft(Intent launchIntent) {
        try {
            startService(new Intent(this, OverlayService.class));
            startActivity(launchIntent);
            Toast.makeText(this, "ASTRA overlay запущен. Нажми плавающую кнопку A.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось запустить ASTRA overlay.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OVERLAY_PERMISSION_REQUEST) {
            if (Settings.canDrawOverlays(this)) {
                Intent game = getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
                if (game != null) startAstraAndMinecraft(game);
            } else {
                Toast.makeText(this, "Без этого разрешения меню не появится поверх Minecraft.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_J) {
            menuVisible = !menuVisible;
            if (webView != null) {
                webView.evaluateJavascript(
                    "document.getElementById('menu').classList.toggle('hidden', " + !menuVisible + ");",
                    null
                );
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}
