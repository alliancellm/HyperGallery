package com.nicemensclub.hypergallery;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    WebView webView = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        webView = findViewById(R.id.webview);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);

            // GÜVENLİK VE ERİŞİM AYARLARI
        webSettings.setAllowFileAccess(true); // Dosya erişimine izin ver
        webSettings.setAllowContentAccess(true); // İçerik erişimine izin ver
        webSettings.setAllowFileAccessFromFileURLs(true); // Dosyalar arası erişim (Çok kritik)
        webSettings.setAllowUniversalAccessFromFileURLs(true); // Farklı dosya orijinleri için erişim

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url); // Sayfa içi linklerin uygulama içinde açılmasını sağlar
                return true;
            }
        });

        webView.loadUrl("file:///android_asset/index.html");
    }
}