package com.nicemensclub.hypergallery.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.nicemensclub.hypergallery.utils.EncryptionUtil;

public class StorageManager {
    private static final String PREFS_NAME = "HyperGalleryPrefs";
    private static final String KEY_TOKEN = "api_token";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_GROUP_ID = "group_id";
    private static final String KEY_GROUP_NAME = "group_name";

    private SharedPreferences sharedPreferences;
    private Context context;

    public StorageManager(Context context) {
        this.context = context.getApplicationContext();
        this.sharedPreferences = this.context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        EncryptionUtil.init(this.context);
    }

    public void saveToken(String token) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        if (EncryptionUtil.isInitialized()) {
            String encryptedToken = EncryptionUtil.encrypt(token);
            editor.putString(KEY_TOKEN, encryptedToken);
        } else {
            editor.putString(KEY_TOKEN, token);
        }
        editor.apply();
    }

    public String getToken() {
        String token = sharedPreferences.getString(KEY_TOKEN, null);
        if (token == null) {
            return null;
        }
        if (EncryptionUtil.isInitialized()) {
            return EncryptionUtil.decrypt(token);
        }
        return token;
    }

    public void clearToken() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_TOKEN);
        editor.apply();
    }

    public void saveUsername(String username) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USERNAME, username);
        editor.apply();
    }

    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, null);
    }

    public void clearUsername() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_USERNAME);
        editor.apply();
    }

    public void saveGroupId(String groupId) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_GROUP_ID, groupId);
        editor.apply();
    }

    public String getGroupId() {
        return sharedPreferences.getString(KEY_GROUP_ID, null);
    }

    public void clearGroupId() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_GROUP_ID);
        editor.apply();
    }

    public void saveGroupName(String groupName) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_GROUP_NAME, groupName);
        editor.apply();
    }

    public String getGroupName() {
        return sharedPreferences.getString(KEY_GROUP_NAME, null);
    }

    public void clearGroupName() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_GROUP_NAME);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return getToken() != null && getUsername() != null;
    }

    public void clearAll() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
}
