package com.vikas.feed.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Purple40 = Color(0xFF6650A4)

@Composable
fun NewsSiteFilterRow(
    selectedSite: String?,
    onSiteSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val newsSites = remember { listOf("SpaceNews", "NASA", "Arstechnica", "NasaSpaceflight", "European Spaceflight") }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        newsSites.forEach { site ->
            val isSelected = selectedSite == site

            val chipBgBrush = if (isSelected) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF7E60D6),
                        Purple40
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color(0xFFF1F5F9).copy(alpha = 0.85f)
                    )
                )
            }

            val borderBrush = if (isSelected) {
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        Purple40,
                        Color.White.copy(alpha = 0.7f)
                    )
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(
                        Purple40.copy(alpha = 0.7f),
                        Purple40.copy(alpha = 0.3f),
                        Purple40.copy(alpha = 0.6f)
                    )
                )
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onSiteSelected(if (isSelected) null else site) },
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, borderBrush),
                color = Color.Transparent,
                shadowElevation = if (isSelected) 4.dp else 1.dp
            ) {
                Box(
                    modifier = Modifier.background(brush = chipBgBrush)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .height(16.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (isSelected) 0.3f else 0.5f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Text(
                        text = site,
                        color = if (isSelected) Color.White else Purple40,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}
