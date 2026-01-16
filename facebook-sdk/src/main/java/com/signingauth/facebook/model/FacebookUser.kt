package com.signingauth.facebook.model

/**
 * Model class representing a Facebook user
 */
data class FacebookUser(
    val id: String,
    val email: String?,
    val name: String?,
    val firstName: String?,
    val lastName: String?,
    val pictureUrl: String?,
    val accessToken: String?
)

