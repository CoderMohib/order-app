package com.example.order_app.data;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.order_app.models.Order;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository class for managing Order CRUD operations with Firebase Firestore.
 */
public class FirebaseOrderRepository {
    private static final String TAG = "FirebaseOrderRepo";
    private static final String ORDERS_COLLECTION = "orders";
    private CollectionReference ordersCollection;
    private MutableLiveData<List<Order>> ordersLiveData;
    private ListenerRegistration listenerRegistration;

    public FirebaseOrderRepository() {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            ordersCollection = db.collection(ORDERS_COLLECTION);
            ordersLiveData = new MutableLiveData<>();
            ordersLiveData.setValue(new ArrayList<>());
            
            setupOrdersListener();
            updateOrdersList();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firestore: " + e.getMessage());
            ordersLiveData = new MutableLiveData<>();
            ordersLiveData.setValue(new ArrayList<>());
        }
    }

    private void setupOrdersListener() {
        if (ordersCollection == null) return;
        
        listenerRegistration = ordersCollection.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot snapshots, FirebaseFirestoreException e) {
                if (e != null) {
                    Log.e(TAG, "Listen failed: " + e.getMessage());
                    ordersLiveData.postValue(new ArrayList<>());
                    return;
                }

                List<Order> orders = new ArrayList<>();
                if (snapshots != null && !snapshots.isEmpty()) {
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Order order = doc.toObject(Order.class);
                        if (order != null) {
                            order.setId(doc.getId());
                            orders.add(order);
                        }
                    }
                }
                ordersLiveData.postValue(orders);
            }
        });
    }

    private void updateOrdersList() {
        if (ordersCollection == null) return;
        
        ordersCollection.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    QuerySnapshot snapshot = task.getResult();
                    List<Order> orders = new ArrayList<>();
                    if (snapshot != null && !snapshot.isEmpty()) {
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            Order order = doc.toObject(Order.class);
                            if (order != null) {
                                order.setId(doc.getId());
                                orders.add(order);
                            }
                        }
                    }
                    ordersLiveData.postValue(orders);
                } else {
                    Log.e(TAG, "Error fetching orders: " + task.getException().getMessage());
                    ordersLiveData.postValue(new ArrayList<>());
                }
            }
        });
    }

    public LiveData<List<Order>> getOrdersLiveData() {
        return ordersLiveData;
    }

    public void addOrder(Order order, DatabaseCallback callback) {
        if (ordersCollection == null) {
            if (callback != null) callback.onError("Database not initialized");
            return;
        }
        
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            if (callback != null) callback.onError("User not authenticated");
            return;
        }
        
        Map<String, Object> orderMap = new HashMap<>();
        orderMap.put("name", order.getName());
        orderMap.put("price", order.getPrice());
        orderMap.put("imageUrl", order.getImageUrl());
        
        ordersCollection.add(orderMap)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        updateOrdersList();
                        if (callback != null) callback.onSuccess();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(Exception e) {
                        Log.e(TAG, "Error adding order: " + e.getMessage());
                        if (callback != null) callback.onError(e.getMessage());
                    }
                });
    }

    public void updateOrder(Order order, DatabaseCallback callback) {
        if (ordersCollection == null) {
            if (callback != null) callback.onError("Database not initialized");
            return;
        }
        
        if (order.getId() == null || order.getId().isEmpty()) {
            if (callback != null) callback.onError("Order ID is required");
            return;
        }
        
        Map<String, Object> orderMap = new HashMap<>();
        orderMap.put("name", order.getName());
        orderMap.put("price", order.getPrice());
        orderMap.put("imageUrl", order.getImageUrl());
        
        ordersCollection.document(order.getId()).set(orderMap)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        updateOrdersList();
                        if (callback != null) callback.onSuccess();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(Exception e) {
                        Log.e(TAG, "Error updating order: " + e.getMessage());
                        if (callback != null) callback.onError(e.getMessage());
                    }
                });
    }

    public void deleteOrder(String orderId, DatabaseCallback callback) {
        if (ordersCollection == null) {
            if (callback != null) callback.onError("Database not initialized");
            return;
        }
        
        if (orderId == null || orderId.isEmpty()) {
            if (callback != null) callback.onError("Order ID is required");
            return;
        }
        
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            if (callback != null) callback.onError("User not authenticated");
            return;
        }
        
        ordersCollection.document(orderId).delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        updateOrdersList();
                        if (callback != null) callback.onSuccess();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(Exception e) {
                        Log.e(TAG, "Error deleting order: " + e.getMessage());
                        if (callback != null) callback.onError(e.getMessage());
                    }
                });
    }

    public void cleanup() {
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
    }

    public interface DatabaseCallback {
        void onSuccess();
        void onError(String errorMessage);
    }
}
