package com.vikas.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "article_remote_keys")
data class ArticleRemoteKeysEntity(
    @PrimaryKey val articleId: String,
    val prevKey: Int?,
    val nextKey: Int?
)
