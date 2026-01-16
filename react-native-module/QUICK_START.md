# Quick Start Guide - React Native Integration

## Prerequisites Checklist

- [ ] React Native project (0.60+)
- [ ] AAR file: `googlesignin-sdk-release.aar`
- [ ] AAR file: `facebook-sdk-release.aar`
- [ ] Google Cloud Console Web Client ID
- [ ] Facebook App ID + Client Token
- [ ] Android development environment

## Quick Setup (5 Steps)

### 1. Copy Module Files

Copy the entire `react-native-module` folder to your React Native project root and rename it to `react-native-google-signin-sdk`:

```bash
# In your React Native project root
cp -r /path/to/AuthSigning/react-native-module ./react-native-google-signin-sdk
```

### 2. Copy AAR File

```bash
cp /path/to/googlesignin-sdk-release.aar ./react-native-google-signin-sdk/android/libs/
cp /path/to/facebook-sdk-release.aar ./react-native-google-signin-sdk/android/libs/
```

### 3. Update Android Configuration

**Add to `android/settings.gradle`:**

```gradle
include ':react-native-google-signin-sdk'
project(':react-native-google-signin-sdk').projectDir = new File(rootProject.projectDir, '../react-native-google-signin-sdk/android')
```

**Add to `android/app/build.gradle` dependencies:**

```gradle
dependencies {
    implementation project(':react-native-google-signin-sdk')
}
```

**Add to `android/app/build.gradle` android block:**

```gradle
android {
    repositories {
        flatDir {
            dirs 'libs', '../react-native-google-signin-sdk/android/libs'
        }
    }
}
```

**Register in `MainApplication.java` or `MainApplication.kt`:**

```java
import com.signingauth.reactnative.GoogleSignInPackage;
import com.signingauth.reactnative.FacebookSignInPackage;

// In getPackages():
packages.add(new GoogleSignInPackage());
packages.add(new FacebookSignInPackage());
```

### 4. Install Package

```bash
npm install ./react-native-google-signin-sdk
```

### 5. Use in Code

```typescript
import GoogleSignIn, { FacebookSignIn } from "react-native-google-signin-sdk";

// Initialize once (e.g., in App.tsx)
await GoogleSignIn.initialize("YOUR_WEB_CLIENT_ID");
await FacebookSignIn.initialize("YOUR_FACEBOOK_APP_ID");

// Sign in
const user = await GoogleSignIn.signIn();
console.log("User:", user);

// Sign in with Facebook
const fbUser = await FacebookSignIn.signIn(["email", "public_profile"]);
console.log("Facebook user:", fbUser);

// Sign out
await GoogleSignIn.signOut();
await FacebookSignIn.signOut();
```

## Complete Example

```typescript
import React, { useEffect, useState } from "react";
import { View, Button, Text } from "react-native";
import GoogleSignIn from "react-native-google-signin-sdk";

const WEB_CLIENT_ID = "YOUR_WEB_CLIENT_ID_HERE";

const App = () => {
  const [user, setUser] = useState(null);
  const [initialized, setInitialized] = useState(false);

  useEffect(() => {
    initGoogleSignIn();
  }, []);

  const initGoogleSignIn = async () => {
    try {
      await GoogleSignIn.initialize(WEB_CLIENT_ID);
      setInitialized(true);

      // Check if already signed in
      const isSignedIn = await GoogleSignIn.isSignedIn();
      if (isSignedIn) {
        const lastUser = await GoogleSignIn.getLastSignedInAccount();
        setUser(lastUser);
      }
    } catch (error) {
      console.error("Init error:", error);
    }
  };

  const handleSignIn = async () => {
    try {
      const userData = await GoogleSignIn.signIn();
      setUser(userData);
    } catch (error: any) {
      if (error.code === "SIGN_IN_CANCELLED") {
        console.log("User cancelled");
      } else {
        console.error("Sign-in error:", error);
      }
    }
  };

  const handleSignOut = async () => {
    try {
      await GoogleSignIn.signOut();
      setUser(null);
    } catch (error) {
      console.error("Sign-out error:", error);
    }
  };

  if (!initialized) {
    return (
      <View style={{ flex: 1, justifyContent: "center", alignItems: "center" }}>
        <Text>Initializing...</Text>
      </View>
    );
  }

  return (
    <View style={{ flex: 1, justifyContent: "center", padding: 20 }}>
      {user ? (
        <>
          <Text>Signed in as: {user.displayName || user.email}</Text>
          <Text>Email: {user.email}</Text>
          <Button title="Sign Out" onPress={handleSignOut} />
        </>
      ) : (
        <Button title="Sign In with Google" onPress={handleSignIn} />
      )}
    </View>
  );
};

export default App;
```

## Build and Run

```bash
cd android
./gradlew clean
cd ..
npx react-native run-android
```

## Troubleshooting

**Module not found?**

- Check `android/settings.gradle` and `android/app/build.gradle`
- Rebuild: `cd android && ./gradlew clean && cd .. && npx react-native run-android`

**AAR not found?**

- Verify AAR is in `react-native-google-signin-sdk/android/libs/`
- Check `flatDir` configuration

**Facebook login not working?**

- Ensure `FACEBOOK_SIGNIN_SETUP.md` steps are done (App ID meta-data, activities, `fb_login_protocol_scheme`, key hashes)

**Sign-in not working?**

- Verify Web Client ID
- Check Google Cloud Console setup (SHA-1, package name)
- See `GOOGLE_SIGNIN_SETUP.md`

## Next Steps

- See `REACT_NATIVE_SETUP_GUIDE.md` for detailed instructions
- See `GOOGLE_SIGNIN_SETUP.md` for Google Cloud Console setup
