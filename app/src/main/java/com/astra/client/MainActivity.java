package com.astra.client;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;
    private boolean menuVisible = true;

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
                try {
                    startActivity(launchIntent);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this,
                        "Не удалось запустить Minecraft.",
                        Toast.LENGTH_LONG).show();
                }
            });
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
