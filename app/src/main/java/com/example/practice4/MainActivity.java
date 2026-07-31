package com.example.practice4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.practice4.ui.PlacesListFragment;
import com.example.practice4.ui.ProfileFragment;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Home screen: hosts the Navigation Drawer and swaps between
 * PlacesListFragment and ProfileFragment in the content container.
 */
public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_USER_NAME = "com.example.practice4.extra.USER_NAME";
    public static final String EXTRA_USER_EMAIL = "com.example.practice4.extra.USER_EMAIL";

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View mainContent = findViewById(R.id.main_content);
        ViewCompat.setOnApplyWindowInsetsListener(mainContent, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navView = findViewById(R.id.nav_view);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        populateNavHeader(navView);

        navView.setNavigationItemSelectedListener(this::onNavItemSelected);

        if (savedInstanceState == null) {
            navView.setCheckedItem(R.id.nav_places);
            loadFragment(new PlacesListFragment());
        }

        // Back button closes an open drawer first; otherwise falls through to
        // the default back behavior.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    // Prefer the name/email passed via intent extras (fresh login/signup); fall
    // back to FirebaseAuth's cached user for a restored/persisted session.
    private void populateNavHeader(NavigationView navView) {
        View headerView = navView.getHeaderView(0);
        TextView headerName = headerView.findViewById(R.id.headerUserName);
        TextView headerEmail = headerView.findViewById(R.id.headerUserEmail);

        String name = getIntent().getStringExtra(EXTRA_USER_NAME);
        String email = getIntent().getStringExtra(EXTRA_USER_EMAIL);

        if (name == null || name.isEmpty()) {
            name = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? FirebaseAuth.getInstance().getCurrentUser().getDisplayName()
                    : null;
        }
        if (email == null || email.isEmpty()) {
            email = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? FirebaseAuth.getInstance().getCurrentUser().getEmail()
                    : null;
        }

        headerName.setText(name != null && !name.isEmpty() ? name : getString(R.string.app_name));
        headerEmail.setText(email != null ? email : "");
    }

    private boolean onNavItemSelected(android.view.MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_places) {
            loadFragment(new PlacesListFragment());
        } else if (id == R.id.nav_profile) {
            loadFragment(new ProfileFragment());
        } else if (id == R.id.nav_logout) {
            logout();
            return true;
        }
        item.setChecked(true);
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
