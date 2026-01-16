package com.signingauth.googlesignin.model

/**
 * Sealed class representing the result of a Google Sign-In operation
 */
sealed class GoogleSignInResult {
    data class Success(val user: GoogleUser) : GoogleSignInResult()
    data class Error(val exception: Throwable) : GoogleSignInResult()
    object Cancelled : GoogleSignInResult()
}

