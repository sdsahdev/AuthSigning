package com.signingauth.reactnative

import android.app.Activity
import android.content.Intent
import com.facebook.react.bridge.*
import com.facebook.react.modules.core.ActivityEventListener
import com.signingauth.googlesignin.GoogleSignInCallback
import com.signingauth.googlesignin.GoogleSignInSDK
import com.signingauth.googlesignin.model.GoogleUser

class GoogleSignInModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext), ActivityEventListener {

    private var googleSignInSDK: GoogleSignInSDK? = null
    private var signInPromise: Promise? = null
    private var webClientId: String? = null

    init {
        reactContext.addActivityEventListener(this)
    }

    override fun getName(): String {
        return "GoogleSignInSDK"
    }

    /**
     * Initialize the Google Sign-In SDK
     */
    @ReactMethod
    fun initialize(webClientId: String, promise: Promise) {
        try {
            this.webClientId = webClientId
            googleSignInSDK = GoogleSignInSDK.initialize(
                context = reactApplicationContext,
                webClientId = webClientId,
                requestIdToken = true,
                requestServerAuthCode = false
            )
            promise.resolve(true)
        } catch (e: Exception) {
            promise.reject("INIT_ERROR", "Failed to initialize Google Sign-In SDK: ${e.message}", e)
        }
    }

    /**
     * Sign in with Google
     */
    @ReactMethod
    fun signIn(promise: Promise) {
        if (googleSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Google Sign-In SDK is not initialized. Call initialize() first.")
            return
        }

        val activity = reactApplicationContext.currentActivity
        if (activity == null) {
            promise.reject("NO_ACTIVITY", "No current activity available")
            return
        }

        signInPromise = promise

        val callback = object : GoogleSignInCallback {
            override fun onSuccess(user: GoogleUser) {
                val result = Arguments.createMap().apply {
                    putString("id", user.id)
                    putString("email", user.email)
                    putString("displayName", user.displayName)
                    putString("photoUrl", user.photoUrl)
                    putString("idToken", user.idToken)
                    putString("serverAuthCode", user.serverAuthCode)
                }
                signInPromise?.resolve(result)
                signInPromise = null
            }

            override fun onError(error: Throwable) {
                signInPromise?.reject("SIGN_IN_ERROR", "Sign-in failed: ${error.message}", error)
                signInPromise = null
            }

            override fun onCancelled() {
                signInPromise?.reject("SIGN_IN_CANCELLED", "Sign-in was cancelled by the user")
                signInPromise = null
            }
        }

        try {
            // Use the deprecated method for React Native compatibility
            googleSignInSDK!!.signIn(activity, callback)
        } catch (e: Exception) {
            promise.reject("SIGN_IN_ERROR", "Failed to start sign-in: ${e.message}", e)
            signInPromise = null
        }
    }

    /**
     * Sign out the current user
     */
    @ReactMethod
    fun signOut(promise: Promise) {
        if (googleSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Google Sign-In SDK is not initialized")
            return
        }

        googleSignInSDK?.signOut {
            promise.resolve(true)
        }
    }

    /**
     * Revoke access and sign out
     */
    @ReactMethod
    fun revokeAccess(promise: Promise) {
        if (googleSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Google Sign-In SDK is not initialized")
            return
        }

        googleSignInSDK?.revokeAccess {
            promise.resolve(true)
        }
    }

    /**
     * Get the last signed-in account
     */
    @ReactMethod
    fun getLastSignedInAccount(promise: Promise) {
        if (googleSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Google Sign-In SDK is not initialized")
            return
        }

        val user = googleSignInSDK?.getLastSignedInAccount()
        if (user != null) {
            val result = Arguments.createMap().apply {
                putString("id", user.id)
                putString("email", user.email)
                putString("displayName", user.displayName)
                putString("photoUrl", user.photoUrl)
                putString("idToken", user.idToken)
                putString("serverAuthCode", user.serverAuthCode)
            }
            promise.resolve(result)
        } else {
            promise.resolve(null)
        }
    }

    /**
     * Check if user is currently signed in
     */
    @ReactMethod
    fun isSignedIn(promise: Promise) {
        if (googleSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Google Sign-In SDK is not initialized")
            return
        }

        val isSignedIn = googleSignInSDK?.isSignedIn() ?: false
        promise.resolve(isSignedIn)
    }

    override fun onActivityResult(activity: Activity?, requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == RC_SIGN_IN && signInPromise != null) {
            googleSignInSDK?.handleActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        // Not needed for Google Sign-In
    }

    companion object {
        private const val RC_SIGN_IN = 9001
    }
}

