package com.signingauth.googlesignin.model

/**
 * Model class representing a Google user
 */
data class GoogleUser(
    val id: String,
    val email: String?,
    val displayName: String?,
    val photoUrl: String?,
    val idToken: String?,
    val serverAuthCode: String?
)

