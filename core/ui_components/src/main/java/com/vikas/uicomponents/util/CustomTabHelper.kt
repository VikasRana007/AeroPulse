package com.vikas.uicomponents.util

import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent

object CustomTabHelper {

    fun launchUrl(context: Context, url: String): Boolean {
        return try {
            val uri = Uri.parse(url)
            val intent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            intent.launchUrl(context, uri)
            true
        } catch (e: Exception) {
            false
        }
    }
}
