# Troubleshooting: Orders Not Saving

## Quick Checks

### 1. Check Logcat for Errors
Open Android Studio → Logcat and filter by `FirebaseOrderRepo` to see detailed logs.

**Look for:**
- "Repository initialized successfully" - Database is connected
- "Order added successfully" - Order was saved
- Any error messages with "Error adding order"

### 2. Verify Firebase Setup

#### A. Realtime Database Created?
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project: `order-app-7dac3`
3. Click **Realtime Database** in the left menu
4. If you see "Get started" button, click it and create database
5. Choose a location (e.g., `us-central1`)
6. Start in **test mode** for now

#### B. Database Rules Correct?
Go to Realtime Database → Rules tab. Should be:

```json
{
  "rules": {
    "orders": {
      ".read": "auth != null",
      ".write": "auth != null"
    }
  }
}
```

Or temporarily use test mode (for debugging only):
```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```

#### C. User Authenticated?
- Make sure you're logged in (not on login screen)
- Check Logcat for authentication errors

### 3. Check Database URL

Your database URL should be:
```
https://order-app-7dac3-default-rtdb.firebaseio.com/
```

**To find your actual URL:**
1. Firebase Console → Realtime Database
2. Look at the URL in the browser or check the Data tab
3. It should be: `https://YOUR_PROJECT_ID-default-rtdb.REGION.firebaseio.com/`

**If your URL is different**, update `FirebaseOrderRepository.java` line 40:
```java
String databaseUrl = "YOUR_ACTUAL_DATABASE_URL_HERE";
```

### 4. Common Error Messages

#### "Permission denied" or "PERMISSION_DENIED"
- **Cause**: Database rules blocking access
- **Fix**: Check database rules (see step 2B above)
- **Or**: Make sure you're logged in

#### "Network error" or "UNAVAILABLE"
- **Cause**: No internet connection or database not created
- **Fix**: 
  - Check internet connection
  - Verify database is created in Firebase Console
  - Check database URL is correct

#### "Database not initialized"
- **Cause**: Firebase Database not properly set up
- **Fix**: 
  - Make sure `google-services.json` is in `app/` folder
  - Rebuild the project
  - Check Firebase Console setup

#### No error but order doesn't appear
- **Cause**: Database URL mismatch or rules issue
- **Fix**: 
  - Check Logcat for "Order added successfully" message
  - Verify in Firebase Console → Realtime Database → Data tab
  - Check if order appears under `orders` node

### 5. Test Steps

1. **Open Logcat** in Android Studio
2. **Filter by**: `FirebaseOrderRepo`
3. **Try to add an order**
4. **Look for these logs**:
   - ✅ "Repository initialized successfully"
   - ✅ "Adding order: [name]"
   - ✅ "Generated order ID: [id]"
   - ✅ "Order added successfully"
   - ❌ Any error messages

### 6. Verify in Firebase Console

1. Go to Firebase Console → Realtime Database → Data tab
2. You should see an `orders` node
3. Click on it to see your orders
4. If empty, the order didn't save (check Logcat for errors)

### 7. Still Not Working?

**Try this test:**
1. Temporarily change database rules to test mode:
```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```
2. Try adding an order again
3. If it works now, the issue is with authentication or rules
4. If it still doesn't work, the issue is with database URL or setup

## Quick Fix Checklist

- [ ] Realtime Database is created in Firebase Console
- [ ] Database rules allow writes (test mode or auth-based)
- [ ] User is logged in (not on login screen)
- [ ] `google-services.json` is in `app/` folder
- [ ] Database URL in code matches Firebase Console
- [ ] Internet connection is working
- [ ] Checked Logcat for specific error messages
- [ ] Rebuilt the project after changes

## Need More Help?

Check Logcat output and share:
1. Any error messages from `FirebaseOrderRepo`
2. Whether you see "Repository initialized successfully"
3. Whether you see "Order added successfully" or an error

