package com.vikas.domain.usecase

import com.vikas.domain.repository.ArticleRepository
import javax.inject.Inject

class RefreshArticlesUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return articleRepository.refreshArticles()
    }
}
