# Firebase Realtime Database Rules Guide

## Rule Structure

All Realtime Database rules follow this JSON structure:

```json
{
  "rules": {
    "path": {
      ".read": "condition",
      ".write": "condition",
      ".validate": "condition",
      "child_path": { ... }
    }
  }
}
```

## Base Rule Types

### 1. Test Mode (Development Only - NOT SECURE)
```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```
- **Use**: Only for initial development/testing
- **Security**: ⚠️ Allows anyone to read/write - expires after 30 days
- **When to use**: When you're just getting started and need quick access

### 2. Deny All (Most Secure Default)
```json
{
  "rules": {
    ".read": false,
    ".write": false
  }
}
```
- **Use**: Default secure state - nothing is accessible
- **Security**: ✅ Maximum security
- **When to use**: As a starting point, then add specific paths

### 3. Authenticated Users Only (Recommended for Your Project)
```json
{
  "rules": {
    ".read": "auth != null",
    ".write": "auth != null"
  }
}
```
- **Use**: Only logged-in users can access
- **Security**: ✅ Good for authenticated apps
- **When to use**: When all data requires authentication

## Your Project's Rules (Current)

The rules in `database.rules.json` are configured for your Order App:

```json
{
  "rules": {
    "orders": {
      ".read": "auth != null",      // Only authenticated users can read
      ".write": "auth != null",      // Only authenticated users can write
      "$orderId": {
        ".validate": "newData.hasChildren(['name', 'price', 'imageUrl']) && 
                      newData.child('name').isString() && 
                      newData.child('price').isNumber() && 
                      newData.child('imageUrl').isString()"
      }
    }
  }
}
```

### What These Rules Do:

1. **`.read: "auth != null"`** - Only users who are logged in can read orders
2. **`.write: "auth != null"`** - Only users who are logged in can create/update/delete orders
3. **`.validate`** - Ensures each order has:
   - `name` (string, required)
   - `price` (number, required)
   - `imageUrl` (string, required)

## Common Rule Patterns

### Pattern 1: User-Specific Data
```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null && $uid === auth.uid",
        ".write": "auth != null && $uid === auth.uid"
      }
    }
  }
}
```
- Users can only access their own data

### Pattern 2: Public Read, Authenticated Write
```json
{
  "rules": {
    "publicData": {
      ".read": true,
      ".write": "auth != null"
    }
  }
}
```
- Anyone can read, but only authenticated users can write

### Pattern 3: Admin Only
```json
{
  "rules": {
    "adminData": {
      ".read": "auth != null && root.child('admins').child(auth.uid).exists()",
      ".write": "auth != null && root.child('admins').child(auth.uid).exists()"
    }
  }
}
```
- Only users listed in `admins` node can access

## How to Apply Rules

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Click **Realtime Database** (not Firestore)
4. Click the **Rules** tab
5. Copy and paste your rules
6. Click **Publish**

## Rule Validation

Firebase validates rules in this order:
1. **`.read`** or **`.write`** - Must be true to proceed
2. **`.validate`** - Data must pass validation
3. If both pass, operation succeeds

## Testing Rules

You can test rules in Firebase Console:
1. Go to Realtime Database > Rules
2. Click **Rules Playground**
3. Test different scenarios

## Security Best Practices

✅ **DO:**
- Always require authentication for sensitive data
- Use `.validate` to ensure data structure
- Test rules before deploying
- Use specific paths instead of wildcards when possible

❌ **DON'T:**
- Use test mode in production
- Allow `.read: true` or `.write: true` for sensitive data
- Skip validation for user input
- Use overly permissive rules

## Your Current Rules Are Secure ✅

Your `database.rules.json` rules are:
- ✅ Requiring authentication
- ✅ Validating data structure
- ✅ Following best practices

You can use them as-is in production!

