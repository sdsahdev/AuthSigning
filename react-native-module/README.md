# React Native Google + Facebook Sign-In SDK (Android)

React Native module for integrating **Google Sign-In** and **Facebook Sign-In** SDKs (Android).

## Installation

### Step 1: Copy Files

1. Copy the entire `react-native-google-signin-sdk` folder to your React Native project root
2. Copy `googlesignin-sdk-release.aar` to `react-native-google-signin-sdk/android/libs/`
3. Copy `facebook-sdk-release.aar` to `react-native-google-signin-sdk/android/libs/`

#### Build the Facebook AAR (from this repo)

From the root of this repo:

```bash
./gradlew :facebook-sdk:assembleRelease
```

Then copy:

```bash
cp facebook-sdk/build/outputs/aar/facebook-sdk-release.aar react-native-google-signin-sdk/android/libs/
```

### Step 2: Install Dependencies

```bash
npm install ./react-native-google-signin-sdk
# or
yarn add ./react-native-google-signin-sdk
```

### Step 3: Link Native Module

#### For React Native 0.60+

Auto-linking should work automatically. If not, add to `android/settings.gradle`:

```gradle
include ':react-native-google-signin-sdk'
project(':react-native-google-signin-sdk').projectDir = new File(rootProject.projectDir, '../node_modules/react-native-google-signin-sdk/android')
```

Add to `android/app/build.gradle`:

```gradle
dependencies {
    implementation project(':react-native-google-signin-sdk')
}
```

#### Register Package

In `android/app/src/main/java/.../MainApplication.java` (or `.kt`):

```java
import com.signingauth.reactnative.GoogleSignInPackage;
import com.signingauth.reactnative.FacebookSignInPackage;

// In getPackages() method:
packages.add(new GoogleSignInPackage());
packages.add(new FacebookSignInPackage());
```

### Step 4: Configure Android

Add to `android/app/build.gradle`:

```gradle
android {
    repositories {
        flatDir {
            dirs 'libs', '../node_modules/react-native-google-signin-sdk/android/libs'
        }
    }
}
```

## Usage

```typescript
import GoogleSignIn, { FacebookSignIn } from "react-native-google-signin-sdk";

// Initialize
await GoogleSignIn.initialize("YOUR_WEB_CLIENT_ID");
await FacebookSignIn.initialize("YOUR_FACEBOOK_APP_ID");

// Sign in
try {
  const user = await GoogleSignIn.signIn();
  console.log("Signed in:", user);
} catch (error) {
  if (error.code === "SIGN_IN_CANCELLED") {
    console.log("User cancelled sign-in");
  } else {
    console.error("Sign-in error:", error);
  }
}

// Sign in with Facebook
const fbUser = await FacebookSignIn.signIn(["email", "public_profile"]);
console.log("Facebook user:", fbUser);

// Check if signed in
const isSignedIn = await GoogleSignIn.isSignedIn();

// Get last signed in account
const lastUser = await GoogleSignIn.getLastSignedInAccount();

// Sign out
await GoogleSignIn.signOut();
await FacebookSignIn.signOut();

// Revoke access
await GoogleSignIn.revokeAccess();
```

## API

### `initialize(webClientId: string): Promise<void>`

Initialize the Google Sign-In SDK with your Web Client ID.

### `signIn(): Promise<GoogleUser>`

Sign in with Google. Returns user information on success.

### `signOut(): Promise<void>`

Sign out the current user.

### `revokeAccess(): Promise<void>`

Revoke access and sign out.

### `getLastSignedInAccount(): Promise<GoogleUser | null>`

Get the last signed-in account, or null if not signed in.

### `isSignedIn(): Promise<boolean>`

Check if user is currently signed in.

---

### Facebook

#### `initialize(appId: string): Promise<void>`

Initialize the Facebook Sign-In SDK with your Facebook App ID.

#### `signIn(permissions?: string[]): Promise<FacebookUser>`

Sign in with Facebook. Returns user info on success. If `permissions` is not provided, defaults to `["email","public_profile"]`.

#### `signOut(): Promise<void>`

Sign out the current user.

#### `isSignedIn(): Promise<boolean>`

Check if user is currently signed in.

#### `getCurrentAccessToken(): Promise<string | null>`

Get current access token string (if any).

#### `getCurrentUser(): Promise<FacebookUser | null>`

Get basic user info (token-derived; may not include email/name).

#### `fetchCurrentUserInfo(): Promise<FacebookUser | null>`

Fetch full user info via Graph API (requires valid token).

## Error Handling

The module throws errors with the following codes:

- `NOT_INITIALIZED`: SDK not initialized
- `SIGN_IN_ERROR`: Sign-in failed
- `SIGN_IN_CANCELLED`: User cancelled sign-in
- `NO_ACTIVITY`: No current activity available
- `INIT_ERROR`: Initialization failed
- `IN_PROGRESS`: Sign-in already in progress

## Requirements

- React Native 0.60+
- Android minSdkVersion 24
- Google Sign-In SDK AAR file
- Facebook Sign-In SDK AAR file

## Facebook Android Manifest Setup

Facebook Login requires manifest entries (App ID meta-data + activities + `fb_login_protocol_scheme`).
Use the existing guide in this repo: `FACEBOOK_SIGNIN_SETUP.md`.
