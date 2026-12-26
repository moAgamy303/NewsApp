package com.agamy.newsapp

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone


fun formatArticleDate(publishedAt: String): String {
    return try {
        val parser = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            Locale.US
        ).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(publishedAt) ?: return publishedAt.take(10)
        SimpleDateFormat("MMM d, yyyy", Locale.US).format(date)
    } catch (e: Exception) {
        publishedAt.take(10)
    }
}