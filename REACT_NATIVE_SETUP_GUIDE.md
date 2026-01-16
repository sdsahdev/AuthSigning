# Complete React Native Integration Guide

This is a step-by-step guide to integrate your **Google Sign-In** and **Facebook Sign-In** SDK AARs into a React Native project.

## Prerequisites

- React Native project (0.60+)
- Android development environment
- AAR file: `googlesignin-sdk-release.aar`
- AAR file: `facebook-sdk-release.aar`

## Step-by-Step Integration

### Step 1: Prepare the React Native Module

1. **Create module directory in your React Native project:**

   ```bash
   cd your-react-native-project
   mkdir -p react-native-google-signin-sdk/android/libs
   mkdir -p react-native-google-signin-sdk/android/src/main/java/com/signingauth/reactnative
   mkdir -p react-native-google-signin-sdk/src
   ```

2. **Copy the AAR file:**

   ```bash
   cp googlesignin-sdk-release.aar react-native-google-signin-sdk/android/libs/
   ```

3. **Copy the Facebook AAR file:**

   ```bash
   cp facebook-sdk-release.aar react-native-google-signin-sdk/android/libs/
   ```

4. **Copy all files from the `react-native-module` folder** created in this project to your React Native project's `react-native-google-signin-sdk` folder.

### Step 2: Update React Native Project's Android Configuration

#### 2.1 Update `android/settings.gradle`

Add at the end:

```gradle
include ':react-native-google-signin-sdk'
project(':react-native-google-signin-sdk').projectDir = new File(rootProject.projectDir, '../react-native-google-signin-sdk/android')
```

#### 2.2 Update `android/app/build.gradle`

Add to `dependencies`:

```gradle
dependencies {
    // ... existing dependencies
    implementation project(':react-native-google-signin-sdk')
}
```

Add to `android` block:

```gradle
android {
    // ... existing config

    repositories {
        flatDir {
            dirs 'libs', '../react-native-google-signin-sdk/android/libs'
        }
    }
}
```

#### 2.3 Update `android/build.gradle`

Ensure you have the Kotlin plugin:

```gradle
buildscript {
    ext {
        kotlinVersion = "2.0.21"
    }
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlinVersion")
    }
}
```

#### 2.4 Register the Package

**If using Java** (`android/app/src/main/java/.../MainApplication.java`):

```java
import com.signingauth.reactnative.GoogleSignInPackage;
import com.signingauth.reactnative.FacebookSignInPackage;

public class MainApplication extends Application implements ReactApplication {
    @Override
    protected List<ReactPackage> getPackages() {
        @SuppressWarnings("UnnecessaryLocalVariable")
        List<ReactPackage> packages = new PackageList(this).getPackages();
        packages.add(new GoogleSignInPackage());
        packages.add(new FacebookSignInPackage());
        return packages;
    }
}
```

**If using Kotlin** (`android/app/src/main/java/.../MainApplication.kt`):

```kotlin
import com.signingauth.reactnative.GoogleSignInPackage
import com.signingauth.reactnative.FacebookSignInPackage

class MainApplication : Application(), ReactApplication {
    override fun getPackages(): List<ReactPackage> {
        return PackageList(this).packages.apply {
            add(GoogleSignInPackage())
            add(FacebookSignInPackage())
        }
    }
}
```

### Step 3: Install JavaScript Package

Add to your React Native project's `package.json`:

```json
{
  "dependencies": {
    "react-native-google-signin-sdk": "file:./react-native-google-signin-sdk"
  }
}
```

Then run:

```bash
npm install
# or
yarn install
```

### Step 4: Use in Your React Native Code

#### 4.1 Create a Hook (Optional but Recommended)

Create `src/hooks/useGoogleSignIn.ts`:

```typescript
import { useState, useEffect } from "react";
import GoogleSignIn from "react-native-google-signin-sdk";

const WEB_CLIENT_ID = "YOUR_WEB_CLIENT_ID_HERE";

export const useGoogleSignIn = () => {
  const [isInitialized, setIsInitialized] = useState(false);
  const [isSignedIn, setIsSignedIn] = useState(false);
  const [user, setUser] = useState<any>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    initialize();
  }, []);

  const initialize = async () => {
    try {
      await GoogleSignIn.initialize(WEB_CLIENT_ID);
      setIsInitialized(true);
      checkSignInStatus();
    } catch (err: any) {
      setError(err.message);
      console.error("Initialization error:", err);
    }
  };

  const checkSignInStatus = async () => {
    try {
      const signedIn = await GoogleSignIn.isSignedIn();
      setIsSignedIn(signedIn);
      if (signedIn) {
        const lastUser = await GoogleSignIn.getLastSignedInAccount();
        setUser(lastUser);
      }
    } catch (err: any) {
      console.error("Check sign-in status error:", err);
    }
  };

  const signIn = async () => {
    setLoading(true);
    setError(null);
    try {
      const userData = await GoogleSignIn.signIn();
      setUser(userData);
      setIsSignedIn(true);
      return userData;
    } catch (err: any) {
      if (err.code === "SIGN_IN_CANCELLED") {
        setError("Sign-in was cancelled");
      } else {
        setError(err.message || "Sign-in failed");
      }
      throw err;
    } finally {
      setLoading(false);
    }
  };

  const signOut = async () => {
    setLoading(true);
    setError(null);
    try {
      await GoogleSignIn.signOut();
      setUser(null);
      setIsSignedIn(false);
    } catch (err: any) {
      setError(err.message || "Sign-out failed");
      throw err;
    } finally {
      setLoading(false);
    }
  };

  return {
    isInitialized,
    isSignedIn,
    user,
    loading,
    error,
    signIn,
    signOut,
    checkSignInStatus,
  };
};
```

