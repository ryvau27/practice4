package com.example.practice4.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.practice4.R;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Drawer destination showing the signed-in user's name and email, read
 * directly from current user.
 */
public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView avatarInitialText = view.findViewById(R.id.avatarInitialText);
        TextView nameText = view.findViewById(R.id.profileNameText);
        TextView emailText = view.findViewById(R.id.profileEmailText);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String name = (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty())
                ? user.getDisplayName() : "User";
        String email = (user != null && user.getEmail() != null) ? user.getEmail() : "";

        nameText.setText(name);
        emailText.setText(email);
        avatarInitialText.setText(name.substring(0, 1).toUpperCase());
    }
}
