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

public class PotentialProductAdapter extends RecyclerView.Adapter<PotentialProductAdapter.ViewHolder> {

    public static class PotentialItem {
        public String name;
        public double oldPrice;
        public double newPrice;
        public double savedAmount;
        public double rating;

        public PotentialItem(String name, double oldPrice, double newPrice, double savedAmount, double rating) {
            this.name = name;
            this.oldPrice = oldPrice;
            this.newPrice = newPrice;
            this.savedAmount = savedAmount;
            this.rating = rating;
        }
    }

    private final Context context;
    private final List<PotentialItem> items = new ArrayList<>();
    private final DecimalFormat format = new DecimalFormat("#,###đ");

    public PotentialProductAdapter(Context context) {
        this.context = context;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<PotentialItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_potential_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PotentialItem item = items.get(position);
        holder.tvPotentialName.setText(item.name);
        holder.tvPotentialRating.setText(String.valueOf(item.rating));
        holder.tvPotentialOldPrice.setText("Cũ: " + format.format(item.oldPrice));
        holder.tvPotentialOldPrice.setPaintFlags(holder.tvPotentialOldPrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        holder.tvPotentialNewPrice.setText("Mới: " + format.format(item.newPrice));
        holder.tvPotentialSaved.setText("Tiết kiệm: " + format.format(item.savedAmount));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPotentialName;
        TextView tvPotentialRating;
        TextView tvPotentialOldPrice;
        TextView tvPotentialNewPrice;
        TextView tvPotentialSaved;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPotentialName = itemView.findViewById(R.id.tvPotentialName);
            tvPotentialRating = itemView.findViewById(R.id.tvPotentialRating);
            tvPotentialOldPrice = itemView.findViewById(R.id.tvPotentialOldPrice);
            tvPotentialNewPrice = itemView.findViewById(R.id.tvPotentialNewPrice);
            tvPotentialSaved = itemView.findViewById(R.id.tvPotentialSaved);
        }
    }
}