#### 4.2 Use in a Component

```typescript
import React from "react";
import { View, Button, Text, ActivityIndicator } from "react-native";
import { useGoogleSignIn } from "./src/hooks/useGoogleSignIn";

const App = () => {
  const { isInitialized, isSignedIn, user, loading, error, signIn, signOut } =
    useGoogleSignIn();

  if (!isInitialized) {
    return (
      <View style={{ flex: 1, justifyContent: "center", alignItems: "center" }}>
        <ActivityIndicator size="large" />
        <Text>Initializing Google Sign-In...</Text>
      </View>
    );
  }

  return (
    <View style={{ flex: 1, justifyContent: "center", padding: 20 }}>
      {error && <Text style={{ color: "red", marginBottom: 10 }}>{error}</Text>}

      {isSignedIn && user ? (
        <View>
          <Text style={{ fontSize: 18, marginBottom: 10 }}>
            Signed in as: {user.displayName || user.email}
          </Text>
          <Text style={{ marginBottom: 10 }}>Email: {user.email}</Text>
          <Button title="Sign Out" onPress={signOut} disabled={loading} />
        </View>
      ) : (
        <Button
          title="Sign In with Google"
          onPress={signIn}
          disabled={loading}
        />
      )}

      {loading && <ActivityIndicator style={{ marginTop: 10 }} />}
    </View>
  );
};

export default App;
```

### Step 5: Configure Google Cloud Console

Make sure you have:

1. Created an Android OAuth client with your package name
2. Added SHA-1 fingerprint
3. Configured OAuth consent screen
4. Enabled Google Sign-In API

See `GOOGLE_SIGNIN_SETUP.md` for details.

---

## Facebook Setup (Android)

Facebook Login requires AndroidManifest + strings + key hashes.

- Use `FACEBOOK_SIGNIN_SETUP.md` in this repo.
- You must set:
  - `com.facebook.sdk.ApplicationId` meta-data
  - `com.facebook.sdk.ClientToken` meta-data
  - `FacebookActivity` + `CustomTabActivity`
  - `fb_login_protocol_scheme`

### Step 6: Build and Test

1. **Clean and rebuild:**

   ```bash
   cd android
   ./gradlew clean
   cd ..
   npx react-native run-android
   ```

2. **Test the integration:**
   - Initialize the SDK
   - Try signing in
   - Verify user data is returned
   - Test sign out

## Troubleshooting

### Module not found

- Ensure the package is properly linked
- Check `android/settings.gradle` and `android/app/build.gradle`
- Rebuild the project

### AAR not found

- Verify AAR file is in `react-native-google-signin-sdk/android/libs/`
- Check `flatDir` configuration in `build.gradle`

### Sign-in not working

- Verify Web Client ID is correct
- Check Google Cloud Console configuration
- Ensure SHA-1 fingerprint is added
- Check package name matches

### Build errors

- Ensure Kotlin is properly configured
- Check all dependencies are included
- Verify React Native version compatibility

## File Structure Summary

```
your-react-native-project/
├── react-native-google-signin-sdk/
│   ├── android/
│   │   ├── build.gradle
│   │   ├── libs/
│   │   │   └── googlesignin-sdk-release.aar
│   │   └── src/main/java/com/signingauth/reactnative/
│   │       ├── GoogleSignInModule.kt
│   │       └── GoogleSignInPackage.kt
│   ├── src/
│   │   └── index.ts
│   └── package.json
├── android/
│   ├── settings.gradle (updated)
│   └── app/
│       └── build.gradle (updated)
└── src/
    └── hooks/
        └── useGoogleSignIn.ts
```

## Next Steps

1. Add TypeScript types for better IDE support
2. Add error handling and retry logic
3. Add loading states and UI feedback
4. Implement token refresh if needed
5. Add iOS support (if required)
