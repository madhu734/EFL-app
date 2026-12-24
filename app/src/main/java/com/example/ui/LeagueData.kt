package com.example.ui

import com.example.data.model.PocketBaseResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal suspend fun <T> readPages(url: String, get: suspend (String) -> PocketBaseResponse<T>): List<T> {
    val values = mutableListOf<T>()
    val sep = if ('?' in url) "&" else "?"
    var page = 1
    do {
        val result = get(url + sep + "page=" + page)
        values.addAll(result.items)
        page++
    } while (page <= result.totalPages && result.items.isNotEmpty())
    return values
}

// PocketBase returns UTC with either a space or T between date and time.
internal fun matchTime(raw: String?): Date? {
    val value = raw?.trim()?.replace('T', ' ') ?: return null
    if (!Regex("""\d{4}-\d\d-\d\d \d\d:\d\d:\d\d(?:\.\d+)?Z?""").matches(value)) return null
    return runCatching {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }.parse(value.take(19) + "." + value.substringAfter('.', "").removeSuffix("Z").take(3).padEnd(3,'0'))
    }.getOrNull()
}
