package com.um.earthguardianum;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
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

        bottomNav = findViewById(R.id.bottom_navigation);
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

        if (savedInstanceState == null) {
            loadFragment(new HomeDashboardFragment(), false);
        }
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
        loadFragment(new ProfileFragment(), true);
    }
}