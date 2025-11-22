# Order Booking Cafe Application

An Android application for managing cafe orders using Firebase Realtime Database and Authentication.

## Features

### Authentication
- User sign up with email and password
- User login with email and password
- Session management (auto-login for authenticated users)
- Logout functionality

### Order Management (CRUD Operations)
- **Create**: Add new orders with name, price, and image URL
- **Read**: Display all orders in a RecyclerView with card layout
- **Update**: Edit existing orders
- **Delete**: Remove orders with confirmation dialog

### Technical Implementation
- Firebase Authentication for user management
- Firebase Realtime Database for data storage
- ViewModel and LiveData for state management
- RecyclerView with CardView for order display
- Proper UI validation and error handling
- Loading indicators and empty states

## Setup Instructions

### 1. Firebase Configuration

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or select an existing one
3. Add an Android app with package name: `com.example.order_app`
4. Download `google-services.json` and place it in the `app/` directory
5. Enable Authentication:
   - Go to Authentication > Sign-in method
   - Enable "Email/Password" provider
6. Enable Realtime Database:
   - Go to Realtime Database
   - Create database in test mode (or use the rules from `database.rules.json`)
   - Copy the database URL

### 2. Database Rules

Apply the rules from `database.rules.json` in Firebase Console:
- Go to Realtime Database > Rules
- Paste the rules and publish

### 3. Build and Run

1. Open the project in Android Studio
2. Sync Gradle files
3. Build and run the application

## Project Structure

```
app/src/main/java/com/example/order_app/
├── adapters/
│   └── OrdersAdapter.java          # RecyclerView adapter for orders
├── auth/
│   ├── LoginActivity.java          # Login screen
│   └── SignupActivity.java         # Sign up screen
├── data/
│   └── FirebaseOrderRepository.java # Repository for database operations
├── models/
│   └── Order.java                  # Order data model
├── orders/
│   └── AddEditOrderActivity.java   # Add/Edit order screen
├── viewmodel/
│   ├── AuthViewModel.java          # ViewModel for authentication
│   └── OrdersViewModel.java        # ViewModel for orders
└── MainActivity.java               # Main screen with orders list
```

## Dependencies

- Firebase Authentication
- Firebase Realtime Database
- AndroidX Lifecycle (ViewModel, LiveData)
- Material Design Components
- RecyclerView and CardView
- Glide (for image loading)

## Usage

1. **Sign Up**: Create a new account with email and password
2. **Login**: Sign in with your credentials
3. **Add Order**: Tap the floating action button to add a new order
4. **Edit Order**: Tap the edit icon on any order card
5. **Delete Order**: Tap the delete icon and confirm deletion
6. **Logout**: Use the menu option to sign out

## Notes

- All orders are stored in Firebase Realtime Database under the `orders` node
- Only authenticated users can access the app
- Image URLs should be valid HTTP/HTTPS URLs for proper image loading
- The app uses ViewModel/LiveData pattern for reactive data updates

