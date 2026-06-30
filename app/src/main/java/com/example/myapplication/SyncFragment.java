package com.example.myapplication;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SyncFragment extends Fragment {

    private TextView tvProfileInitials, tvProfileName, tvProfileEmail;
    private Button btnStartSync;
    private ProgressBar syncProgressBar;
    private TextView tvSyncStatus, tvSyncLogs;

    private DatabaseHelper dbHelper;
    private int currentUserId = 1;
    private final StringBuilder logsBuilder = new StringBuilder();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sync, container, false);

        dbHelper = new DatabaseHelper(getContext());
        // Fix: lấy userId từ cả MainActivity (customer) và AdminActivity (admin)
        if (getActivity() instanceof AdminActivity) {
            currentUserId = ((AdminActivity) getActivity()).getCurrentUserId();
        } else if (getActivity() instanceof MainActivity) {
            currentUserId = ((MainActivity) getActivity()).getCurrentUserId();
        }

        tvProfileInitials = view.findViewById(R.id.tvProfileInitials);
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        btnStartSync = view.findViewById(R.id.btnStartSync);
        syncProgressBar = view.findViewById(R.id.syncProgressBar);
        tvSyncStatus = view.findViewById(R.id.tvSyncStatus);
        tvSyncLogs = view.findViewById(R.id.tvSyncLogs);

        loadUserProfile();

        btnStartSync.setOnClickListener(v -> startTikiSync());

        return view;
    }

    private void loadUserProfile() {
        Cursor cursor = dbHelper.getUserDetails(currentUserId);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String fullName = cursor.getString(3);
                String email = cursor.getString(4);
                
                tvProfileName.setText(fullName);
                tvProfileEmail.setText(email);

                // Create initials
                if (fullName != null && !fullName.isEmpty()) {
                    String[] parts = fullName.split("\\s+");
                    if (parts.length >= 2) {
                        String initial = "" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0);
                        tvProfileInitials.setText(initial.toUpperCase());
                    } else if (parts.length == 1) {
                        tvProfileInitials.setText(("" + parts[0].charAt(0)).toUpperCase());
                    }
                }
            }
            cursor.close();
        }
    }

    private void appendLog(String log) {
        logsBuilder.append("[").append(new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date())).append("] ").append(log).append("\n");
        tvSyncLogs.setText(logsBuilder.toString());
    }

    private void startTikiSync() {
        TikiScraper scraper = new TikiScraper();
        scraper.scrapeTiki(getContext(), dbHelper, new TikiScraper.ScrapeCallback() {
            @Override
            public void onStart() {
                btnStartSync.setEnabled(false);
                syncProgressBar.setVisibility(View.VISIBLE);
                tvSyncStatus.setText("Trạng thái: Bắt đầu đồng bộ...");
                logsBuilder.setLength(0); // Clear old logs
                appendLog("Khởi động trình thu thập Tiki Scraper...");
                appendLog("Tiến hành kết nối tới máy chủ Tiki.vn...");
            }

            @Override
            public void onProgress(String message) {
                tvSyncStatus.setText("Trạng thái: " + message);
                appendLog(message);
            }

            @Override
            public void onSuccess(int categoriesScraped, int productsScraped) {
                btnStartSync.setEnabled(true);
                syncProgressBar.setVisibility(View.GONE);
                String successMsg = "Đồng bộ thành công! Đã lưu " + categoriesScraped + " danh mục và " + productsScraped + " sản phẩm vào SQLite.";
                tvSyncStatus.setText("Trạng thái: " + successMsg);
                appendLog("[THÀNH CÔNG] " + successMsg);
                appendLog("Giao dịch kết thúc an toàn. CSDL đã sẵn sàng.");
            }

            @Override
            public void onError(String error) {
                btnStartSync.setEnabled(true);
                syncProgressBar.setVisibility(View.GONE);
                tvSyncStatus.setText("Trạng thái: Đồng bộ thất bại.");
                appendLog("[LỖI] Thất bại: " + error);
                appendLog("Hủy giao dịch hiện tại.");
            }
        });
    }
}
