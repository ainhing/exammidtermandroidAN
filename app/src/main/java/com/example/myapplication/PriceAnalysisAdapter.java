package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class PriceAnalysisAdapter extends RecyclerView.Adapter<PriceAnalysisAdapter.ViewHolder> {

    public static class AnalysisItem {
        public String categoryName;
        public double avgPrice;
        public double minPrice;
        public double maxPrice;

        public AnalysisItem(String categoryName, double avgPrice, double minPrice, double maxPrice) {
            this.categoryName = categoryName;
            this.avgPrice = avgPrice;
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
        }
    }

    private final Context context;
    private final List<AnalysisItem> items = new ArrayList<>();
    private final DecimalFormat format = new DecimalFormat("#,###đ");

    public PriceAnalysisAdapter(Context context) {
        this.context = context;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<AnalysisItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_price_analysis, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AnalysisItem item = items.get(position);
        holder.tvCategoryName.setText(item.categoryName);
        holder.tvAvgPrice.setText("Trung bình: " + format.format(item.avgPrice));
        holder.tvMinPrice.setText("Thấp nhất: " + format.format(item.minPrice));
        holder.tvMaxPrice.setText("Cao nhất: " + format.format(item.maxPrice));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        TextView tvAvgPrice;
        TextView tvMinPrice;
        TextView tvMaxPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvAnalysisCategoryName);
            tvAvgPrice = itemView.findViewById(R.id.tvAnalysisAvgPrice);
            tvMinPrice = itemView.findViewById(R.id.tvAnalysisMinPrice);
            tvMaxPrice = itemView.findViewById(R.id.tvAnalysisMaxPrice);
        }
    }
}
