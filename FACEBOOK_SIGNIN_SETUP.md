# Facebook Sign-In Setup Guide

## Prerequisites

1. **Create a Facebook App**

   - Go to [Facebook Developers](https://developers.facebook.com/)
   - Create a new app or use an existing one
   - Note your **App ID** and **App Secret**

2. **Configure Facebook Login**

   - In Facebook App Dashboard, go to **Settings > Basic**
   - Add your app's package name and class name
   - Go to **Facebook Login > Settings**
   - Add valid OAuth redirect URIs if needed

3. **Generate Key Hash**
   - Facebook requires your app's key hash for authentication
   - Generate the key hash using one of the methods below

## Generate Key Hash

Facebook requires your app's key hash to authenticate your app. Generate it using one of these methods:

### For macOS/Linux:

```bash
keytool -exportcert -alias androiddebugkey \
  -keystore ~/.android/debug.keystore \
  -storepass android \
  | openssl sha1 -binary | openssl base64
----------------------------
  work for react native
  keytool -exportcert -alias androiddebugkey -keystore android/app/debug.keystore -storepass android -keypass android | openssl sha1 -binary | openssl base64
```

### For Windows:

```bash
keytool -exportcert -alias androiddebugkey \
  -keystore %HOMEPATH%\.android\debug.keystore \
  -storepass android \
  | openssl sha1 -binary | openssl base64

```

### Alternative Method (if openssl is not available):

```bash
keytool -exportcert -alias androiddebugkey \
  -keystore ~/.android/debug.keystore \
  -storepass android | openssl sha1 | openssl base64
```

**Note:** For release builds, use your release keystore instead:

```bash
keytool -exportcert -alias YOUR_KEY_ALIAS \
  -keystore /path/to/your/release.keystore \
  | openssl sha1 -binary | openssl base64
```

### Add Key Hash to Facebook App

1. Copy the generated key hash
2. Go to your Facebook App Dashboard
3. Navigate to **Settings > Basic**
4. Scroll down to **Android** section
5. Click **Add Platform** if Android is not added
6. Paste the key hash in the **Key Hashes** field
7. Save changes

## Setup Steps

### 1. Add Facebook App ID to AndroidManifest.xml

Add the following to your `AndroidManifest.xml` inside the `<application>` tag:

```xml
<meta-data
    android:name="com.facebook.sdk.ApplicationId"
    android:value="@string/facebook_app_id"/>

<meta-data
    android:name="com.facebook.sdk.ClientToken"
    android:value="@string/facebook_client_token"/>
```

### 2. Add Key Hash to Facebook App Settings

After generating the key hash (see above), add it to your Facebook App settings:

- Go to Facebook App Dashboard > Settings > Basic
- Find the Android section
- Add your key hash in the "Key Hashes" field

### 3. Add Facebook App ID to strings.xml

Add to `res/values/strings.xml`:

```xml
<string name="facebook_app_id">YOUR_FACEBOOK_APP_ID</string>
<string name="facebook_client_token">YOUR_FACEBOOK_CLIENT_TOKEN</string>
```

### 4. Add Facebook Activity to AndroidManifest.xml

Add inside the `<application>` tag:

```xml
<activity
    android:name="com.facebook.FacebookActivity"
    android:configChanges="keyboard|keyboardHidden|screenLayout|screenSize|orientation"
    android:label="@string/app_name" />

<activity
    android:name="com.facebook.CustomTabActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.VIEW" />
        <category android:name="android.intent.category.DEFAULT" />
        <category android:name="android.intent.category.BROWSABLE" />
        <data android:scheme="@string/fb_login_protocol_scheme" />
    </intent-filter>
</activity>
```

And add to `strings.xml`:

```xml
<string name="fb_login_protocol_scheme">fbYOUR_FACEBOOK_APP_ID</string>
```

### 5. Usage in Your App

```kotlin
import com.signingauth.facebook.FacebookSignInSDK
import com.signingauth.facebook.FacebookSignInCallback
import com.signingauth.facebook.model.FacebookUser

// Initialize the SDK
val facebookSDK = FacebookSignInSDK.initialize(
    context = this,
    appId = "YOUR_FACEBOOK_APP_ID"
)

// Sign in with Facebook
facebookSDK.signIn(
    activity = this,
    permissions = listOf("email", "public_profile"),
    callback = object : FacebookSignInCallback {
        override fun onSuccess(user: FacebookUser) {
            // Handle successful sign-in
            Log.d("Facebook", "User: ${user.name}, Email: ${user.email}")
        }

        override fun onError(error: Throwable) {
            // Handle error
            Log.e("Facebook", "Error: ${error.message}")
        }

        override fun onCancelled() {
            // Handle cancellation
            Log.d("Facebook", "Sign-in cancelled")
        }
    }
)

// Handle activity result
override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    super.onActivityResult(requestCode, resultCode, data)
    facebookSDK.handleActivityResult(requestCode, resultCode, data)
}
```

## Common Issues

- **App ID not found**: Make sure you've added the Facebook App ID to `strings.xml` and `AndroidManifest.xml`
- **Login failed**: Check that your app's package name matches what's configured in Facebook Developer Console
- **Key Hash mismatch**: Make sure you've added the correct key hash to Facebook App settings. Use the debug keystore hash for development and release keystore hash for production
- **Permissions denied**: Ensure you've requested the necessary permissions in your Facebook app settings
- **Invalid key hash error**: Regenerate the key hash and ensure it's correctly added to Facebook App settings

## Testing

1. Make sure your Facebook app is in development mode (or add test users)
2. Clean and rebuild the project
3. Run the app and test Facebook login
