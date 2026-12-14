package com.vikas.domain.usecase

import com.vikas.domain.model.Article
import com.vikas.domain.repository.ArticleRepository

class GetArticleDetailUseCase(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: String): Result<Article> {
        return articleRepository.getArticleById(articleId)
    }
}
