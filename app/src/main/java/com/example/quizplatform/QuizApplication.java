package com.example.quizplatform;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class QuizApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize Firebase
        FirebaseApp.initializeApp(this);
    }
}
