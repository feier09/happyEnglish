package com.happyenglish.leju.data

import com.happyenglish.leju.data.api.ApiService
import com.happyenglish.leju.data.local.FavoriteDao
import com.happyenglish.leju.data.local.FavoriteEntity
import com.happyenglish.leju.data.local.TokenStore
import com.happyenglish.leju.data.model.ChangePasswordRequest
import com.happyenglish.leju.data.model.LoginRequest
import com.happyenglish.leju.data.model.RegisterRequest
import com.happyenglish.leju.data.model.SentenceDto
import com.happyenglish.leju.data.model.UpdateProfileRequest
import com.happyenglish.leju.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class AppRepository(
    private val api: ApiService,
    private val favoriteDao: FavoriteDao,
    private val tokenStore: TokenStore
) {
    val isLoggedIn: Boolean get() = tokenStore.isLoggedIn

    fun observeFavorites(): Flow<List<FavoriteEntity>> = favoriteDao.observeAll()

    fun searchFavorites(keyword: String): Flow<List<FavoriteEntity>> = favoriteDao.search(keyword)

    private fun <T> unwrap(result: com.happyenglish.leju.data.model.ApiResult<T>): T {
        if (!result.success || result.data == null) {
            throw IllegalStateException(result.message ?: "请求失败")
        }
        return result.data
    }

    suspend fun login(username: String, password: String): UserProfile {
        val response = unwrap(api.login(LoginRequest(username, password)))
        tokenStore.token = response.token
        tokenStore.username = response.user.username
        tokenStore.nickname = response.user.nickname
        refreshFavoritesCache()
        return response.user
    }

    suspend fun register(username: String, password: String, nickname: String?): UserProfile {
        val response = unwrap(api.register(RegisterRequest(username, password, nickname)))
        tokenStore.token = response.token
        tokenStore.username = response.user.username
        tokenStore.nickname = response.user.nickname
        refreshFavoritesCache()
        return response.user
    }

    fun logout() {
        tokenStore.clear()
    }

    suspend fun profile(): UserProfile = unwrap(api.profile())

    suspend fun updateProfile(nickname: String?) {
        unwrap(api.updateProfile(UpdateProfileRequest(nickname, null)))
        tokenStore.nickname = nickname
    }

    suspend fun changePassword(oldPassword: String, newPassword: String) {
        unwrap(api.changePassword(ChangePasswordRequest(oldPassword, newPassword)))
    }

    suspend fun hotSentences(): List<SentenceDto> = unwrap(api.hot())

    suspend fun plazaSentences(): List<SentenceDto> = unwrap(api.plaza())

    suspend fun favorites(keyword: String? = null): List<SentenceDto> {
        val list = unwrap(api.favorites(keyword))
        if (keyword.isNullOrBlank()) {
            favoriteDao.clearAll()
            favoriteDao.upsertAll(list.map { it.toEntity() })
        }
        return list
    }

    suspend fun refreshFavoritesCache() {
        favorites()
    }

    suspend fun addFavorite(sentenceId: Long) {
        unwrap(api.addFavorite(sentenceId))
        refreshFavoritesCache()
    }

    suspend fun removeFavorite(sentenceId: Long) {
        unwrap(api.removeFavorite(sentenceId))
        refreshFavoritesCache()
    }

    suspend fun uploadSentence(chinese: String, english: String?, audioFile: File): SentenceDto {
        val chineseBody = chinese.toRequestBody("text/plain".toMediaTypeOrNull())
        val englishBody = english?.toRequestBody("text/plain".toMediaTypeOrNull())
        val requestFile = audioFile.asRequestBody("audio/*".toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("audio", audioFile.name, requestFile)
        val result = unwrap(api.uploadSentence(chineseBody, englishBody, part))
        refreshFavoritesCache()
        return result
    }

    suspend fun randomFromCache(): FavoriteEntity? {
        val cached = favoriteDao.observeAll()
        // use one-shot read via favorites API fallback
        val list = favorites()
        if (list.isEmpty()) return null
        return list.random().toEntity()
    }

    private fun SentenceDto.toEntity() = FavoriteEntity(
        id = id,
        chineseText = chineseText,
        englishText = englishText,
        audioUrl = audioUrl,
        sourceType = sourceType,
        favoriteCount = favoriteCount,
        createdAt = createdAt
    )
}
