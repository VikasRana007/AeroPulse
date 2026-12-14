package com.vikas.domain.model

data class Watchlist(
    val id: String,
    val title: String,
    val agency: String,
    val targetDateEpochMs: Long,
    val priority: Priority,
    val notes: String,
    val createdAtEpochMs: Long
)

enum class Priority {
    HIGH, MEDIUM, LOW
}
