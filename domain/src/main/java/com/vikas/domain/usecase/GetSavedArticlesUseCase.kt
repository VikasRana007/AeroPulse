package com.vikas.domain.usecase

import com.vikas.domain.model.Article
import com.vikas.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSavedArticlesUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    operator fun invoke(): Flow<List<Article>> {
        return articleRepository.getSavedArticlesStream()
    }
}
