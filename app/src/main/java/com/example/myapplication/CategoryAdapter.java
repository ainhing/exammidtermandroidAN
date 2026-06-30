package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(int categoryId, String categoryName);
    }

    public static class CategoryItem {
        public int id;
        public String name;
        public CategoryItem(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    private final Context context;
    private final List<CategoryItem> items = new ArrayList<>();
    private final OnCategoryClickListener listener;
    private int selectedPosition = 0; // "All" is initially selected

    public CategoryAdapter(Context context, OnCategoryClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<CategoryItem> newItems) {
        items.clear();
        // Add default "All" category at position 0
        items.add(new CategoryItem(-1, "Tất cả"));
        items.addAll(newItems);
        selectedPosition = 0;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryItem item = items.get(position);
        holder.tvCategoryName.setText(item.name);

        boolean isSelected = position == selectedPosition;
        if (isSelected) {
            holder.cardCategory.setCardBackgroundColor(context.getResources().getColor(R.color.colorPrimary));
            holder.tvCategoryName.setTextColor(Color.WHITE);
            holder.cardCategory.setStrokeColor(Color.TRANSPARENT);
        } else {
            holder.cardCategory.setCardBackgroundColor(Color.WHITE);
            holder.tvCategoryName.setTextColor(context.getResources().getColor(R.color.colorPrimary));
            holder.cardCategory.setStrokeColor(context.getResources().getColor(R.color.colorPrimary));
        }

        holder.itemView.setOnClickListener(v -> {
            int oldSelected = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(oldSelected);
            notifyItemChanged(selectedPosition);
            if (listener != null) {
                listener.onCategoryClick(item.id, item.name);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        MaterialCardView cardCategory;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            cardCategory = itemView.findViewById(R.id.cardCategory);
        }
    }
}
