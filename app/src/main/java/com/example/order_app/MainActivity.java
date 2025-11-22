package com.example.order_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.order_app.adapters.OrdersAdapter;
import com.example.order_app.auth.LoginActivity;
import com.example.order_app.models.Order;
import com.example.order_app.orders.AddEditOrderActivity;
import com.example.order_app.viewmodel.AuthViewModel;
import com.example.order_app.viewmodel.OrdersViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

/**
 * MainActivity displays the list of orders in a RecyclerView.
 */
public class MainActivity extends AppCompatActivity {
    private RecyclerView rvOrders;
    private TextView tvEmptyState;
    private ProgressBar progressBar;
    private Button fabAddOrder, btnLogout;
    private OrdersAdapter adapter;
    private OrdersViewModel ordersViewModel;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            navigateToLogin();
            return;
        }

        initViews();
        setupRecyclerView();
        setupViewModels();
        setupClickListeners();
    }

    private void initViews() {
        rvOrders = findViewById(R.id.rvOrders);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        progressBar = findViewById(R.id.progressBar);
        fabAddOrder = findViewById(R.id.fabAddOrder);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupRecyclerView() {
        adapter = new OrdersAdapter(null, new OrdersAdapter.OnOrderClickListener() {
            @Override
            public void onEditClick(Order order) {
                openAddEditActivity(order);
            }

            @Override
            public void onDeleteClick(Order order) {
                showDeleteConfirmation(order);
            }
        });
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
    }

    private void setupViewModels() {
        ordersViewModel = new ViewModelProvider(this).get(OrdersViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        ordersViewModel.getOrders().observe(this, orders -> {
            if (orders != null) {
                adapter.updateOrders(orders);
                updateEmptyState(orders.isEmpty());
            } else {
                adapter.updateOrders(new java.util.ArrayList<>());
                updateEmptyState(true);
            }
        });

        ordersViewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        ordersViewModel.getErrorMessage().observe(this, errorMessage -> {
            if (errorMessage != null && !errorMessage.isEmpty()) {
                Toast.makeText(this, "Error: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });

        ordersViewModel.getSuccessMessage().observe(this, successMessage -> {
            if (successMessage != null && !successMessage.isEmpty()) {
                Toast.makeText(this, successMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupClickListeners() {
        fabAddOrder.setOnClickListener(v -> openAddEditActivity(null));
        btnLogout.setOnClickListener(v -> {
            authViewModel.signOut();
            navigateToLogin();
        });
    }

    private void openAddEditActivity(Order order) {
        Intent intent = new Intent(MainActivity.this, AddEditOrderActivity.class);
        if (order != null) {
            intent.putExtra("order_id", order.getId());
            intent.putExtra("order_name", order.getName());
            intent.putExtra("order_price", order.getPrice());
            intent.putExtra("order_image_url", order.getImageUrl());
        }
        startActivity(intent);
    }

    private void showDeleteConfirmation(Order order) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Order")
                .setMessage("Are you sure you want to delete \"" + order.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    ordersViewModel.deleteOrder(order.getId());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvOrders.setVisibility(View.GONE);
            progressBar.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvOrders.setVisibility(View.VISIBLE);
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

}
