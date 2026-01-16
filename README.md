# AuthSigning SDK

A modular authentication SDK for Android that allows you to choose between Google Sign-In and Facebook Login. Add only the authentication provider you need!

## Features

- ✅ **Modular Design**: Choose only the authentication provider you need
- ✅ **Google Sign-In SDK**: Simple and easy-to-use Google authentication
- ✅ **Facebook Login SDK**: Simple and easy-to-use Facebook authentication
- ✅ **Independent Modules**: Use Google, Facebook, or both - your choice!

## Modules

### Google Sign-In SDK (`googlesignin-sdk`)

A standalone SDK for Google Sign-In authentication.

**Setup**: See [GOOGLE_SIGNIN_SETUP.md](./GOOGLE_SIGNIN_SETUP.md)

### Facebook Login SDK (`facebook-sdk`)

A standalone SDK for Facebook Login authentication.

**Setup**: See [FACEBOOK_SIGNIN_SETUP.md](./FACEBOOK_SIGNIN_SETUP.md)

## Installation

### Option 1: Use Google Sign-In Only

Add to your `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":googlesignin-sdk"))
}
```

### Option 2: Use Facebook Login Only

Add to your `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":facebook-sdk"))
}
```

### Option 3: Use Both

Add to your `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":googlesignin-sdk"))
    implementation(project(":facebook-sdk"))
}
```

## Usage Examples

### Google Sign-In

```kotlin
import com.signingauth.googlesignin.GoogleSignInSDK
import com.signingauth.googlesignin.GoogleSignInCallback
import com.signingauth.googlesignin.model.GoogleUser

// Initialize
val googleSDK = GoogleSignInSDK.initialize(
    context = this,
    webClientId = "YOUR_WEB_CLIENT_ID"
)

// Sign in
val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
    googleSDK.handleSignInResult(result.data)
}

googleSDK.signIn(launcher, object : GoogleSignInCallback {
    override fun onSuccess(user: GoogleUser) {
        // Handle success
    }
    
    override fun onError(error: Throwable) {
        // Handle error
    }
    
    override fun onCancelled() {
        // Handle cancellation
    }
})
```

### Facebook Login

```kotlin
import com.signingauth.facebook.FacebookSignInSDK
import com.signingauth.facebook.FacebookSignInCallback
import com.signingauth.facebook.model.FacebookUser

// Initialize
val facebookSDK = FacebookSignInSDK.initialize(
    context = this,
    appId = "YOUR_FACEBOOK_APP_ID"
)

// Sign in
facebookSDK.signIn(
    activity = this,
    permissions = listOf("email", "public_profile"),
    callback = object : FacebookSignInCallback {
        override fun onSuccess(user: FacebookUser) {
            // Handle success
        }
        
        override fun onError(error: Throwable) {
            // Handle error
        }
        
        override fun onCancelled() {
            // Handle cancellation
        }
    }
)

// Handle activity result
override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    super.onActivityResult(requestCode, resultCode, data)
    facebookSDK.handleActivityResult(requestCode, resultCode, data)
}
```

## Project Structure

```
AuthSigning/
├── app/                    # Sample app
├── googlesignin-sdk/       # Google Sign-In SDK module
├── facebook-sdk/          # Facebook Login SDK module
└── ...
```

## Requirements

- Android SDK 24+
- Kotlin
- Java 11+

## License

Apache License 2.0

