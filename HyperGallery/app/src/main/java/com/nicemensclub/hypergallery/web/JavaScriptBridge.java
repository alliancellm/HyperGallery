package com.nicemensclub.hypergallery.web;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

import com.nicemensclub.hypergallery.MainActivity;
import com.nicemensclub.hypergallery.network.NetworkClient;
import com.nicemensclub.hypergallery.network.model.APIResponse;
import com.nicemensclub.hypergallery.storage.StorageManager;
import com.nicemensclub.hypergallery.ui.auth.LoginActivity;
import com.nicemensclub.hypergallery.ui.auth.RegisterActivity;
import com.nicemensclub.hypergallery.ui.dashboard.DashboardActivity;

import org.json.JSONObject;

public class JavaScriptBridge {
    private Context context;
    private StorageManager storageManager;
    private GalleryCallback callback;
    private NetworkClient networkClient;
    private WebView webView;
    private boolean securityWallBypassed = false;

    public interface GalleryCallback {
        void onUploadRequested();
        void onRefreshRequested();
    }

    public JavaScriptBridge(Context context, GalleryCallback callback) {
        this.context = context;
        this.storageManager = new StorageManager(context);
        this.callback = callback;
        this.networkClient = new NetworkClient(context);
    }

    public void setWebView(WebView webView) {
        this.webView = webView;
    }

    public void setSecurityWallBypassed(boolean bypassed) {
        this.securityWallBypassed = bypassed;
    }

    @JavascriptInterface
    public String getApiToken() {
        String token = storageManager.getToken();
        return token != null ? token : "";
    }

    @JavascriptInterface
    public String getToken() {
        return getApiToken();
    }

    @JavascriptInterface
    public String getGroupId() {
        String groupId = storageManager.getGroupId();
        return groupId != null ? groupId : "";
    }

    @JavascriptInterface
    public String getGroupName() {
        String groupName = storageManager.getGroupName();
        return groupName != null ? groupName : "";
    }

    @JavascriptInterface
    public String getUsername() {
        String username = storageManager.getUsername();
        return username != null ? username : "";
    }

    @JavascriptInterface
    public String getBaseUrl() {
        return "https://hyper.gt.tc/api";
    }

    @JavascriptInterface
    public void saveToken(String token) {
        storageManager.saveToken(token);
    }

    @JavascriptInterface
    public void saveUsername(String username) {
        storageManager.saveUsername(username);
    }

    @JavascriptInterface
    public void saveGroupId(String groupId) {
        storageManager.saveGroupId(groupId);
    }

    @JavascriptInterface
    public void saveGroupName(String groupName) {
        storageManager.saveGroupName(groupName);
    }

