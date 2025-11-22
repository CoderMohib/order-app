# Fixing Timeout Issue

## The Problem
The operation times out because the Firebase callback isn't firing. This usually means:
1. **Database rules are blocking the write**
2. **Database URL is incorrect or not configured**
3. **Network connectivity issues**

## Quick Fixes

### 1. Check Database Rules (MOST COMMON ISSUE)

Go to Firebase Console → Realtime Database → Rules tab

**Temporarily use test mode to verify:**
```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```

**If test mode works, then use authenticated rules:**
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

### 2. Verify Database URL

1. Go to Firebase Console → Realtime Database
2. Check the URL at the top (e.g., `https://order-app-7dac3-default-rtdb.firebaseio.com/`)
3. If your URL is different, update `FirebaseOrderRepository.java` line 45:
   ```java
   String databaseUrl = "YOUR_ACTUAL_DATABASE_URL_HERE";
   ```

### 3. Check Authentication

Make sure you're logged in:
- The app should show the orders list (not login screen)
- Check Logcat for "Current user: [email]" message

### 4. Check Network

- Ensure device/emulator has internet
- Try on different network
- Check Firebase Console to see if orders are actually being saved (even if callback doesn't fire)

## What Changed in Code

I've switched from `CompletionListener` to `Task-based API` which is more reliable:
- Uses `setValue().addOnCompleteListener()` instead of lambda
- Better error handling
- More consistent callback execution

## Testing Steps

1. **Check Logcat** - Filter by `FirebaseOrderRepo`:
   - Look for "Adding order: [name]"
   - Look for "Order added successfully" (success)
   - Look for "Error adding order" (failure)
   - Look for "Current user: [email]" (authentication)

2. **Check Firebase Console**:
   - Go to Realtime Database → Data tab
   - See if orders are being saved (even if callback doesn't fire)
   - If orders appear, the issue is with callbacks, not saving

3. **Try Test Mode Rules**:
   - Temporarily set rules to allow all reads/writes
   - If it works, the issue is with authentication rules
   - If it still times out, the issue is with database URL or network

## Most Likely Solution

**90% of timeout issues are caused by database rules blocking writes.**

Try this:
1. Set rules to test mode (`.read: true, .write: true`)
2. Try saving an order
3. If it works, switch to authenticated rules
4. Make sure you're logged in when using authenticated rules

