package com.example.practice4;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(this::routeBasedOnAuthState, SPLASH_DELAY_MS);
    }

    private void routeBasedOnAuthState() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            goToLogin();
            return;
        }

        // Verify that the locally cached session is still logged in, reload.
        currentUser.reload().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                goToMain(currentUser);
            } else {
                FirebaseAuth.getInstance().signOut();
                goToLogin();
            }
        });
    }

    private void goToMain(FirebaseUser user) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(MainActivity.EXTRA_USER_NAME, user.getDisplayName());
        intent.putExtra(MainActivity.EXTRA_USER_EMAIL, user.getEmail());
        startActivity(intent);
        finish();
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
