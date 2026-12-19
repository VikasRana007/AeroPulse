package com.vikas.uicomponents.navigation

import android.net.Uri

object DeepLinkHandler {

    fun parseUri(uri: Uri?): NavKey? {
        if (uri == null) return null
        return parseUriString(uri.toString())
    }

    fun parseUriString(uriString: String?): NavKey? {
        if (uriString.isNullOrBlank()) return null
        val clean = uriString.trim().lowercase()

        if (clean.startsWith("aeropulse://")) {
            val path = clean.removePrefix("aeropulse://")
            val parts = path.split("/").filter { it.isNotBlank() }
            if (parts.isEmpty()) return NavKey.Feed

            return when (parts[0]) {
                "bookmarks" -> NavKey.Bookmarks
                "create" -> NavKey.CreateWatchlist
                "article" -> {
                    val id = parts.getOrNull(1)
                    if (!id.isNullOrBlank()) NavKey.ArticleDetail(id) else NavKey.Feed
                }
                else -> NavKey.Feed
            }
        }

        if (clean.startsWith("http://") || clean.startsWith("https://")) {
            val noScheme = clean.removePrefix("http://").removePrefix("https://")
            if (noScheme.startsWith("aeropulse.app") || noScheme.startsWith("www.aeropulse.app")) {
                val path = noScheme.removePrefix("www.").removePrefix("aeropulse.app")
                val parts = path.split("/").filter { it.isNotBlank() }
                if (parts.isEmpty()) return NavKey.Feed

                return when (parts[0]) {
                    "bookmarks" -> NavKey.Bookmarks
                    "create" -> NavKey.CreateWatchlist
                    "article" -> {
                        val id = parts.getOrNull(1)
                        if (!id.isNullOrBlank()) NavKey.ArticleDetail(id) else NavKey.Feed
                    }
                    else -> NavKey.Feed
                }
            }
        }

        return null
    }
}
