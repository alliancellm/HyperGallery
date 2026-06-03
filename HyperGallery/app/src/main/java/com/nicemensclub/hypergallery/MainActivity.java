package com.nicemensclub.hypergallery;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.nicemensclub.hypergallery.network.NetworkClient;
import com.nicemensclub.hypergallery.network.model.APIResponse;
import com.nicemensclub.hypergallery.storage.StorageManager;
import com.nicemensclub.hypergallery.utils.AuthUtils;
import com.nicemensclub.hypergallery.web.JavaScriptBridge;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity implements JavaScriptBridge.GalleryCallback {
    private static final String TAG = "MainActivity";
    private static final int MAX_IMAGE_SIZE = 1024;
    private static final int COMPRESSION_QUALITY = 80;
    private static final String API_BASE_URL = "https://hyper.gt.tc/api";
    
    private WebView webView;
    private WebView hiddenWebView;
    private StorageManager storageManager;
    private JavaScriptBridge javaScriptBridge;
    private NetworkClient networkClient;

    private ActivityResultLauncher<Intent> pickImageLauncher;
    private boolean securityWallBypassed = false;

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

        // CookieManager'ı başlat
        CookieManager.getInstance().setAcceptCookie(true);

        storageManager = new StorageManager(this);
        networkClient = new NetworkClient(this);

        if (!storageManager.isLoggedIn()) {
            AuthUtils.redirectToLogin(this);
            finish();
            return;
        }

        if (storageManager.getGroupId() == null) {
            Intent intent = new Intent(this, com.nicemensclub.hypergallery.ui.dashboard.DashboardActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        webView = findViewById(R.id.webview);

        setupHiddenWebView();
        setupWebView();
        setupImagePicker();
        
        // Güvenlik duvarını aş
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
                Log.d(TAG, "Hidden WebView finished loading: " + url);
                // 3 saniye bekle, JavaScript'in çalışması ve cookie'nin set olması için
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    securityWallBypassed = true;
                    Log.d(TAG, "Security wall bypassed");
                    // Cookie'yi al
                    String cookies = CookieManager.getInstance().getCookie(url);
                    Log.d(TAG, "Cookies: " + cookies);
                    javaScriptBridge.setSecurityWallBypassed(true);
                }, 3000);
            }
        });
    }

    private void bypassSecurityWall() {
        // Gizli WebView ile API endpoint'ine istek at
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

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());

        javaScriptBridge = new JavaScriptBridge(this, this);
        javaScriptBridge.setWebView(webView);
        webView.addJavascriptInterface(javaScriptBridge, "AndroidBridge");

        webView.loadUrl("file:///android_asset/index.html");
    }

    private void setupImagePicker() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        handleImageSelection(imageUri);
                    }
                });
    }

    @Override
    public void onUploadRequested() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    @Override
    public void onRefreshRequested() {
        webView.loadUrl("file:///android_asset/index.html");
    }

    private void handleImageSelection(Uri imageUri) {
        try {
            File compressedFile = compressImage(imageUri);
            if (compressedFile != null) {
                uploadPhoto(compressedFile);
            } else {
                webView.evaluateJavascript("javascript:showToast('Fotoğraf işlenirken hata oluştu')", null);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error handling image selection", e);
            webView.evaluateJavascript("javascript:showToast('Hata: " + e.getMessage() + "')", null);
        }
    }

    private File compressImage(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            if (originalBitmap == null) {
                return null;
            }

            int width = originalBitmap.getWidth();
            int height = originalBitmap.getHeight();

            if (width > MAX_IMAGE_SIZE || height > MAX_IMAGE_SIZE) {
                float scale = Math.min((float) MAX_IMAGE_SIZE / width, (float) MAX_IMAGE_SIZE / height);
                width = (int) (width * scale);
                height = (int) (height * scale);
            }

            Bitmap compressedBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, true);
            originalBitmap.recycle();

            File cacheDir = getCacheDir();
            File outputFile = new File(cacheDir, "upload_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(outputFile);
            compressedBitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESSION_QUALITY, outputStream);
            outputStream.close();
            compressedBitmap.recycle();

            return outputFile;
        } catch (Exception e) {
            Log.e(TAG, "Error compressing image", e);
            return null;
        }
    }

    private void uploadPhoto(File photoFile) {
        String token = storageManager.getToken();
        String groupId = storageManager.getGroupId();

        networkClient.uploadPhoto("/photo/upload.php", token, groupId, photoFile, new NetworkClient.NetworkCallback() {
            @Override
            public void onSuccess(APIResponse response) {
                runOnUiThread(() -> {
                    if (response.isSuccess()) {
                        webView.evaluateJavascript("javascript:showToast('Fotoğraf yüklendi')", null);
                        refreshGallery();
                    } else {
                        webView.evaluateJavascript("javascript:showToast('" + response.getMessage() + "')", null);
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    webView.evaluateJavascript("javascript:showToast('Yükleme hatası: " + error + "')", null);
                });
            }
        });
    }

    private void refreshGallery() {
        webView.evaluateJavascript("javascript:refreshGallery()", null);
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
        if (networkClient != null) {
            networkClient.shutdown();
        }
    }
}