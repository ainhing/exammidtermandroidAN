package com.example.myapplication;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AdminFragment extends Fragment {

    private RecyclerView rvPriceAnalysis, rvPotentialProducts, rvOrdersList;
    private Button btnPrevPage, btnNextPage;
    private TextView tvPageIndex;

    private DatabaseHelper dbHelper;
    private PriceAnalysisAdapter priceAnalysisAdapter;
    private PotentialProductAdapter potentialProductAdapter;
    private OrderAdapter orderAdapter;

    private int currentPage = 1;
    private final int limit = 10; // Q10: 10 orders per page with LIMIT OFFSET pagination

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin, container, false);

        dbHelper = new DatabaseHelper(getContext());

        rvPriceAnalysis = view.findViewById(R.id.rvPriceAnalysis);
        rvPotentialProducts = view.findViewById(R.id.rvPotentialProducts);
        rvOrdersList = view.findViewById(R.id.rvOrdersList);
        btnPrevPage = view.findViewById(R.id.btnPrevPage);
        btnNextPage = view.findViewById(R.id.btnNextPage);
        tvPageIndex = view.findViewById(R.id.tvPageIndex);

        setupRecyclerViews();

        btnPrevPage.setOnClickListener(v -> {
            if (currentPage > 1) {
                currentPage--;
                loadOrders();
            }
        });

        btnNextPage.setOnClickListener(v -> {
            currentPage++;
            loadOrders();
        });

        // Load all data
        loadPriceAnalysis();
        loadPotentialProducts();
        loadOrders();

        return view;
    }

    private void setupRecyclerViews() {
        // Price analysis list
        rvPriceAnalysis.setLayoutManager(new LinearLayoutManager(getContext()));
        priceAnalysisAdapter = new PriceAnalysisAdapter(getContext());
        rvPriceAnalysis.setAdapter(priceAnalysisAdapter);

        // Potential products list
        rvPotentialProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        potentialProductAdapter = new PotentialProductAdapter(getContext());
        rvPotentialProducts.setAdapter(potentialProductAdapter);

        // Paginated orders list
        rvOrdersList.setLayoutManager(new LinearLayoutManager(getContext()));
        orderAdapter = new OrderAdapter(getContext());
        rvOrdersList.setAdapter(orderAdapter);
    }

    private void loadPriceAnalysis() {
        Cursor cursor = dbHelper.getPriceAnalysisReport();
        List<PriceAnalysisAdapter.AnalysisItem> list = new ArrayList<>();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String catName = cursor.getString(0);
                double avg = cursor.getDouble(1);
                double min = cursor.getDouble(2);
                double max = cursor.getDouble(3);
                list.add(new PriceAnalysisAdapter.AnalysisItem(catName, avg, min, max));
            }
            cursor.close();
        }
        priceAnalysisAdapter.setItems(list);
    }

    private void loadPotentialProducts() {
        Cursor cursor = dbHelper.getTop10PotentialProducts();
        List<PotentialProductAdapter.PotentialItem> list = new ArrayList<>();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(0);
                double oldPrice = cursor.getDouble(1);
                double newPrice = cursor.getDouble(2);
                double saved = cursor.getDouble(3);
                double rating = cursor.getDouble(4);
                list.add(new PotentialProductAdapter.PotentialItem(name, oldPrice, newPrice, saved, rating));
            }
            cursor.close();
        }
        potentialProductAdapter.setItems(list);
    }

    private void loadOrders() {
        int offset = (currentPage - 1) * limit;
        Cursor cursor = dbHelper.getPaidOrdersPaginated(limit, offset);
        List<OrderAdapter.OrderItem> list = new ArrayList<>();

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String date = cursor.getString(1);
                double total = cursor.getDouble(2);
                String status = cursor.getString(3);
                String username = cursor.getString(4);
                String fullName = cursor.getString(5);
                String phone = cursor.getString(6);
                list.add(new OrderAdapter.OrderItem(id, date, total, status, username, fullName, phone));
            }
            cursor.close();
        }

        orderAdapter.setItems(list);
        tvPageIndex.setText("Trang " + currentPage);

        // Enable/Disable buttons based on pagination states
        btnPrevPage.setEnabled(currentPage > 1);
        
        // If the number of orders returned is less than the limit, we're on the last page.
        btnNextPage.setEnabled(list.size() == limit);
    }
}
