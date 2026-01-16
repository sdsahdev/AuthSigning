package com.signingauth.googlesignin

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.signingauth.googlesignin.model.GoogleUser

/**
 * SDK for Google Sign-In functionality
 * 
 * Usage:
 * ```
 * val sdk = GoogleSignInSDK.initialize(context, webClientId)
 * sdk.signIn(activity, callback)
 * ```
 */
class GoogleSignInSDK private constructor(
    private val context: Context,
    private val googleSignInClient: GoogleSignInClient
) {
    private var callback: GoogleSignInCallback? = null

    companion object {
        private const val RC_SIGN_IN = 9001

        /**
         * Initialize the Google Sign-In SDK
         * @param context Application context
         * @param webClientId The OAuth 2.0 client ID from Google Cloud Console
         * @param requestIdToken Whether to request ID token (default: true)
         * @param requestServerAuthCode Whether to request server auth code (default: false)
         * @return Initialized GoogleSignInSDK instance
         */
        fun initialize(
            context: Context,
            webClientId: String,
            requestIdToken: Boolean = true,
            requestServerAuthCode: Boolean = false
        ): GoogleSignInSDK {
            val gsoBuilder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)

            if (requestIdToken) {
                gsoBuilder.requestIdToken(webClientId)
            }

            if (requestServerAuthCode) {
                gsoBuilder.requestServerAuthCode(webClientId, true)
            }

            gsoBuilder.requestEmail()
            gsoBuilder.requestProfile()

            val gso = gsoBuilder.build()
            val googleSignInClient = GoogleSignIn.getClient(context, gso)

            return GoogleSignInSDK(context, googleSignInClient)
        }
    }

    /**
     * Sign in with Google using Activity Result Launcher
     * @param activityResultLauncher ActivityResultLauncher for handling the sign-in result
     * @param callback Callback to handle the result
     */
    fun signIn(
        activityResultLauncher: ActivityResultLauncher<Intent>,
        callback: GoogleSignInCallback
    ) {
        this.callback = callback
        val signInIntent = googleSignInClient.signInIntent
        activityResultLauncher.launch(signInIntent)
    }

    /**
     * Sign in with Google using Activity (deprecated, use signIn with ActivityResultLauncher)
     * @param activity The activity to start sign-in from
     * @param callback Callback to handle the result
     */
    @Deprecated(    "Use signIn with ActivityResultLauncher instead")
    fun signIn(activity: Activity, callback: GoogleSignInCallback) {
        this.callback = callback
        val signInIntent = googleSignInClient.signInIntent
        activity.startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    /**
     * Handle the sign-in result from Activity.onActivityResult
     * @param requestCode The request code
     * @param resultCode The result code
     * @param data The intent data
     */
    @Deprecated("Use handleSignInResult with Intent instead")
    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == RC_SIGN_IN) {
            handleSignInResult(data)
        }
    }

    /**
     * Handle the sign-in result from ActivityResultLauncher
     * @param resultIntent The intent result from sign-in
     */
    fun handleSignInResult(resultIntent: Intent?) {
        val task = GoogleSignIn.getSignedInAccountFromIntent(resultIntent)
        handleSignInTask(task)
    }

    /**
     * Handle the sign-in task
     * @param task The task from Google Sign-In
     */
    private fun handleSignInTask(task: Task<GoogleSignInAccount>) {
        try {
            val account = task.getResult(ApiException::class.java)
            account?.let {
                val user = convertToGoogleUser(it)
                callback?.onSuccess(user)
            } ?: run {
                callback?.onError(Exception("Sign-in failed: Account is null"))
            }
        } catch (e: ApiException) {
            when (e.statusCode) {
                // Google Sign-In specific status codes
                12500, // SIGN_IN_CANCELLED
                com.google.android.gms.common.api.CommonStatusCodes.INTERRUPTED -> {
                    callback?.onCancelled()
                }
                com.google.android.gms.common.api.CommonStatusCodes.NETWORK_ERROR -> {
                    callback?.onError(Exception("Network error: ${e.message}", e))
                }
                com.google.android.gms.common.api.CommonStatusCodes.DEVELOPER_ERROR -> {
                    val errorMessage = buildString {
                        append("Developer Error (Code 10): ")
                        append("This usually means there's a configuration issue. ")
                        append("Please check:\n")
                        append("1. Your Web Client ID is correct in GoogleSignInSDK.initialize()\n")
                        append("2. SHA-1 fingerprint is added to Google Cloud Console\n")
                        append("3. Package name matches your app's package name\n")
                        append("4. OAuth consent screen is properly configured\n")
                        append("Original error: ${e.message}")
                    }
                    callback?.onError(Exception(errorMessage, e))
                }
                else -> {
                    callback?.onError(Exception("Sign-in failed (Code ${e.statusCode}): ${e.message}", e))
                }
            }
        } catch (e: Exception) {
            callback?.onError(e)
        } finally {
            callback = null
        }
    }

    /**
     * Convert GoogleSignInAccount to GoogleUser
     */
    private fun convertToGoogleUser(account: GoogleSignInAccount): GoogleUser {
        return GoogleUser(
            id = account.id ?: "",
            email = account.email,
            displayName = account.displayName,
            photoUrl = account.photoUrl?.toString(),
            idToken = account.idToken,
            serverAuthCode = account.serverAuthCode
        )
    }

    /**
     * Sign out the current user
     */
    fun signOut(callback: (() -> Unit)? = null) {
        googleSignInClient.signOut()
            .addOnCompleteListener {
                callback?.invoke()
            }
    }

    /**
     * Revoke access and sign out
     */
    fun revokeAccess(callback: (() -> Unit)? = null) {
        googleSignInClient.revokeAccess()
            .addOnCompleteListener {
                callback?.invoke()
            }
    }

    /**
     * Get the last signed-in account (if any)
     * @return GoogleUser if signed in, null otherwise
     */
    fun getLastSignedInAccount(): GoogleUser? {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        return account?.let { convertToGoogleUser(it) }
    }

    /**
     * Check if user is currently signed in
     * @return true if signed in, false otherwise
     */
    fun isSignedIn(): Boolean {
        return GoogleSignIn.getLastSignedInAccount(context) != null
    }
}

