package com.example.order_app.orders;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.order_app.R;
import com.example.order_app.models.Order;
import com.example.order_app.viewmodel.OrdersViewModel;

/**
 * AddEditOrderActivity handles adding new orders and editing existing ones.
 */
public class AddEditOrderActivity extends AppCompatActivity {
    private EditText etOrderName, etPrice, etImageUrl;
    private Button btnSave, btnBack;
    private TextView tvError, tvTitle;
    private ProgressBar progressBar;
    private OrdersViewModel ordersViewModel;
    private boolean isEditMode = false;
    private String orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_order);

        initViews();
        setupToolbar();
        setupViewModel();
        loadOrderData();
        setupClickListeners();
    }

    private void initViews() {
        etOrderName = findViewById(R.id.etOrderName);
        etPrice = findViewById(R.id.etPrice);
        etImageUrl = findViewById(R.id.etImageUrl);
        btnSave = findViewById(R.id.btnSave);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);
        tvTitle = findViewById(R.id.tvTitle);
    }

    private void setupToolbar() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupViewModel() {
        ordersViewModel = new ViewModelProvider(this).get(OrdersViewModel.class);

        ordersViewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            btnSave.setEnabled(!isLoading);
        });

        ordersViewModel.getErrorMessage().observe(this, errorMessage -> {
            if (errorMessage != null && !errorMessage.isEmpty()) {
                tvError.setText(errorMessage);
                tvError.setVisibility(View.VISIBLE);
            } else {
                tvError.setVisibility(View.GONE);
            }
        });

        ordersViewModel.getSuccessMessage().observe(this, successMessage -> {
            if (successMessage != null && !successMessage.isEmpty()) {
                Toast.makeText(this, successMessage, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadOrderData() {
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("order_id")) {
            isEditMode = true;
            orderId = extras.getString("order_id");
            etOrderName.setText(extras.getString("order_name", ""));
            etPrice.setText(String.valueOf(extras.getDouble("order_price", 0.0)));
            etImageUrl.setText(extras.getString("order_image_url", ""));
            tvTitle.setText("Edit Order");
        }
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveOrder());
    }

    private void saveOrder() {
        tvError.setVisibility(View.GONE);
        etOrderName.setError(null);
        etPrice.setError(null);
        etImageUrl.setError(null);

        String name = etOrderName.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();

        boolean isValid = true;
        if (TextUtils.isEmpty(name)) {
            etOrderName.setError("Order name is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(priceStr)) {
            etPrice.setError("Price is required");
            isValid = false;
        } else {
            try {
                double price = Double.parseDouble(priceStr);
                if (price < 0) {
                    etPrice.setError("Price must be a positive number");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                etPrice.setError("Invalid price format");
                isValid = false;
            }
        }

        if (TextUtils.isEmpty(imageUrl)) {
            etImageUrl.setError("Image URL is required");
            isValid = false;
        }

        if (isValid) {
            double price = Double.parseDouble(priceStr);
            Order order = new Order(orderId, name, price, imageUrl);

            if (isEditMode) {
                ordersViewModel.updateOrder(order);
            } else {
                ordersViewModel.addOrder(order);
            }
        }
    }
}
