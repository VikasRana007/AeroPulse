package com.vikas.domain.usecase

import com.vikas.domain.model.Article
import com.vikas.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchArticlesUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    operator fun invoke(query: String): Flow<List<Article>> {
        return articleRepository.getArticlesStream(query = query, newsSite = null)
    }
}
