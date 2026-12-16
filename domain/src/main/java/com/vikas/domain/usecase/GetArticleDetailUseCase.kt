package com.vikas.domain.usecase

import com.vikas.domain.model.Article
import com.vikas.domain.repository.ArticleRepository
import javax.inject.Inject

class GetArticleDetailUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: String): Result<Article> {
        return articleRepository.getArticleById(articleId)
    }
}
