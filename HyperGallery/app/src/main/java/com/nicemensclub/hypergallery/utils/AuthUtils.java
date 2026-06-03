package com.nicemensclub.hypergallery.utils;

import android.content.Context;
import android.content.Intent;

import com.nicemensclub.hypergallery.MainActivity;
import com.nicemensclub.hypergallery.storage.StorageManager;
import com.nicemensclub.hypergallery.ui.auth.LoginActivity;

public class AuthUtils {
    public static boolean isLoggedIn(Context context) {
        StorageManager storageManager = new StorageManager(context);
        return storageManager.isLoggedIn();
    }

    public static void redirectToLogin(Context context) {
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    public static void redirectToDashboard(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
}
