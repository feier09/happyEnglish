package com.happyenglish.leju.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_sentences")
data class FavoriteEntity(
    @PrimaryKey val id: Long,
    val chineseText: String,
    val englishText: String?,
    val audioUrl: String,
    val sourceType: String,
    val favoriteCount: Int,
    val createdAt: String
)
