package com.example.practice4;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Launcher screen. Shows briefly, then routes to MainActivity if a
 * valid session exists, or LoginActivity otherwise.
 */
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

        // FirebaseAuth caches the session locally, so currentUser != null doesn't
        // guarantee the account still exists server-side.
        // reload() re-checks with the server before trusting the session.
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
