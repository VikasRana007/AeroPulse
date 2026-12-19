package com.vikas.domain.usecase

import com.vikas.domain.repository.ArticleRepository
import javax.inject.Inject

class ToggleSaveArticleUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(articleId: String): Result<Boolean> {
        return articleRepository.toggleSaveArticle(articleId)
    }
}
