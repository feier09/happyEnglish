package com.happyenglish.leju.data.model

data class ApiResult<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)

data class LoginResponse(
    val token: String,
    val user: UserProfile
)

data class UserProfile(
    val id: Long,
    val username: String,
    val nickname: String?,
    val avatarUrl: String?
)

data class SentenceDto(
    val id: Long,
    val chineseText: String,
    val englishText: String?,
    val audioUrl: String,
    val sourceType: String,
    val favoriteCount: Int,
    val isFavorited: Boolean,
    val status: String,
    val createdAt: String
)

data class LoginRequest(val username: String, val password: String)

data class RegisterRequest(val username: String, val password: String, val nickname: String?)

data class UpdateProfileRequest(val nickname: String?, val avatarUrl: String?)

data class ChangePasswordRequest(val oldPassword: String, val newPassword: String)
