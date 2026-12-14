package com.vikas.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vikas.database.entity.ArticleRemoteKeysEntity

@Dao
interface RemoteKeysDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(remoteKeys: List<ArticleRemoteKeysEntity>)

    @Query("SELECT * FROM article_remote_keys WHERE articleId = :articleId")
    suspend fun getRemoteKeyByArticleId(articleId: String): ArticleRemoteKeysEntity?

    @Query("DELETE FROM article_remote_keys")
    suspend fun clearRemoteKeys()
}
