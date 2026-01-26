package com.example.hivehub.models

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: LoginData? = null
)

data class LoginData(
    val token: String,
    val user: User,
    val navigation: Map<String, String>,
    val permissions: Map<String, Boolean>
)

data class User(
    val id: Int,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    val role: String,
    val status: String,
    @SerializedName("college_name") val collegeName: String?,
    val department: String?
)
