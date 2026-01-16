package com.signingauth.facebook

import android.content.Context
import com.facebook.AccessToken
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.GraphRequest
import com.facebook.GraphResponse
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.signingauth.facebook.model.FacebookUser
import org.json.JSONObject

/**
 * SDK for Facebook Sign-In functionality
 * 
 * Usage:
 * ```
 * val sdk = FacebookSignInSDK.initialize(context, appId)
 * sdk.signIn(activity, permissions, callback)
 * ```
 */
class FacebookSignInSDK private constructor(
    private val context: Context,
    private val appId: String
) {
    private var callback: FacebookSignInCallback? = null
    private val callbackManager = CallbackManager.Factory.create()

    companion object {
        /**
         * Initialize the Facebook Sign-In SDK
         * @param context Application context
         * @param appId The Facebook App ID from Facebook Developer Console
         * @return Initialized FacebookSignInSDK instance
         */
        fun initialize(
            context: Context,
            appId: String
        ): FacebookSignInSDK {
            return FacebookSignInSDK(context, appId)
        }
    }

    /**
     * Get the CallbackManager for handling Facebook login results
     * This should be used in Activity.onActivityResult or Fragment.onActivityResult
     * @return CallbackManager instance
     */
    fun getCallbackManager(): CallbackManager {
        return callbackManager
    }

    /**
     * Sign in with Facebook
     * @param activity The activity to start sign-in from
     * @param permissions List of permissions to request (default: email, public_profile)
     * @param callback Callback to handle the result
     */
    fun signIn(
        activity: android.app.Activity,
        permissions: List<String> = listOf("email", "public_profile"),
        callback: FacebookSignInCallback
    ) {
        this.callback = callback
        
        LoginManager.getInstance().registerCallback(
            callbackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(loginResult: LoginResult) {
                    fetchUserInfo(loginResult.accessToken)
                }

                override fun onCancel() {
                    callback.onCancelled()
                    this@FacebookSignInSDK.callback = null
                }

                override fun onError(exception: FacebookException) {
                    callback.onError(exception)
                    this@FacebookSignInSDK.callback = null
                }
            }
        )

        LoginManager.getInstance().logInWithReadPermissions(activity, permissions)
    }

    /**
     * Sign in with Facebook using Fragment
     * @param fragment The fragment to start sign-in from
     * @param permissions List of permissions to request (default: email, public_profile)
     * @param callback Callback to handle the result
     */
    fun signIn(
        fragment: android.app.Fragment,
        permissions: List<String> = listOf("email", "public_profile"),
        callback: FacebookSignInCallback
    ) {
        this.callback = callback
        
        LoginManager.getInstance().registerCallback(
            callbackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(loginResult: LoginResult) {
                    fetchUserInfo(loginResult.accessToken)
                }

                override fun onCancel() {
                    callback.onCancelled()
                    this@FacebookSignInSDK.callback = null
                }

                override fun onError(exception: FacebookException) {
                    callback.onError(exception)
                    this@FacebookSignInSDK.callback = null
                }
            }
        )

        LoginManager.getInstance().logInWithReadPermissions(fragment, permissions)
    }

    /**
     * Sign in with Facebook using androidx Fragment
     * @param fragment The fragment to start sign-in from
     * @param permissions List of permissions to request (default: email, public_profile)
     * @param callback Callback to handle the result
     */
    fun signIn(
        fragment: androidx.fragment.app.Fragment,
        permissions: List<String> = listOf("email", "public_profile"),
        callback: FacebookSignInCallback
    ) {
        this.callback = callback
        
        LoginManager.getInstance().registerCallback(
            callbackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(loginResult: LoginResult) {
                    fetchUserInfo(loginResult.accessToken)
                }

                override fun onCancel() {
                    callback.onCancelled()
                    this@FacebookSignInSDK.callback = null
                }

                override fun onError(exception: FacebookException) {
                    callback.onError(exception)
                    this@FacebookSignInSDK.callback = null
                }
            }
        )

        LoginManager.getInstance().logInWithReadPermissions(fragment, permissions)
    }

    /**
     * Handle the sign-in result from Activity.onActivityResult
     * @param requestCode The request code
     * @param resultCode The result code
     * @param data The intent data
     */
    fun handleActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        callbackManager.onActivityResult(requestCode, resultCode, data)
    }

    /**
     * Fetch user information from Facebook Graph API
     */
    private fun fetchUserInfo(accessToken: AccessToken) {
        fetchUserInfo(accessToken, null)
    }

    /**
     * Sign out the current user
     */
    fun signOut(callback: (() -> Unit)? = null) {
        LoginManager.getInstance().logOut()
        callback?.invoke()
    }

    /**
     * Get the current access token (if any)
     * @return AccessToken if signed in, null otherwise
     */
    fun getCurrentAccessToken(): AccessToken? {
        return AccessToken.getCurrentAccessToken()
    }

    /**
     * Check if user is currently signed in
     * @return true if signed in, false otherwise
     */
    fun isSignedIn(): Boolean {
        val accessToken = AccessToken.getCurrentAccessToken()
        return accessToken != null && !accessToken.isExpired
    }

    /**
     * Get the current signed-in user information
     * @return FacebookUser if signed in, null otherwise
     */
    fun getCurrentUser(): FacebookUser? {
        val accessToken = AccessToken.getCurrentAccessToken()
        return accessToken?.let {
            // Note: This requires a separate Graph API call to get full user info
            // For simplicity, returning basic info from token
            FacebookUser(
                id = it.userId ?: "",
                email = null,
                name = null,
                firstName = null,
                lastName = null,
                pictureUrl = null,
                accessToken = it.token
            )
        }
    }

    /**
     * Fetch full user information for the currently signed-in user
     * @param callback Callback to receive the user information
     */
    fun fetchCurrentUserInfo(callback: (FacebookUser?) -> Unit) {
        val accessToken = AccessToken.getCurrentAccessToken()
        if (accessToken != null && !accessToken.isExpired) {
            fetchUserInfo(accessToken, callback)
        } else {
            callback(null)
        }
    }

    /**
     * Fetch user information from Facebook Graph API with callback
     */
    private fun fetchUserInfo(accessToken: AccessToken, callback: ((FacebookUser?) -> Unit)? = null) {
        val request = GraphRequest.newMeRequest(
            accessToken
        ) { jsonObject: JSONObject?, response: GraphResponse? ->
            try {
                jsonObject?.let { json ->
                    val user = FacebookUser(
                        id = json.optString("id", ""),
                        email = json.optString("email"),
                        name = json.optString("name"),
                        firstName = json.optString("first_name"),
                        lastName = json.optString("last_name"),
                        pictureUrl = json.optJSONObject("picture")
                            ?.optJSONObject("data")
                            ?.optString("url"),
                        accessToken = accessToken.token
                    )
                    callback?.invoke(user)
                    if (callback == null) {
                        this@FacebookSignInSDK.callback?.onSuccess(user)
                    }
                } ?: run {
                    callback?.invoke(null)
                    if (callback == null) {
                        this@FacebookSignInSDK.callback?.onError(Exception("Failed to fetch user information"))
                    }
                }
            } catch (e: Exception) {
                callback?.invoke(null)
                if (callback == null) {
                    this@FacebookSignInSDK.callback?.onError(e)
                }
            } finally {
                if (callback == null) {
                    this@FacebookSignInSDK.callback = null
                }
            }
        }

        val parameters = android.os.Bundle()
        parameters.putString(
            "fields",
            "id,name,first_name,last_name,email,picture.type(large)"
        )
        request.parameters = parameters
        request.executeAsync()
    }
}

