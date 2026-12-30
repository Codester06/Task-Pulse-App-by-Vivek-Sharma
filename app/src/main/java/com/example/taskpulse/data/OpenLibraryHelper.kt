package com.example.taskpulse.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class BookSearchSuggestion(
    val title: String,
    val author: String,
    val pages: Int?,
    val coverUrl: String?,
    val suggestedType: String
)

/**
 * Free, zero-API-key online book/novel search & cached cover fetcher powered by Open Library.
 * Uses only built-in HttpURLConnection + BitmapFactory (zero extra Gradle dependencies).
 */
object OpenLibraryHelper {

    suspend fun search(query: String): List<BookSearchSuggestion> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) return@withContext emptyList()

        runCatching {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val url = URL(
                "https://openlibrary.org/search.json?q=$encoded&limit=6&fields=title,author_name,number_of_pages_median,cover_i,subject"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 6_000
                readTimeout = 6_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "TaskPulseAndroid/1.0")
            }

            try {
                if (conn.responseCode != 200) return@withContext emptyList()
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val docs = JSONObject(body).optJSONArray("docs") ?: return@withContext emptyList()

                buildList {
                    for (i in 0 until docs.length()) {
                        val doc = docs.getJSONObject(i)
                        val title = doc.optString("title").takeIf { it.isNotBlank() } ?: continue
                        val authorsArr = doc.optJSONArray("author_name")
                        val author = if (authorsArr != null && authorsArr.length() > 0) {
                            authorsArr.optString(0, "")
                        } else ""
                        val pages = if (doc.has("number_of_pages_median") && !doc.isNull("number_of_pages_median")) {
                            doc.optInt("number_of_pages_median").takeIf { it > 0 }
                        } else null
                        val coverId = if (doc.has("cover_i") && !doc.isNull("cover_i")) {
                            doc.optLong("cover_i").takeIf { it > 0L }
                        } else null
                        val coverUrl = coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }

                        val subjects = doc.optJSONArray("subject")?.toString()?.lowercase() ?: ""
                        val suggestedType = when {
                            subjects.contains("manga") || subjects.contains("comic") -> "Manga"
                            subjects.contains("fiction") || subjects.contains("novel") -> "Novel"
                            else -> "Book"
                        }

                        add(
                            BookSearchSuggestion(
                                title = title,
                                author = author,
                                pages = pages,
                                coverUrl = coverUrl,
                                suggestedType = suggestedType
                            )
                        )
                    }
                }
            } finally {
                conn.disconnect()
            }
        }.getOrElse { emptyList() }
    }

    suspend fun loadCover(context: Context, coverUrl: String): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val cacheDir = File(context.cacheDir, "covers").apply { mkdirs() }
            val file = File(cacheDir, "${coverUrl.hashCode()}.jpg")
            if (file.exists() && file.length() > 0L) {
                return@withContext BitmapFactory.decodeFile(file.absolutePath)
            }

            val conn = (URL(coverUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6_000
                readTimeout = 6_000
                setRequestProperty("User-Agent", "TaskPulseAndroid/1.0")
            }
            try {
                if (conn.responseCode != 200) return@withContext null
                val bytes = conn.inputStream.use { it.readBytes() }
                if (bytes.isNotEmpty()) {
                    file.writeBytes(bytes)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } else {
                    null
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}
