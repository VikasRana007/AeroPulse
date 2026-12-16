package com.vikas.domain.usecase

import com.vikas.domain.model.Article
import com.vikas.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetArticlesUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    operator fun invoke(newsSite: String? = null): Flow<List<Article>> {
        return articleRepository.getArticlesStream(query = null, newsSite = newsSite)
    }
}
