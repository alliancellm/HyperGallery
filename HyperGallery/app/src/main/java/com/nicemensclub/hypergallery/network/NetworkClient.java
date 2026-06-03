package com.nicemensclub.hypergallery.network;

import android.content.Context;
import android.util.Log;
import android.webkit.CookieManager;

import com.nicemensclub.hypergallery.network.model.APIResponse;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NetworkClient {
    private static final String TAG = "NetworkClient";
    private static final String BASE_URL = "https://hyper.gt.tc/api";
    private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36";
    private static final int CONNECT_TIMEOUT = 15000;
    private static final int READ_TIMEOUT = 15000;

    private ExecutorService executorService;
    private Context context;

    public NetworkClient(Context context) {
        this.context = context;
        this.executorService = Executors.newFixedThreadPool(4);
    }

    public interface NetworkCallback {
        void onSuccess(APIResponse response);
        void onError(String error);
    }

    private void addCookies(HttpURLConnection connection) {
        try {
            String cookies = CookieManager.getInstance().getCookie(BASE_URL);
            if (cookies != null && !cookies.isEmpty()) {
                connection.setRequestProperty("Cookie", cookies);
                Log.d(TAG, "Added cookies: " + cookies);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error adding cookies", e);
        }
    }

    public void post(String endpoint, JSONObject params, NetworkCallback callback) {
        executorService.execute(() -> {
            postWithRetry(endpoint, params, callback, 0);
        });
    }

    private void postWithRetry(String endpoint, JSONObject params, NetworkCallback callback, int retryCount) {
        try {
            URL url = new URL(BASE_URL + endpoint);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            addCookies(connection);
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setDoOutput(true);

            OutputStream os = connection.getOutputStream();
            os.write(params.toString().getBytes(StandardCharsets.UTF_8));
            os.flush();
            os.close();

            int responseCode = connection.getResponseCode();
            String response = readResponse(connection);

            connection.disconnect();

            APIResponse apiResponse = parseResponse(response, responseCode);
            
            // Eğer güvenlik duvarı hatası varsa ve henüz retry yapmadıysak
            if (!apiResponse.isSuccess() && apiResponse.getMessage().equals("Security wall blocking requests") && retryCount < 3) {
                Log.d(TAG, "Security wall blocking, retrying... (attempt " + (retryCount + 1) + ")");
                Thread.sleep(2000); // 2 saniye bekle
                postWithRetry(endpoint, params, callback, retryCount + 1);
            } else {
                callback.onSuccess(apiResponse);
            }

        } catch (Exception e) {
            Log.e(TAG, "POST request failed", e);
            callback.onError(e.getMessage());
        }
    }

    public void postWithToken(String endpoint, String token, JSONObject params, NetworkCallback callback) {
        executorService.execute(() -> {
            postWithTokenRetry(endpoint, token, params, callback, 0);
        });
    }

    private void postWithTokenRetry(String endpoint, String token, JSONObject params, NetworkCallback callback, int retryCount) {
        try {
            URL url = new URL(BASE_URL + endpoint);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("token", token);
            addCookies(connection);
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setDoOutput(true);

            OutputStream os = connection.getOutputStream();
            os.write(params.toString().getBytes(StandardCharsets.UTF_8));
            os.flush();
            os.close();

            int responseCode = connection.getResponseCode();
            String response = readResponse(connection);

            connection.disconnect();

            APIResponse apiResponse = parseResponse(response, responseCode);
            
            if (!apiResponse.isSuccess() && apiResponse.getMessage().equals("Security wall blocking requests") && retryCount < 3) {
                Log.d(TAG, "Security wall blocking, retrying... (attempt " + (retryCount + 1) + ")");
                Thread.sleep(2000);
                postWithTokenRetry(endpoint, token, params, callback, retryCount + 1);
            } else {
                callback.onSuccess(apiResponse);
            }

        } catch (Exception e) {
            Log.e(TAG, "POST with token request failed", e);
            callback.onError(e.getMessage());
        }
    }

    public void get(String endpoint, String token, NetworkCallback callback) {
        executorService.execute(() -> {
            getWithRetry(endpoint, token, callback, 0);
        });
    }

    private void getWithRetry(String endpoint, String token, NetworkCallback callback, int retryCount) {
        try {
            URL url = new URL(BASE_URL + endpoint);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("token", token);
            addCookies(connection);
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);

            int responseCode = connection.getResponseCode();
            String response = readResponse(connection);

            connection.disconnect();

            APIResponse apiResponse = parseResponse(response, responseCode);
            
            if (!apiResponse.isSuccess() && apiResponse.getMessage().equals("Security wall blocking requests") && retryCount < 3) {
                Log.d(TAG, "Security wall blocking, retrying... (attempt " + (retryCount + 1) + ")");
                Thread.sleep(2000);
                getWithRetry(endpoint, token, callback, retryCount + 1);
            } else {
                callback.onSuccess(apiResponse);
            }

        } catch (Exception e) {
            Log.e(TAG, "GET request failed", e);
            callback.onError(e.getMessage());
        }
    }

    public void uploadPhoto(String endpoint, String token, String groupId, File photoFile, NetworkCallback callback) {
        executorService.execute(() -> {
            uploadPhotoWithRetry(endpoint, token, groupId, photoFile, callback, 0);
        });
    }

    private void uploadPhotoWithRetry(String endpoint, String token, String groupId, File photoFile, NetworkCallback callback, int retryCount) {
        try {
            String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();
            URL url = new URL(BASE_URL + endpoint);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("token", token);
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            addCookies(connection);
            connection.setConnectTimeout(CONNECT_TIMEOUT * 2);
            connection.setReadTimeout(READ_TIMEOUT * 2);
            connection.setDoOutput(true);
            connection.setDoInput(true);

            DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());

            // Add group_id
            outputStream.writeBytes("--" + boundary + "\r\n");
            outputStream.writeBytes("Content-Disposition: form-data; name=\"group_id\"\r\n\r\n");
            outputStream.writeBytes(groupId + "\r\n");

            // Add photo file
            outputStream.writeBytes("--" + boundary + "\r\n");
            outputStream.writeBytes("Content-Disposition: form-data; name=\"photo\"; filename=\"" + photoFile.getName() + "\"\r\n");
            outputStream.writeBytes("Content-Type: image/jpeg\r\n\r\n");

            FileInputStream fileInputStream = new FileInputStream(photoFile);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            fileInputStream.close();

            outputStream.writeBytes("\r\n");
            outputStream.writeBytes("--" + boundary + "--\r\n");
            outputStream.flush();
            outputStream.close();

            int responseCode = connection.getResponseCode();
            String response = readResponse(connection);

            connection.disconnect();

            APIResponse apiResponse = parseResponse(response, responseCode);
            
            if (!apiResponse.isSuccess() && apiResponse.getMessage().equals("Security wall blocking requests") && retryCount < 3) {
                Log.d(TAG, "Security wall blocking, retrying... (attempt " + (retryCount + 1) + ")");
                Thread.sleep(2000);
                uploadPhotoWithRetry(endpoint, token, groupId, photoFile, callback, retryCount + 1);
            } else {
                callback.onSuccess(apiResponse);
            }

        } catch (Exception e) {
            Log.e(TAG, "Photo upload failed", e);
            callback.onError(e.getMessage());
        }
    }

    private String readResponse(HttpURLConnection connection) {
        try {
            InputStream inputStream;
            if (connection.getResponseCode() >= 200 && connection.getResponseCode() < 400) {
                inputStream = connection.getInputStream();
            } else {
                inputStream = connection.getErrorStream();
            }

            if (inputStream == null) {
                return "";
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            return response.toString();

        } catch (Exception e) {
            Log.e(TAG, "Error reading response", e);
            return "";
        }
    }

    private APIResponse parseResponse(String response, int statusCode) {
        try {
            // Eğer HTML yanıtı alıyorsak, güvenlik duvarı sorunu var
            if (response.trim().startsWith("<")) {
                Log.e(TAG, "Received HTML response instead of JSON - security wall blocking");
                return new APIResponse(false, "Security wall blocking requests", null, statusCode);
            }

            JSONObject jsonResponse = new JSONObject(response);
            boolean success = jsonResponse.optBoolean("success", false);
            String message = jsonResponse.optString("message", "");
            JSONObject data = jsonResponse.optJSONObject("data");

            return new APIResponse(success, message, data, statusCode);

        } catch (Exception e) {
            Log.e(TAG, "Error parsing response", e);
            return new APIResponse(false, "Parse error", null, statusCode);
        }
    }

    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}
