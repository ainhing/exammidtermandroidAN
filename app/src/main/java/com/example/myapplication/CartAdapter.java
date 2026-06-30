package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface OnCartQuantityChangeListener {
        void onQuantityChange(CartItem item, int change);
        void onRemoveItem(CartItem item);
    }

    public static class CartItem {
        public int productId;
        public String name;
        public double price;
        public String imageUrl;
        public int quantity;

        public CartItem(int productId, String name, double price, String imageUrl, int quantity) {
            this.productId = productId;
            this.name = name;
            this.price = price;
            this.imageUrl = imageUrl;
            this.quantity = quantity;
        }
    }

    private final Context context;
    private final List<CartItem> items = new ArrayList<>();
    private final OnCartQuantityChangeListener listener;
    private final DecimalFormat format = new DecimalFormat("#,###đ");

    public CartAdapter(Context context, OnCartQuantityChangeListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<CartItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = items.get(position);
        holder.tvCartItemName.setText(item.name);
        holder.tvCartItemPrice.setText(format.format(item.price));
        holder.tvCartItemQty.setText(String.valueOf(item.quantity));

        Glide.with(context)
                .load(item.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivCartItemImage);

        holder.btnCartMinus.setOnClickListener(v -> {
            if (listener != null) {
                listener.onQuantityChange(item, -1);
            }
        });

        holder.btnCartPlus.setOnClickListener(v -> {
            if (listener != null) {
                listener.onQuantityChange(item, 1);
            }
        });

        holder.btnCartDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRemoveItem(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCartItemImage;
        TextView tvCartItemName;
        TextView tvCartItemPrice;
        TextView tvCartItemQty;
        ImageButton btnCartMinus;
        ImageButton btnCartPlus;
        ImageButton btnCartDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCartItemImage = itemView.findViewById(R.id.ivCartItemImage);
            tvCartItemName = itemView.findViewById(R.id.tvCartItemName);
            tvCartItemPrice = itemView.findViewById(R.id.tvCartItemPrice);
            tvCartItemQty = itemView.findViewById(R.id.tvCartItemQty);
            btnCartMinus = itemView.findViewById(R.id.btnCartMinus);
            btnCartPlus = itemView.findViewById(R.id.btnCartPlus);
            btnCartDelete = itemView.findViewById(R.id.btnCartDelete);
        }
    }
}
