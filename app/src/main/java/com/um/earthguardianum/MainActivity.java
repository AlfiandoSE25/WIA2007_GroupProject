package com.um.earthguardianum;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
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

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNav;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser currentUser = FirebaseService.getInstance().getAuth().getCurrentUser();
        if (currentUser == null || !currentUser.isEmailVerified()) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        bottomNav = findViewById(R.id.bottom_navigation);
        toolbar = findViewById(R.id.top_app_bar);

        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                android.R.string.ok,
                android.R.string.cancel
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        toggle.getDrawerArrowDrawable().setColor(Color.WHITE);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                selectedFragment = new HomeDashboardFragment();
                navigationView.setCheckedItem(R.id.drawer_home);
                setDrawerEnabled(true);
                toolbar.setVisibility(View.VISIBLE);
                if (getSupportActionBar() != null) getSupportActionBar().setTitle("EarthGuardian UM");
            } else if (id == R.id.nav_rank) {
                selectedFragment = new LeaderboardFragment();
                navigationView.setCheckedItem(R.id.drawer_rank);
                setDrawerEnabled(false);
                toolbar.setVisibility(View.GONE);
            } else if (id == R.id.nav_quiz) {
                selectedFragment = new QuizEducationFragment();
                navigationView.setCheckedItem(R.id.drawer_quiz);
                setDrawerEnabled(false);
                toolbar.setVisibility(View.GONE);
            } else if (id == R.id.nav_ai) {
                selectedFragment = new AiCoachFragment();
                navigationView.setCheckedItem(R.id.drawer_ai);
                setDrawerEnabled(false);
                toolbar.setVisibility(View.GONE);
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment, false);
                return true;
            }
            return false;
        });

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
                showLogoutDialog();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        if (savedInstanceState == null) {
            loadFragment(new HomeDashboardFragment(), false);
            navigationView.setCheckedItem(R.id.drawer_home);
            setDrawerEnabled(true);
            toolbar.setVisibility(View.VISIBLE);
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("EarthGuardian UM");
        }
    }

    private void setDrawerEnabled(boolean enabled) {
        int lockMode = enabled ? DrawerLayout.LOCK_MODE_UNLOCKED : DrawerLayout.LOCK_MODE_LOCKED_CLOSED;
        drawerLayout.setDrawerLockMode(lockMode);
    }

    public void loadFragment(Fragment fragment, boolean addToBackStack) {
        var transaction = getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment);
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commitAllowingStateLoss();
    }

    public void openProfileScreen() {
        navigationView.setCheckedItem(R.id.drawer_profile);
        setDrawerEnabled(false);
        toolbar.setVisibility(View.GONE);
        loadFragment(new ProfileFragment(), true);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out of EarthGuardian UM?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    FirebaseService.getInstance().getAuth().signOut();
                    redirectToLogin();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}