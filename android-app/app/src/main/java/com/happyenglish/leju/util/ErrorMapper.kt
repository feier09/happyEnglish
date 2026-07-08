package com.happyenglish.leju.util

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorMapper {
    private val gson = Gson()

    fun toUserMessage(error: Throwable): String {
        return when (error) {
            is ConnectException,
            is UnknownHostException -> "无法连接服务器，请确认后端已启动且手机与电脑在同一 WiFi"
            is SocketTimeoutException -> "连接超时，请检查网络后重试"
            is IOException -> "网络异常，请检查网络连接"
            is HttpException -> mapHttpException(error)
            is JsonSyntaxException -> "服务器返回数据异常，请稍后重试"
            is IllegalStateException -> error.message?.takeIf { it.isNotBlank() } ?: "操作失败"
            else -> error.message?.takeIf { it.isNotBlank() } ?: "操作失败，请稍后重试"
        }
    }

    private fun mapHttpException(e: HttpException): String {
        val body = e.response()?.errorBody()?.string()
        if (!body.isNullOrBlank()) {
            runCatching {
                @Suppress("UNCHECKED_CAST")
                val map = gson.fromJson(body, Map::class.java) as Map<String, Any?>
                (map["message"] as? String)?.takeIf { it.isNotBlank() }?.let { return it }
            }
        }
        return when (e.code()) {
            400 -> "请求参数有误"
            401 -> "登录已过期，请重新登录"
            403 -> "没有权限执行此操作"
            404 -> "请求的资源不存在"
            500, 502, 503 -> "服务器繁忙，请稍后重试"
            else -> "请求失败（${e.code()}）"
        }
    }
}
