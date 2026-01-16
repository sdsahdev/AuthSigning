package com.signingauth.facebook

import com.signingauth.facebook.model.FacebookUser

/**
 * Callback interface for Facebook Sign-In operations
 */
interface FacebookSignInCallback {
    /**
     * Called when sign-in is successful
     * @param user The signed-in user information
     */
    fun onSuccess(user: FacebookUser)

    /**
     * Called when sign-in fails
     * @param error The error that occurred during sign-in
     */
    fun onError(error: Throwable)

    /**
     * Called when sign-in is cancelled by the user
     */
    fun onCancelled()
}

