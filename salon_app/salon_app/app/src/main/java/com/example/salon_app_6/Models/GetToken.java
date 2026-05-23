package com.example.salon_app_6.Models;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

public class GetToken {
    public static void retrieveFCMToken(final TokenCallback callback) {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                if (task.isSuccessful() && task.getResult() != null) {
                    String token = task.getResult();
                    Log.i("My Token", token);
                    callback.onTokenReceived(token);
                } else {
                    Log.e("Token Retrieval", "Error getting FCM token");
                }
            }
        });
    }

    public interface TokenCallback {
        void onTokenReceived(String token);
    }
}
