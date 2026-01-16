package com.signingauth.googlesignin

import com.signingauth.googlesignin.model.GoogleSignInResult
import com.signingauth.googlesignin.model.GoogleUser

/**
 * Callback interface for Google Sign-In operations
 */
interface GoogleSignInCallback {
    /**
     * Called when sign-in is successful
     * @param user The signed-in user information
     */
    fun onSuccess(user: GoogleUser)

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

