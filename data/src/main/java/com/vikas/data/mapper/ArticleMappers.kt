package com.vikas.data.mapper

import com.vikas.database.entity.ArticleEntity
import com.vikas.database.entity.WatchlistEntity
import com.vikas.domain.model.Article
import com.vikas.domain.model.Priority
import com.vikas.domain.model.Watchlist
import com.vikas.network.model.ArticleDto

fun ArticleDto.toEntity(): ArticleEntity {
    return ArticleEntity(
        id = id.toString(),
        title = title,
        url = url,
        imageUrl = imageUrl ?: "",
        newsSite = newsSite,
        summary = summary,
        publishedAt = publishedAt,
        updatedAt = updatedAt
    )
}

fun ArticleEntity.toDomain(): Article {
    return Article(
        id = id,
        title = title,
        url = url,
        imageUrl = imageUrl,
        newsSite = newsSite,
        summary = summary,
        publishedAt = publishedAt,
        updatedAt = updatedAt,
        isSaved = isSaved
    )
}

fun ArticleDto.toDomain(): Article {
    return Article(
        id = id.toString(),
        title = title,
        url = url,
        imageUrl = imageUrl ?: "",
        newsSite = newsSite,
        summary = summary,
        publishedAt = publishedAt,
        updatedAt = updatedAt
    )
}

fun Watchlist.toEntity(): WatchlistEntity {
    return WatchlistEntity(
        id = id,
        title = title,
        agency = agency,
        targetDateEpochMs = targetDateEpochMs,
        priority = priority.name,
        notes = notes,
        createdAtEpochMs = createdAtEpochMs
    )
}

fun WatchlistEntity.toDomain(): Watchlist {
    return Watchlist(
        id = id,
        title = title,
        agency = agency,
        targetDateEpochMs = targetDateEpochMs,
        priority = try { Priority.valueOf(priority) } catch (e: Exception) { Priority.MEDIUM },
        notes = notes,
        createdAtEpochMs = createdAtEpochMs
    )
}
