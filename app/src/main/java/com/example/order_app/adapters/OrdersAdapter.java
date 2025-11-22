package com.example.order_app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.order_app.R;
import com.example.order_app.models.Order;

import java.util.List;

/**
 * RecyclerView adapter for displaying orders in a card layout.
 * Handles click events for edit and delete actions.
 */
public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.OrderViewHolder> {
    private List<Order> orders;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onEditClick(Order order);
        void onDeleteClick(Order order);
    }

    public OrdersAdapter(List<Order> orders, OnOrderClickListener listener) {
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }

    public void updateOrders(List<Order> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivOrderImage;
        private TextView tvOrderName;
        private TextView tvOrderPrice;
        private ImageButton btnEdit;
        private ImageButton btnDelete;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            ivOrderImage = itemView.findViewById(R.id.ivOrderImage);
            tvOrderName = itemView.findViewById(R.id.tvOrderName);
            tvOrderPrice = itemView.findViewById(R.id.tvOrderPrice);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(Order order) {
            tvOrderName.setText(order.getName());
            tvOrderPrice.setText(String.format("$%.2f", order.getPrice()));

            // Load image using Glide or show placeholder
            if (order.getImageUrl() != null && !order.getImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(order.getImageUrl())
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_report_image)
                        .into(ivOrderImage);
            } else {
                ivOrderImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(order);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(order);
                }
            });
        }
    }
}

