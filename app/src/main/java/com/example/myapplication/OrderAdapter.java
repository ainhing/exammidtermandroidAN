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

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    public static class OrderItem {
        public int orderId;
        public String date;
        public double totalAmount;
        public String status;
        public String username;
        public String fullName;
        public String phone;

        public OrderItem(int orderId, String date, double totalAmount, String status, String username, String fullName, String phone) {
            this.orderId = orderId;
            this.date = date;
            this.totalAmount = totalAmount;
            this.status = status;
            this.username = username;
            this.fullName = fullName;
            this.phone = phone;
        }
    }

    private final Context context;
    private final List<OrderItem> items = new ArrayList<>();
    private final DecimalFormat format = new DecimalFormat("#,###đ");

    public OrderAdapter(Context context) {
        this.context = context;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<OrderItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderItem item = items.get(position);
        holder.tvOrderId.setText("Đơn hàng: #" + item.orderId);
        holder.tvOrderStatus.setText("ĐÃ THANH TOÁN");
        holder.tvOrderCustomer.setText("KH: " + item.fullName + " | " + item.username + " | SĐT: " + (item.phone != null ? item.phone : "N/A"));
        holder.tvOrderDate.setText("Thời gian: " + item.date);
        holder.tvOrderTotal.setText("Tổng: " + format.format(item.totalAmount));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId;
        TextView tvOrderStatus;
        TextView tvOrderCustomer;
        TextView tvOrderDate;
        TextView tvOrderTotal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderCustomer = itemView.findViewById(R.id.tvOrderCustomer);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
        }
    }
}
