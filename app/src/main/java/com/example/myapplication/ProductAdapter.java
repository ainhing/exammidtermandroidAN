package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface OnAddToCartClickListener {
        void onAddToCartClick(ProductItem item);
    }

    public static class ProductItem {
        public int id;
        public String name;
        public double originalPrice;
        public double promotionalPrice;
        public String imageUrl;
        public double rating;
        public String description;
        public int categoryId;

        public ProductItem(int id, String name, double originalPrice, double promotionalPrice, String imageUrl, double rating, String description, int categoryId) {
            this.id = id;
            this.name = name;
            this.originalPrice = originalPrice;
            this.promotionalPrice = promotionalPrice;
            this.imageUrl = imageUrl;
            this.rating = rating;
            this.description = description;
            this.categoryId = categoryId;
        }
    }

    private final Context context;
    private final List<ProductItem> items = new ArrayList<>();
    private final OnAddToCartClickListener listener;
    private final DecimalFormat format = new DecimalFormat("#,###đ");

    public ProductAdapter(Context context, OnAddToCartClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<ProductItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void addItems(List<ProductItem> moreItems) {
        int start = items.size();
        items.addAll(moreItems);
        notifyItemRangeInserted(start, moreItems.size());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductItem item = items.get(position);
        holder.tvProductName.setText(item.name);
        holder.tvProductRating.setText(String.valueOf(item.rating));
        holder.tvProductPromoPrice.setText(format.format(item.promotionalPrice));

        if (item.originalPrice > item.promotionalPrice) {
            holder.tvProductOrigPrice.setVisibility(View.VISIBLE);
            holder.tvProductOrigPrice.setText(format.format(item.originalPrice));
            holder.tvProductOrigPrice.setPaintFlags(holder.tvProductOrigPrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvProductOrigPrice.setVisibility(View.GONE);
        }

        // Load image using Glide
        Glide.with(context)
                .load(item.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_dialog_alert)
                .into(holder.ivProductImage);

        holder.btnAddToCart.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddToCartClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProductImage;
        TextView tvProductName;
        TextView tvProductRating;
        TextView tvProductPromoPrice;
        TextView tvProductOrigPrice;
        Button btnAddToCart;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductRating = itemView.findViewById(R.id.tvProductRating);
            tvProductPromoPrice = itemView.findViewById(R.id.tvProductPromoPrice);
            tvProductOrigPrice = itemView.findViewById(R.id.tvProductOrigPrice);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
