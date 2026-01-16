package com.signingauth.reactnative

import android.app.Activity
import android.content.Intent
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.ReadableArray
import com.facebook.react.modules.core.ActivityEventListener
import com.signingauth.facebook.FacebookSignInCallback
import com.signingauth.facebook.FacebookSignInSDK
import com.signingauth.facebook.model.FacebookUser

class FacebookSignInModule(
    reactContext: ReactApplicationContext
) : ReactContextBaseJavaModule(reactContext), ActivityEventListener {

    private var facebookSignInSDK: FacebookSignInSDK? = null
    private var signInPromise: Promise? = null

    init {
        reactContext.addActivityEventListener(this)
    }

    override fun getName(): String = "FacebookSignInSDK"

    /**
     * Initialize the Facebook Sign-In SDK
     */
    @ReactMethod
    fun initialize(appId: String, promise: Promise) {
        try {
            facebookSignInSDK = FacebookSignInSDK.initialize(
                context = reactApplicationContext,
                appId = appId
            )
            promise.resolve(true)
        } catch (e: Exception) {
            promise.reject("INIT_ERROR", "Failed to initialize Facebook Sign-In SDK: ${e.message}", e)
        }
    }

    /**
     * Sign in with Facebook (default permissions: email, public_profile)
     */
    @ReactMethod
    fun signIn(promise: Promise) {
        signInInternal(null, promise)
    }

    /**
     * Sign in with Facebook with custom permissions
     */
    @ReactMethod
    fun signInWithPermissions(permissions: ReadableArray, promise: Promise) {
        signInInternal(permissions, promise)
    }

    private fun signInInternal(permissions: ReadableArray?, promise: Promise) {
        if (facebookSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Facebook Sign-In SDK is not initialized. Call initialize() first.")
            return
        }

        if (signInPromise != null) {
            promise.reject("IN_PROGRESS", "A sign-in operation is already in progress.")
            return
        }

        val activity = reactApplicationContext.currentActivity
        if (activity == null) {
            promise.reject("NO_ACTIVITY", "No current activity available")
            return
        }

        signInPromise = promise

        val permissionsList: List<String> =
            if (permissions == null) {
                listOf("email", "public_profile")
            } else {
                val list = mutableListOf<String>()
                for (i in 0 until permissions.size()) {
                    val p = permissions.getString(i)
                    if (!p.isNullOrBlank()) list.add(p)
                }
                if (list.isEmpty()) listOf("email", "public_profile") else list
            }

        val callback = object : FacebookSignInCallback {
            override fun onSuccess(user: FacebookUser) {
                val result = Arguments.createMap().apply {
                    putString("id", user.id)
                    putString("email", user.email)
                    putString("name", user.name)
                    putString("firstName", user.firstName)
                    putString("lastName", user.lastName)
                    putString("pictureUrl", user.pictureUrl)
                    putString("accessToken", user.accessToken)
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
            facebookSignInSDK!!.signIn(activity, permissionsList, callback)
        } catch (e: Exception) {
            signInPromise?.reject("SIGN_IN_ERROR", "Failed to start sign-in: ${e.message}", e)
            signInPromise = null
        }
    }

    /**
     * Sign out the current user
     */
    @ReactMethod
    fun signOut(promise: Promise) {
        if (facebookSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Facebook Sign-In SDK is not initialized")
            return
        }
        facebookSignInSDK?.signOut {
            promise.resolve(true)
        }
    }

    /**
     * Check if user is currently signed in
     */
    @ReactMethod
    fun isSignedIn(promise: Promise) {
        if (facebookSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Facebook Sign-In SDK is not initialized")
            return
        }
        promise.resolve(facebookSignInSDK?.isSignedIn() ?: false)
    }

    /**
     * Get current access token (string) if any
     */
    @ReactMethod
    fun getCurrentAccessToken(promise: Promise) {
        if (facebookSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Facebook Sign-In SDK is not initialized")
            return
        }
        val token = facebookSignInSDK?.getCurrentAccessToken()?.token
        promise.resolve(token)
    }

    /**
     * Get current user (basic token-derived info) if any
     */
    @ReactMethod
    fun getCurrentUser(promise: Promise) {
        if (facebookSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Facebook Sign-In SDK is not initialized")
            return
        }
        val user = facebookSignInSDK?.getCurrentUser()
        if (user == null) {
            promise.resolve(null)
            return
        }
        val result = Arguments.createMap().apply {
            putString("id", user.id)
            putString("email", user.email)
            putString("name", user.name)
            putString("firstName", user.firstName)
            putString("lastName", user.lastName)
            putString("pictureUrl", user.pictureUrl)
            putString("accessToken", user.accessToken)
        }
        promise.resolve(result)
    }

    /**
     * Fetch full user info via Graph API (requires token + permissions)
     */
    @ReactMethod
    fun fetchCurrentUserInfo(promise: Promise) {
        if (facebookSignInSDK == null) {
            promise.reject("NOT_INITIALIZED", "Facebook Sign-In SDK is not initialized")
            return
        }
        facebookSignInSDK?.fetchCurrentUserInfo { user ->
            if (user == null) {
                promise.resolve(null)
            } else {
                val result = Arguments.createMap().apply {
                    putString("id", user.id)
                    putString("email", user.email)
                    putString("name", user.name)
                    putString("firstName", user.firstName)
                    putString("lastName", user.lastName)
                    putString("pictureUrl", user.pictureUrl)
                    putString("accessToken", user.accessToken)
                }
                promise.resolve(result)
            }
        }
    }

    override fun onActivityResult(activity: Activity?, requestCode: Int, resultCode: Int, data: Intent?) {
        if (facebookSignInSDK != null && signInPromise != null) {
            facebookSignInSDK?.handleActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        // Not needed for Facebook Sign-In
    }
}



