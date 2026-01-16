package com.signingauth.facebook.model

/**
 * Sealed class representing the result of a Facebook Sign-In operation
 */
sealed class FacebookSignInResult {
    data class Success(val user: FacebookUser) : FacebookSignInResult()
    data class Error(val exception: Throwable) : FacebookSignInResult()
    object Cancelled : FacebookSignInResult()
}

