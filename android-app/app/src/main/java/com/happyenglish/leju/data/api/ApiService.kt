package com.happyenglish.leju.data.api

import com.happyenglish.leju.data.model.ApiResult
import com.happyenglish.leju.data.model.ChangePasswordRequest
import com.happyenglish.leju.data.model.LoginRequest
import com.happyenglish.leju.data.model.LoginResponse
import com.happyenglish.leju.data.model.RegisterRequest
import com.happyenglish.leju.data.model.SentenceDto
import com.happyenglish.leju.data.model.UpdateProfileRequest
import com.happyenglish.leju.data.model.UserProfile
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Multipart

interface ApiService {
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResult<LoginResponse>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResult<LoginResponse>

    @GET("api/auth/profile")
    suspend fun profile(): ApiResult<UserProfile>

    @PUT("api/auth/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): ApiResult<Unit>

    @PUT("api/auth/password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): ApiResult<Unit>

    @GET("api/sentences/hot")
    suspend fun hot(@Query("count") count: Int = 10): ApiResult<List<SentenceDto>>

    @GET("api/sentences/plaza")
    suspend fun plaza(@Query("page") page: Int = 1): ApiResult<List<SentenceDto>>

    @GET("api/sentences/search")
    suspend fun search(@Query("q") q: String): ApiResult<List<SentenceDto>>

    @GET("api/favorites")
    suspend fun favorites(@Query("q") q: String? = null): ApiResult<List<SentenceDto>>

    @GET("api/favorites/random")
    suspend fun randomFavorite(): ApiResult<SentenceDto>

    @POST("api/favorites/{id}")
    suspend fun addFavorite(@Path("id") id: Long): ApiResult<Unit>

    @DELETE("api/favorites/{id}")
    suspend fun removeFavorite(@Path("id") id: Long): ApiResult<Unit>

    @Multipart
    @POST("api/sentences")
    suspend fun uploadSentence(
        @Part("ChineseText") chineseText: RequestBody,
        @Part("EnglishText") englishText: RequestBody?,
        @Part audio: MultipartBody.Part
    ): ApiResult<SentenceDto>
}
