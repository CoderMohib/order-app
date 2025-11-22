# Firebase Setup Instructions

## Steps to Configure Firebase:

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or select an existing one
3. Add an Android app with package name: `com.example.order_app`
4. Download `google-services.json` and place it in `app/` directory
5. Enable Authentication:
   - Go to Authentication > Sign-in method
   - Enable "Email/Password" provider
6. Enable Realtime Database:
   - Go to Realtime Database
   - Create database in test mode (or use the rules provided in `database.rules.json`)
   - Copy the database URL

## Database Rules

Use the rules from `database.rules.json` file. These allow authenticated users to read/write orders.