    @JavascriptInterface
    public void navigateToDashboard() {
        Intent intent = new Intent(context, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    @JavascriptInterface
    public void navigateToGallery() {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    @JavascriptInterface
    public void navigateToLogin() {
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    @JavascriptInterface
    public void navigateToRegister() {
        Intent intent = new Intent(context, RegisterActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    @JavascriptInterface
    public void uploadPhoto() {
        if (callback != null) {
            callback.onUploadRequested();
        }
    }

    @JavascriptInterface
    public void refreshGallery() {
        if (callback != null) {
            callback.onRefreshRequested();
        }
    }

    @JavascriptInterface
    public void showToast(String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    @JavascriptInterface
    public void logout() {
        storageManager.clearAll();
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    // Native API methods for JavaScript to call
    @JavascriptInterface
    public void login(String email, String password) {
        if (!securityWallBypassed) {
            notifyLoginSuccess(false, "Güvenlik duvarı aşılıyor, lütfen bekleyin...");
            return;
        }

        try {
            JSONObject params = new JSONObject();
            params.put("email", email);
            params.put("password", password);

            networkClient.post("/auth/login.php", params, new NetworkClient.NetworkCallback() {
                @Override
                public void onSuccess(APIResponse response) {
                    if (response.isSuccess()) {
                        try {
                            String token = response.getData().getString("token");
                            String username = response.getData().getString("username");
                            storageManager.saveToken(token);
                            storageManager.saveUsername(username);
                            notifyLoginSuccess(true, "");
                        } catch (Exception e) {
                            notifyLoginSuccess(false, "Parse error");
                        }
                    } else {
                        notifyLoginSuccess(false, response.getMessage());
                    }
                }

                @Override
                public void onError(String error) {
                    notifyLoginSuccess(false, error);
                }
            });
        } catch (Exception e) {
            notifyLoginSuccess(false, "JSON error");
        }
    }

    @JavascriptInterface
    public void register(String username, String email, String password) {
        if (!securityWallBypassed) {
            notifyRegisterSuccess(false, "Güvenlik duvarı aşılıyor, lütfen bekleyin...");
            return;
        }

        try {
            JSONObject params = new JSONObject();
            params.put("username", username);
            params.put("email", email);
            params.put("password", password);

            networkClient.post("/auth/register.php", params, new NetworkClient.NetworkCallback() {
                @Override
                public void onSuccess(APIResponse response) {
                    if (response.isSuccess()) {
                        try {
                            String token = response.getData().getString("token");
                            String username = response.getData().getString("username");
                            storageManager.saveToken(token);
                            storageManager.saveUsername(username);
                            notifyRegisterSuccess(true, "");
                        } catch (Exception e) {
                            notifyRegisterSuccess(false, "Parse error");
                        }
                    } else {
                        notifyRegisterSuccess(false, response.getMessage());
                    }
                }

                @Override
                public void onError(String error) {
                    notifyRegisterSuccess(false, error);
                }
            });
        } catch (Exception e) {
            notifyRegisterSuccess(false, "JSON error");
        }
    }

    @JavascriptInterface
    public void createGroup(String groupName, String token) {
        if (!securityWallBypassed) {
            notifyCreateGroupSuccess(false, "Güvenlik duvarı aşılıyor, lütfen bekleyin...", "", "");
            return;
        }

        try {
            JSONObject params = new JSONObject();
            params.put("group_name", groupName);

            networkClient.postWithToken("/group/create.php", token, params, new NetworkClient.NetworkCallback() {
                @Override
                public void onSuccess(APIResponse response) {
                    if (response.isSuccess()) {
                        try {
                            String groupId = response.getData().getString("group_id");
                            storageManager.saveGroupId(groupId);
                            storageManager.saveGroupName(groupName);
                            notifyCreateGroupSuccess(true, "", groupId, groupName);
                        } catch (Exception e) {
                            notifyCreateGroupSuccess(false, "Parse error", "", "");
                        }
                    } else {
                        notifyCreateGroupSuccess(false, response.getMessage(), "", "");
                    }
                }

                @Override
                public void onError(String error) {
                    notifyCreateGroupSuccess(false, error, "", "");
                }
            });
        } catch (Exception e) {
            notifyCreateGroupSuccess(false, "JSON error", "", "");
        }
    }

    @JavascriptInterface
    public void joinGroup(String inviteCode, String token) {
        if (!securityWallBypassed) {
            notifyJoinGroupSuccess(false, "Güvenlik duvarı aşılıyor, lütfen bekleyin...", "", "");
            return;
        }

        try {
            JSONObject params = new JSONObject();
            params.put("invite_code", inviteCode);

            networkClient.postWithToken("/group/join.php", token, params, new NetworkClient.NetworkCallback() {
                @Override
                public void onSuccess(APIResponse response) {
                    if (response.isSuccess()) {
                        try {
                            String groupId = response.getData().getString("group_id");
                            String groupName = response.getData().optString("group_name", "Grup");
                            storageManager.saveGroupId(groupId);
                            storageManager.saveGroupName(groupName);
                            notifyJoinGroupSuccess(true, "", groupId, groupName);
                        } catch (Exception e) {
                            notifyJoinGroupSuccess(false, "Parse error", "", "");
                        }
                    } else {
                        notifyJoinGroupSuccess(false, response.getMessage(), "", "");
                    }
                }

                @Override
                public void onError(String error) {
                    notifyJoinGroupSuccess(false, error, "", "");
                }
            });
        } catch (Exception e) {
            notifyJoinGroupSuccess(false, "JSON error", "", "");
        }
    }

    @JavascriptInterface
    public void fetchPhotos(String groupId, String token, int lastPhotoId) {
        if (!securityWallBypassed) {
            notifyFetchPhotosSuccess(false, "[]");
            return;
        }

        networkClient.get("/photo/fetch.php?token=" + token + "&group_id=" + groupId + "&last_photo_id=" + lastPhotoId, token, new NetworkClient.NetworkCallback() {
            @Override
            public void onSuccess(APIResponse response) {
                if (response.isSuccess()) {
                    try {
                        String photosJson = response.getData().toString();
                        notifyFetchPhotosSuccess(true, photosJson);
                    } catch (Exception e) {
                        notifyFetchPhotosSuccess(false, "[]");
                    }
                } else {
                    notifyFetchPhotosSuccess(false, "[]");
                }
            }

            @Override
            public void onError(String error) {
                notifyFetchPhotosSuccess(false, "[]");
            }
        });
    }

    private void notifyLoginSuccess(boolean success, String message) {
        if (webView != null) {
            String js = String.format("window.notifyLoginSuccess(%b, '%s')", success, message.replace("'", "\\'"));
            webView.post(() -> webView.evaluateJavascript(js, null));
        }
    }

    private void notifyRegisterSuccess(boolean success, String message) {
        if (webView != null) {
            String js = String.format("window.notifyRegisterSuccess(%b, '%s')", success, message.replace("'", "\\'"));
            webView.post(() -> webView.evaluateJavascript(js, null));
        }
    }

    private void notifyCreateGroupSuccess(boolean success, String message, String groupId, String groupName) {
        if (webView != null) {
            String js = String.format("window.notifyCreateGroupSuccess(%b, '%s', '%s', '%s')", 
                success, message.replace("'", "\\'"), groupId.replace("'", "\\'"), groupName.replace("'", "\\'"));
            webView.post(() -> webView.evaluateJavascript(js, null));
        }
    }

    private void notifyJoinGroupSuccess(boolean success, String message, String groupId, String groupName) {
        if (webView != null) {
            String js = String.format("window.notifyJoinGroupSuccess(%b, '%s', '%s', '%s')", 
                success, message.replace("'", "\\'"), groupId.replace("'", "\\'"), groupName.replace("'", "\\'"));
            webView.post(() -> webView.evaluateJavascript(js, null));
        }
    }

    private void notifyFetchPhotosSuccess(boolean success, String photosJson) {
        if (webView != null) {
            String js = String.format("window.notifyFetchPhotosSuccess(%b, %s)", success, photosJson);
            webView.post(() -> webView.evaluateJavascript(js, null));
        }
    }
}
