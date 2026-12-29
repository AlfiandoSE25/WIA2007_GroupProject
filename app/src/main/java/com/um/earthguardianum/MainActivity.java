package com.um.earthguardianum;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseUser;
import com.um.earthguardianum.core.services.FirebaseService;
import com.um.earthguardianum.modules.m1_auth.LoginActivity;
import com.um.earthguardianum.modules.m1_auth.ProfileFragment;
import com.um.earthguardianum.modules.m2_tracker.HomeDashboardFragment;
import com.um.earthguardianum.modules.m3_gamification.LeaderboardFragment;
import com.um.earthguardianum.modules.m4_quiz.QuizEducationFragment;
import com.um.earthguardianum.modules.m5_aicoach.AiCoachFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar toolbar;
    private ActionBarDrawerToggle drawerToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser currentUser = FirebaseService.getInstance().getAuth().getCurrentUser();
        if (currentUser == null || !currentUser.isEmailVerified()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.toolbar);
        bottomNav = findViewById(R.id.bottom_navigation);

        // Sembunyikan BottomNavigationView otomatis saat keyboard benar-benar terbuka
        drawerLayout.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            Rect r = new Rect();
            drawerLayout.getWindowVisibleDisplayFrame(r);
            int screenHeight = drawerLayout.getRootView().getHeight();
            int keypadHeight = screenHeight - r.bottom;

            if (keypadHeight > screenHeight * 0.15) {
                // Keyboard sedang terbuka
                bottomNav.setVisibility(View.GONE);
            } else {
                // Keyboard sudah tertutup
                bottomNav.setVisibility(View.VISIBLE);
            }
        });

        // Keep the toolbar (and its burger icon) below the status bar
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (view, insets) -> {
            int statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            view.setPadding(view.getPaddingLeft(), statusBar, view.getPaddingRight(), view.getPaddingBottom());
            return insets;
        });

        // Setup Toolbar & Burger Icon
        setSupportActionBar(toolbar);
        drawerToggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name
        );
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        // Navigasi BottomNavigationView
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                selectedFragment = new HomeDashboardFragment();
            } else if (id == R.id.nav_rank) {
                selectedFragment = new LeaderboardFragment();
            } else if (id == R.id.nav_quiz) {
                selectedFragment = new QuizEducationFragment();
            } else if (id == R.id.nav_ai) {
                selectedFragment = new AiCoachFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment, false);
                return true;
            }
            return false;
        });

        // Navigasi Drawer (Burger Bar)
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.drawer_home) {
                bottomNav.setSelectedItemId(R.id.nav_home);
            } else if (id == R.id.drawer_rank) {
                bottomNav.setSelectedItemId(R.id.nav_rank);
            } else if (id == R.id.drawer_quiz) {
                bottomNav.setSelectedItemId(R.id.nav_quiz);
            } else if (id == R.id.drawer_ai) {
                bottomNav.setSelectedItemId(R.id.nav_ai);
            } else if (id == R.id.drawer_profile) {
                openProfileScreen();
            } else if (id == R.id.drawer_logout) {
                logout();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        if (savedInstanceState == null) {
            loadFragment(new HomeDashboardFragment(), false);
        }
    }

    public void loadFragment(Fragment fragment, boolean addToBackStack) {
        // Aktifkan drawer & toolbar hanya di halaman Tracker (HomeDashboardFragment)
        boolean isHome = fragment instanceof HomeDashboardFragment;
        setDrawerEnabled(isHome);

        var transaction = getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment);
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commitAllowingStateLoss();
    }

    public void openProfileScreen() {
        loadFragment(new ProfileFragment(), true);
    }

    private void setDrawerEnabled(boolean enabled) {
        if (drawerLayout == null || toolbar == null) return;
        if (enabled) {
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
            toolbar.setVisibility(View.VISIBLE);
        } else {
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            toolbar.setVisibility(View.GONE);
        }
    }

    private void logout() {
        FirebaseService.getInstance().getAuth().signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}