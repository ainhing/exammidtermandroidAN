package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * AdminActivity — Admin screen (Q8–Q10)
 * Navigation: Admin Report (Q8-Q10) | Sync Tiki (Q2-Q3)
 */
public class AdminActivity extends AppCompatActivity {

    private TextView tvHeaderTitle, tvHeaderUser;
    private BottomNavigationView bottomNavigation;
    private ImageButton btnLogout, btnExportDb;
    private DatabaseHelper dbHelper;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        currentUserId = getIntent().getIntExtra("userId", 99);

        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvHeaderUser  = findViewById(R.id.tvHeaderUser);
        btnLogout     = findViewById(R.id.btnLogout);
        btnExportDb   = findViewById(R.id.btnExportDb);
        bottomNavigation = findViewById(R.id.bottom_navigation);

        updateHeaderUserInfo();

        // Logout button
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Export DB button — copy working DB to Downloads for inspection
        btnExportDb.setOnClickListener(v -> exportDatabase());

        // Admin navigation: Report + Sync
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment selectedFragment = null;
            String title = "Admin Panel";

            if (itemId == R.id.navigation_admin_report) {
                selectedFragment = new AdminFragment();
                title = "📊 Báo cáo & Đơn hàng";
            } else if (itemId == R.id.navigation_admin_sync) {
                selectedFragment = new SyncFragment();
                title = "🔄 Đồng bộ Tiki";
            }

            if (selectedFragment != null) {
                tvHeaderTitle.setText(title);
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });

        // Default fragment
        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.navigation_admin_report);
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
                tvHeaderUser.setText("Admin: " + (fullName != null ? fullName : "Admin"));
            }
            cursor.close();
        }
    }

    private void exportDatabase() {
        Toast.makeText(this, "⏳ Đang xuất database...", Toast.LENGTH_SHORT).show();
        // Run on background thread to avoid blocking UI
        new Thread(() -> {
            String exportPath = dbHelper.exportDatabase();
            runOnUiThread(() -> {
                if (exportPath != null) {
                    Toast.makeText(this,
                            "✅ Đã xuất DB!\nFile: " + exportPath +
                            "\n\nMở bằng: DB Browser for SQLite",
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this,
                            "❌ Xuất DB thất bại. Kiểm tra quyền storage.",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        transaction.replace(R.id.nav_host_fragment, fragment);
        transaction.commit();
    }
}
