package com.vikas.feed.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NewsSiteFilterRow(
    selectedSite: String?,
    onSiteSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val newsSites = remember { listOf("SpaceNews", "NASA", "Technical", "European Spaceflight") }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        newsSites.forEach { site ->
            FilterChip(
                selected = selectedSite == site,
                onClick = { onSiteSelected(site) },
                label = { Text(site) }
            )
        }
    }
}