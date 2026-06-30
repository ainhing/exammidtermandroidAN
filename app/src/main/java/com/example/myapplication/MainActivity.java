package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * MainActivity — Customer screen (Q1–Q7)
 * Navigation: Store (Q3-Q6) | Cart (Q7)
 */
public class MainActivity extends AppCompatActivity {

    private TextView tvHeaderTitle, tvHeaderUser;
    private BottomNavigationView bottomNavigation;
    private ImageButton btnLogout;
    private DatabaseHelper dbHelper;
    private int currentUserId = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        // Retrieve user ID from login intent
        currentUserId = getIntent().getIntExtra("userId", 1);

        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvHeaderUser = findViewById(R.id.tvHeaderUser);
        btnLogout = findViewById(R.id.btnLogout);
        bottomNavigation = findViewById(R.id.bottom_navigation);

        updateHeaderUserInfo();

        // Logout: go back to LoginActivity
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Setup bottom navigation listener — Customer: Store + Cart only
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment selectedFragment = null;
            String title = "Ái Nhi Shop";

            if (itemId == R.id.navigation_store) {
                selectedFragment = new StoreFragment();
                title = "🛍️ Cửa hàng";
            } else if (itemId == R.id.navigation_cart) {
                selectedFragment = new CartFragment();
                title = "🛒 Giỏ hàng";
            }

            if (selectedFragment != null) {
                tvHeaderTitle.setText(title);
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });

        // Set default fragment to StoreFragment on start
        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.navigation_store);
        }
    }

    public int getCurrentUserId() {
        return currentUserId;
    }

    private void updateHeaderUserInfo() {
        Cursor cursor = dbHelper.getUserDetails(currentUserId);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String fullName = cursor.getString(3);
                tvHeaderUser.setText("Chào, " + (fullName != null ? fullName : "Khách"));
            }
            cursor.close();
        }
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        transaction.replace(R.id.nav_host_fragment, fragment);
        transaction.commit();
    }
}