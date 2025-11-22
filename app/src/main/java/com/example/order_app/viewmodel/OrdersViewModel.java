package com.example.order_app.viewmodel;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.order_app.data.FirebaseOrderRepository;
import com.example.order_app.models.Order;

import java.util.List;

/**
 * ViewModel for managing orders state and business logic.
 * Exposes LiveData for orders list and operation status to the UI.
 */
public class OrdersViewModel extends ViewModel {
    private FirebaseOrderRepository repository;
    private MutableLiveData<List<Order>> orders;
    private MutableLiveData<Boolean> isLoading;
    private MutableLiveData<String> errorMessage;
    private MutableLiveData<String> successMessage;
    private Handler handler;
    private Runnable loadingTimeoutRunnable;

    public OrdersViewModel() {
        repository = new FirebaseOrderRepository();
        orders = new MutableLiveData<>();
        isLoading = new MutableLiveData<>(false);
        errorMessage = new MutableLiveData<>();
        successMessage = new MutableLiveData<>();
        handler = new Handler(Looper.getMainLooper());
        
        // Observe repository changes
        repository.getOrdersLiveData().observeForever(ordersList -> {
            if (ordersList != null) {
                orders.postValue(ordersList);
            }
        });
    }

    /**
     * Returns LiveData of all orders.
     */
    public LiveData<List<Order>> getOrders() {
        return orders;
    }

    /**
     * Returns LiveData indicating loading state.
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Returns LiveData for error messages.
     */
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Returns LiveData for success messages.
     */
    public LiveData<String> getSuccessMessage() {
        return successMessage;
    }

    /**
     * Adds a new order to the database.
     */
    public void addOrder(Order order) {
        isLoading.setValue(true);
        errorMessage.setValue(null);
        successMessage.setValue(null);
        
        // Set timeout to hide loader after 10 seconds if callback doesn't fire
        cancelLoadingTimeout();
        loadingTimeoutRunnable = () -> {
            isLoading.setValue(false);
            errorMessage.setValue("Operation timed out. Please check your connection.");
        };
        handler.postDelayed(loadingTimeoutRunnable, 10000);
        
        repository.addOrder(order, new FirebaseOrderRepository.DatabaseCallback() {
            @Override
            public void onSuccess() {
                cancelLoadingTimeout();
                isLoading.setValue(false);
                successMessage.setValue("Order added successfully");
            }

            @Override
            public void onError(String errorMessage) {
                cancelLoadingTimeout();
                isLoading.setValue(false);
                OrdersViewModel.this.errorMessage.setValue(errorMessage);
            }
        });
    }
    
    private void cancelLoadingTimeout() {
        if (loadingTimeoutRunnable != null) {
            handler.removeCallbacks(loadingTimeoutRunnable);
            loadingTimeoutRunnable = null;
        }
    }

    /**
     * Updates an existing order in the database.
     */
    public void updateOrder(Order order) {
        isLoading.setValue(true);
        errorMessage.setValue(null);
        successMessage.setValue(null);
        
        cancelLoadingTimeout();
        loadingTimeoutRunnable = () -> {
            isLoading.setValue(false);
            errorMessage.setValue("Operation timed out. Please check your connection.");
        };
        handler.postDelayed(loadingTimeoutRunnable, 10000);
        
        repository.updateOrder(order, new FirebaseOrderRepository.DatabaseCallback() {
            @Override
            public void onSuccess() {
                cancelLoadingTimeout();
                isLoading.setValue(false);
                successMessage.setValue("Order updated successfully");
            }

            @Override
            public void onError(String errorMessage) {
                cancelLoadingTimeout();
                isLoading.setValue(false);
                OrdersViewModel.this.errorMessage.setValue(errorMessage);
            }
        });
    }

    /**
     * Deletes an order from the database.
     */
    public void deleteOrder(String orderId) {
        isLoading.setValue(true);
        errorMessage.setValue(null);
        successMessage.setValue(null);
        
        cancelLoadingTimeout();
        loadingTimeoutRunnable = () -> {
            isLoading.setValue(false);
            errorMessage.setValue("Operation timed out. Please check your connection.");
        };
        handler.postDelayed(loadingTimeoutRunnable, 10000);
        
        repository.deleteOrder(orderId, new FirebaseOrderRepository.DatabaseCallback() {
            @Override
            public void onSuccess() {
                cancelLoadingTimeout();
                isLoading.setValue(false);
                successMessage.setValue("Order deleted successfully");
            }

            @Override
            public void onError(String errorMessage) {
                cancelLoadingTimeout();
                isLoading.setValue(false);
                OrdersViewModel.this.errorMessage.setValue(errorMessage);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        cancelLoadingTimeout();
        repository.cleanup();
    }
}

