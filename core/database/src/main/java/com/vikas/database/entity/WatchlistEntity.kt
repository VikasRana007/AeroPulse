package com.vikas.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val id: String,
    val title: String,
    val agency: String,
    val targetDateEpochMs: Long,
    val priority: String,
    val notes: String,
    val createdAtEpochMs: Long
)
