package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String, // ID of Movie or Series
    val type: String,          // "MOVIE" or "SERIES"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val id: String, // ID of Movie or Series
    val type: String,          // "MOVIE" or "SERIES"
    val titleAr: String,
    val titleEn: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_preferences")
data class UserPreferenceEntity(
    @PrimaryKey val key: String, // e.g. "language", "theme", "logged_in_user_email", "logged_in_user_name", "notifications"
    val value: String
)
