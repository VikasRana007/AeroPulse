package com.vikas.uicomponents.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vikas.domain.model.Article

private val Purple40 = Color(0xFF6650A4)

@Composable
fun ArticleCardItem(
    article: Article,
    onClick: () -> Unit,
    onBookmarkToggle: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    val reflectiveBackgroundBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF1E293B).copy(alpha = 0.95f),
                Color(0xFF0F172A).copy(alpha = 0.90f),
                Color(0xFF182232).copy(alpha = 0.95f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFF8F9FA),
                Color(0xFFF1F5F9)
            )
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Purple40.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = reflectiveBackgroundBrush)
        ) {
            // Reflective sheen highlight along top corner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.12f else 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(modifier = Modifier.padding(14.dp)) {
                AeroPulseImage(
                    imageUrl = article.imageUrl,
                    contentDescription = article.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isDark) Color(0xFF334155).copy(alpha = 0.6f) else Purple40.copy(alpha = 0.12f),
                        border = BorderStroke(
                            1.dp,
                            Purple40.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        AeroPulseLabelText(
                            text = article.newsSite,
                            color = Purple40,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (onBookmarkToggle != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (article.isSaved) Purple40.copy(alpha = 0.18f) else Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (article.isSaved) Purple40 else Purple40.copy(alpha = 0.4f)
                            )
                        ) {
                            IconButton(onClick = onBookmarkToggle) {
                                Icon(
                                    imageVector = if (article.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = Purple40
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                AeroPulseTitleText(
                    text = article.title,
                    color = Purple40,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))
                AeroPulseBodyText(
                    text = article.summary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ArticleCardItemPreview() {
    MaterialTheme {
        ArticleCardItem(
            article = Article(
                id = "1",
                title = "Starship Flight 7 Prepares for Orbital Launch Test",
                url = "https://example.com",
                imageUrl = "https://example.com/image.jpg",
                newsSite = "SpaceNews",
                summary = "SpaceX is preparing the Starship vehicle for its next test flight from Starbase, Texas with upgraded thermal protection.",
                publishedAt = "2026-03-30",
                updatedAt = "2026-03-30",
                isSaved = true
            ),
            onClick = {},
            onBookmarkToggle = {}
        )
    }
}
