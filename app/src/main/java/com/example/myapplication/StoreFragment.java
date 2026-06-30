package com.example.myapplication;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class StoreFragment extends Fragment {

    private EditText etSearch, etMinPrice, etMaxPrice;
    private Button btnFilter;
    private RecyclerView rvCategories, rvProducts;

    private DatabaseHelper dbHelper;
    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;

    private int currentCategoryId = -1;
    private String currentKeyword = "";
    private double currentMinPrice = -1;
    private double currentMaxPrice = -1;

    private int offset = 0;
    private final int limit = 10;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private int currentUserId = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_store, container, false);

        dbHelper = new DatabaseHelper(getContext());
        if (getActivity() instanceof MainActivity) {
            currentUserId = ((MainActivity) getActivity()).getCurrentUserId();
        }

        // Initialize views
        etSearch = view.findViewById(R.id.etSearch);
        etMinPrice = view.findViewById(R.id.etMinPrice);
        etMaxPrice = view.findViewById(R.id.etMaxPrice);
        btnFilter = view.findViewById(R.id.btnFilter);
        rvCategories = view.findViewById(R.id.rvCategories);
        rvProducts = view.findViewById(R.id.rvProducts);

        setupCategoriesRecyclerView();
        setupProductsRecyclerView();

        // Search text watcher (debounced slightly or on changed)
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentKeyword = s.toString();
                resetAndReloadProducts();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Price Filter button action
        btnFilter.setOnClickListener(v -> {
            String minStr = etMinPrice.getText().toString().trim();
            String maxStr = etMaxPrice.getText().toString().trim();

            currentMinPrice = minStr.isEmpty() ? -1 : Double.parseDouble(minStr);
            currentMaxPrice = maxStr.isEmpty() ? -1 : Double.parseDouble(maxStr);

            resetAndReloadProducts();
        });

        // Initial Load
        loadCategories();
        resetAndReloadProducts();

        return view;
    }

    private void setupCategoriesRecyclerView() {
        rvCategories.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        categoryAdapter = new CategoryAdapter(getContext(), (categoryId, categoryName) -> {
            currentCategoryId = categoryId;
            resetAndReloadProducts();
        });
        rvCategories.setAdapter(categoryAdapter);
    }

    private void setupProductsRecyclerView() {
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getContext(), 2);
        rvProducts.setLayoutManager(gridLayoutManager);
        productAdapter = new ProductAdapter(getContext(), item -> {
            // Q6: addToCart thực hiện INSERT hoặc UPDATE:
            // - Nếu product_id chưa tồn tại trong Cart → INSERT row mới
            // - Nếu đã tồn tại → UPDATE quantity += 1 (không tạo row trùng)
            boolean success = dbHelper.addToCart(currentUserId, item.id, 1);
            if (success) {
                // Lấy số lượng hiện tại trong giỏ để thông báo chính xác
                int cartQty = getCartQuantity(item.id);
                String msg = cartQty > 1
                        ? "🛒 " + item.name + " (x" + cartQty + " trong giỏ)"
                        : "✅ Đã thêm \"" + item.name + "\" vào giỏ hàng!";
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "❌ Không thêm được sản phẩm vào giỏ!", Toast.LENGTH_SHORT).show();
            }
        });

        rvProducts.setAdapter(productAdapter);

        // Infinite Scroll scroll listener (Lazy Loading - Question 4)
        rvProducts.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (dy > 0) { // Scrolling down
                    int visibleItemCount = gridLayoutManager.getChildCount();
                    int totalItemCount = gridLayoutManager.getItemCount();
                    int firstVisibleItemPosition = gridLayoutManager.findFirstVisibleItemPosition();

                    if (!isLoading && !isLastPage) {
                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                                && firstVisibleItemPosition >= 0) {
                            loadMoreProducts();
                        }
                    }
                }
            }
        });
    }

    private void loadCategories() {
        Cursor cursor = dbHelper.getAllCategories();
        List<CategoryAdapter.CategoryItem> categoryList = new ArrayList<>();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                categoryList.add(new CategoryAdapter.CategoryItem(id, name));
            }
            cursor.close();
        }
        categoryAdapter.setItems(categoryList);
    }

    private void resetAndReloadProducts() {
        offset = 0;
        isLastPage = false;
        isLoading = true;

        List<ProductAdapter.ProductItem> firstPageList = fetchProductsFromDb();
        productAdapter.setItems(firstPageList);

        isLoading = false;
        if (firstPageList.size() < limit) {
            isLastPage = true;
        }
    }

    private void loadMoreProducts() {
        isLoading = true;
        offset += limit;

        List<ProductAdapter.ProductItem> nextPageList = fetchProductsFromDb();
        if (nextPageList.isEmpty()) {
            isLastPage = true;
        } else {
            productAdapter.addItems(nextPageList);
            if (nextPageList.size() < limit) {
                isLastPage = true;
            }
        }
        isLoading = false;
    }

    private List<ProductAdapter.ProductItem> fetchProductsFromDb() {
        List<ProductAdapter.ProductItem> list = new ArrayList<>();
        Cursor cursor = dbHelper.getProductsLazy(currentCategoryId, currentKeyword, currentMinPrice, currentMaxPrice, limit, offset);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                double originalPrice = cursor.getDouble(2);
                double promotionalPrice = cursor.getDouble(3);
                String imageUrl = cursor.getString(4);
                double rating = cursor.getDouble(5);
                String desc = cursor.getString(6);
                int catId = cursor.getInt(7);

                list.add(new ProductAdapter.ProductItem(id, name, originalPrice, promotionalPrice, imageUrl, rating, desc, catId));
            }
            cursor.close();
        }
        return list;
    }

    /** Helper: lấy số lượng sản phẩm hiện tại trong Cart của user này */
    private int getCartQuantity(int productId) {
        android.database.Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT quantity FROM Cart WHERE user_id = ? AND product_id = ?",
                new String[]{String.valueOf(currentUserId), String.valueOf(productId)});
        int qty = 0;
        if (c != null) {
            if (c.moveToFirst()) qty = c.getInt(0);
            c.close();
        }
        return qty;
    }
}

