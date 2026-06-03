package com.nicemensclub.hypergallery.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

import com.nicemensclub.hypergallery.R;
import com.nicemensclub.hypergallery.storage.StorageManager;
import com.nicemensclub.hypergallery.ui.dashboard.DashboardActivity;
import com.nicemensclub.hypergallery.web.JavaScriptBridge;

public class LoginActivity extends AppCompatActivity {
    private WebView webView;
    private WebView hiddenWebView;
    private StorageManager storageManager;
    private JavaScriptBridge javaScriptBridge;
    private static final String API_BASE_URL = "https://hyper.gt.tc/api";
    private boolean securityWallBypassed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // CookieManager'ı başlat
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        storageManager = new StorageManager(this);

        if (storageManager.isLoggedIn()) {
            navigateToDashboard();
            return;
        }

        webView = findViewById(R.id.webview);

        setupHiddenWebView();
        setupWebView();
        
        // Güvenlik duvarını aş ve bekle
        bypassSecurityWall();
    }

    private void setupHiddenWebView() {
        hiddenWebView = new WebView(this);
        hiddenWebView.getSettings().setJavaScriptEnabled(true);
        hiddenWebView.getSettings().setDomStorageEnabled(true);
        hiddenWebView.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        hiddenWebView.getSettings().setUserAgentString("Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
        hiddenWebView.setVisibility(WebView.GONE);
        
        CookieManager.getInstance().setAcceptThirdPartyCookies(hiddenWebView, true);
        
        hiddenWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // 3 saniye bekle, JavaScript'in çalışması ve cookie'nin set olması için
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    String cookies = CookieManager.getInstance().getCookie(url);
                    android.util.Log.d("LoginActivity", "Security wall bypassed, cookies: " + cookies);
                    securityWallBypassed = true;
                    javaScriptBridge.setSecurityWallBypassed(true);
                }, 3000);
            }
        });
    }

    private void bypassSecurityWall() {
        hiddenWebView.loadUrl(API_BASE_URL + "/auth/login.php");
    }

    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowContentAccess(true);
        webSettings.setAllowFileAccessFromFileURLs(true);
        webSettings.setAllowUniversalAccessFromFileURLs(true);
        webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        webView.setWebViewClient(new WebViewClient());

        javaScriptBridge = new JavaScriptBridge(this, null);
        javaScriptBridge.setWebView(webView);
        webView.addJavascriptInterface(javaScriptBridge, "AndroidBridge");

        webView.loadUrl("file:///android_asset/login.html");
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webView != null) {
            webView.removeJavascriptInterface("AndroidBridge");
        }
        if (hiddenWebView != null) {
            hiddenWebView.destroy();
        }
    }
}
