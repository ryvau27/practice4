package com.example.practice4;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Account creation screen. Creates the Firebase Auth user
 * then writes a matching users/{uid} document to Firestore
 * before continuing to MainActivity.
 */
public class SignUpActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private TextInputEditText nameEditText;
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private TextInputEditText confirmPasswordEditText;
    private Button signUpButton;
    private TextView goToLoginText;
    private ProgressBar progressBar;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        signUpButton = findViewById(R.id.signUpButton);
        goToLoginText = findViewById(R.id.goToLoginText);
        progressBar = findViewById(R.id.signUpProgressBar);

        signUpButton.setOnClickListener(v -> attemptRegistration());
        goToLoginText.setOnClickListener(v -> finish());
    }

    private void attemptRegistration() {
        String name = nameEditText.getText() == null ? "" : nameEditText.getText().toString().trim();
        String email = emailEditText.getText() == null ? "" : emailEditText.getText().toString().trim();
        String password = passwordEditText.getText() == null ? "" : passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText() == null ? "" : confirmPasswordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            Toast.makeText(this, R.string.error_password_too_short, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, R.string.error_passwords_dont_match, Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, createTask -> {
                    if (!createTask.isSuccessful()) {
                        setLoading(false);
                        String message = (createTask.getException() != null)
                                ? createTask.getException().getMessage()
                                : "Unknown error";
                        Toast.makeText(SignUpActivity.this,
                                getString(R.string.error_registration_failed, message),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser newUser = firebaseAuth.getCurrentUser();
                    if (newUser == null) {
                        setLoading(false);
                        Toast.makeText(SignUpActivity.this,
                                getString(R.string.error_registration_failed, "Unknown error"),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();

                    // Set the Auth display name first so it's available app-wide (nav
                    // drawer header, profile) before the Firestore user doc is written.
                    newUser.updateProfile(profileUpdate).addOnCompleteListener(profileTask -> saveUserDocument(newUser, name, email));
                });
    }

    private void saveUserDocument(FirebaseUser user, String name, String email) {
        Map<String, Object> userDoc = new HashMap<>();
        userDoc.put("uid", user.getUid());
        userDoc.put("name", name);
        userDoc.put("email", email);
        userDoc.put("createdAt", Timestamp.now());

        firestore.collection("users").document(user.getUid())
                .set(userDoc)
                .addOnSuccessListener(unused -> {
                    setLoading(false);
                    goToMainActivity(name, email);
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(SignUpActivity.this,
                            getString(R.string.error_registration_failed, e.getMessage()),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        signUpButton.setEnabled(!isLoading);
        goToLoginText.setEnabled(!isLoading);
    }

    private void goToMainActivity(String name, String email) {
        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
        intent.putExtra(MainActivity.EXTRA_USER_NAME, name);
        intent.putExtra(MainActivity.EXTRA_USER_EMAIL, email);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
