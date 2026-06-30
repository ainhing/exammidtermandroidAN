package com.example.myapplication;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * CartFragment — Q6 (Cart CRUD) + Q7 (Checkout)
 *
 * Q6: INSERT (addToCart từ Store), UPDATE quantity (+/-), DELETE (remove item)
 *     Logic: nếu sản phẩm đã tồn tại trong cart → UPDATE quantity, không tạo row mới
 *
 * Q7: Checkout sequence (atomic SQLite transaction):
 *     1. INSERT vào Orders (user_id, order_date, total_amount, status='Paid')
 *     2. Copy Cart → INSERT vào OrderDetail (order_id, product_id, quantity, price)
 *     3. DELETE tất cả Cart rows của user này
 */
public class CartFragment extends Fragment {

    private RecyclerView rvCartItems;
    private LinearLayout layoutEmptyCart;
    private TextView tvCartTotal;
    private Button btnCheckout;

    private DatabaseHelper dbHelper;
    private CartAdapter cartAdapter;
    private int currentUserId = 1;
    private final DecimalFormat currencyFormat = new DecimalFormat("#,###đ");

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        dbHelper = new DatabaseHelper(getContext());
        if (getActivity() instanceof MainActivity) {
            currentUserId = ((MainActivity) getActivity()).getCurrentUserId();
        }

        rvCartItems     = view.findViewById(R.id.rvCartItems);
        layoutEmptyCart = view.findViewById(R.id.layoutEmptyCart);
        tvCartTotal     = view.findViewById(R.id.tvCartTotal);
        btnCheckout     = view.findViewById(R.id.btnCheckout);

        setupRecyclerView();

        // Q7: Checkout click — atomic transaction
        btnCheckout.setOnClickListener(v -> {
            boolean success = dbHelper.checkoutCart(currentUserId);
            if (success) {
                Toast.makeText(getContext(),
                        "✅ Đặt hàng thành công! Đơn hàng đã được lưu.", Toast.LENGTH_LONG).show();
                loadCartItems(); // Reload — cart should now be empty
            } else {
                Toast.makeText(getContext(),
                        "❌ Giỏ hàng trống hoặc lỗi thanh toán. Thử lại!", Toast.LENGTH_SHORT).show();
            }
        });

        loadCartItems();
        return view;
    }

    /**
     * onResume: reload cart mỗi khi user switch tab về Cart.
     * Đảm bảo số lượng luôn cập nhật sau khi thêm từ StoreFragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        loadCartItems();
    }

    private void setupRecyclerView() {
        rvCartItems.setLayoutManager(new LinearLayoutManager(getContext()));
        cartAdapter = new CartAdapter(getContext(), new CartAdapter.OnCartQuantityChangeListener() {

            /** Q6: UPDATE quantity (+1 hoặc -1). Nếu quantity <= 0 → tự động DELETE */
            @Override
            public void onQuantityChange(CartAdapter.CartItem item, int change) {
                // change = +1 (nút +) hoặc -1 (nút -)
                // DatabaseHelper sẽ UPDATE hoặc DELETE nếu quantity về 0
                dbHelper.updateCartQuantity(currentUserId, item.productId, change);
                loadCartItems(); // Refresh UI + tổng tiền
            }

            /** Q6: DELETE item khỏi Cart */
            @Override
            public void onRemoveItem(CartAdapter.CartItem item) {
                dbHelper.removeFromCart(currentUserId, item.productId);
                Toast.makeText(getContext(), "🗑️ Đã xóa " + item.name, Toast.LENGTH_SHORT).show();
                loadCartItems();
            }
        });
        rvCartItems.setAdapter(cartAdapter);
    }

    /**
     * Đọc toàn bộ Cart của user từ SQLite và cập nhật UI.
     * Query: JOIN Cart + Product để lấy name, price, image
     */
    private void loadCartItems() {
        Cursor cursor = dbHelper.getCartItems(currentUserId);
        List<CartAdapter.CartItem> itemList = new ArrayList<>();
        double total = 0;

        if (cursor != null) {
            // Columns: quantity(0), product_id(1), name(2), promotional_price(3), image_url(4)
            while (cursor.moveToNext()) {
                int quantity   = cursor.getInt(0);
                int productId  = cursor.getInt(1);
                String name    = cursor.getString(2);
                double price   = cursor.getDouble(3);
                String imgUrl  = cursor.getString(4);

                itemList.add(new CartAdapter.CartItem(productId, name, price, imgUrl, quantity));
                total += (price * quantity);
            }
            cursor.close();
        }

        cartAdapter.setItems(itemList);
        tvCartTotal.setText("Tổng: " + currencyFormat.format(total));

        boolean isEmpty = itemList.isEmpty();
        layoutEmptyCart.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvCartItems.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        btnCheckout.setEnabled(!isEmpty);
        btnCheckout.setAlpha(isEmpty ? 0.4f : 1.0f);
    }
}
