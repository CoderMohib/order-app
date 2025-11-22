package com.example.order_app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * ViewModel for managing authentication state and operations.
 * Exposes LiveData for auth state, loading, and error messages.
 */
public class AuthViewModel extends ViewModel {
    private FirebaseAuth firebaseAuth;
    private MutableLiveData<FirebaseUser> currentUser;
    private MutableLiveData<Boolean> isLoading;
    private MutableLiveData<String> errorMessage;
    private MutableLiveData<String> successMessage;

    public AuthViewModel() {
        firebaseAuth = FirebaseAuth.getInstance();
        currentUser = new MutableLiveData<>();
        isLoading = new MutableLiveData<>(false);
        errorMessage = new MutableLiveData<>();
        successMessage = new MutableLiveData<>();
        
        // Set initial user state
        currentUser.setValue(firebaseAuth.getCurrentUser());
    }

    /**
     * Returns LiveData of the current authenticated user.
     */
    public LiveData<FirebaseUser> getCurrentUser() {
        return currentUser;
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
     * Signs up a new user with email and password.
     */
    public void signUp(String email, String password) {
        if (!validateInput(email, password)) {
            return;
        }
        
        isLoading.setValue(true);
        errorMessage.setValue(null);
        successMessage.setValue(null);
        
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    isLoading.setValue(false);
                    if (task.isSuccessful()) {
                        currentUser.setValue(firebaseAuth.getCurrentUser());
                        successMessage.setValue("Account created successfully");
                    } else {
                        String error = task.getException() != null 
                                ? task.getException().getMessage() 
                                : "Sign up failed";
                        errorMessage.setValue(error);
                    }
                });
    }

    /**
     * Signs in an existing user with email and password.
     */
    public void signIn(String email, String password) {
        if (!validateInput(email, password)) {
            return;
        }
        
        isLoading.setValue(true);
        errorMessage.setValue(null);
        successMessage.setValue(null);
        
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    isLoading.setValue(false);
                    if (task.isSuccessful()) {
                        currentUser.setValue(firebaseAuth.getCurrentUser());
                        successMessage.setValue("Signed in successfully");
                    } else {
                        String error = task.getException() != null 
                                ? task.getException().getMessage() 
                                : "Sign in failed";
                        errorMessage.setValue(error);
                    }
                });
    }

    /**
     * Signs out the current user.
     */
    public void signOut() {
        firebaseAuth.signOut();
        currentUser.setValue(null);
    }

    /**
     * Validates email and password input.
     */
    private boolean validateInput(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            errorMessage.setValue("Email cannot be empty");
            return false;
        }
        if (password == null || password.isEmpty()) {
            errorMessage.setValue("Password cannot be empty");
            return false;
        }
        if (password.length() < 6) {
            errorMessage.setValue("Password must be at least 6 characters");
            return false;
        }
        return true;
    }
}

