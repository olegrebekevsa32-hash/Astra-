package com.astra.client;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;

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
                Intent launchIntent = getPackageManager()
                    .getLaunchIntentForPackage("com.mojang.minecraftpe");
                if (launchIntent == null) {
                    Toast.makeText(MainActivity.this,
                        "Minecraft Bedrock не найден. Для игры установи официальную версию Minecraft.",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                try {
                    startActivity(launchIntent);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this,
                        "Не удалось открыть Minecraft.",
                        Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.removeJavascriptInterface("Android");
            webView.destroy();
        }
        super.onDestroy();
    }
}