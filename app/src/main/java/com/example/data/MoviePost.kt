package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

data class DownloadLink(
    val label: String,
    val url: String
)

@Entity(tableName = "movie_posts")
data class MoviePost(
    @PrimaryKey val id: String,
    val title: String,
    val displayTitle: String,
    val postUrl: String,
    val posterUrl: String,
    val fallbackThumbUrl: String,
    val publishedIso: String,
    val publishedMillis: Long,
    val categoriesCsv: String,
    val primaryCategory: String,
    val genre: String,
    val releaseYear: String,
    val country: String,
    val language: String,
    val runtime: String,
    val director: String,
    val cast: String,
    val subtitles: String,
    val imdbUrl: String,
    val ratingText: String,
    val synopsis: String,
    val trailerYoutubeId: String,
    val downloadLinksJson: String,
    val isSaved: Boolean = false,
    val isNewUnread: Boolean = false,
    val fetchedAtMillis: Long = System.currentTimeMillis()
) {
    val categories: List<String>
        get() = categoriesCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    val bestImageUrl: String
        get() = posterUrl.ifBlank { fallbackThumbUrl }

    val trailerUrl: String
        get() = if (trailerYoutubeId.isNotBlank()) {
            "https://www.youtube.com/watch?v=$trailerYoutubeId"
        } else {
            ""
        }

    val trailerBackdropUrl: String
        get() = if (trailerYoutubeId.isNotBlank()) {
            "https://img.youtube.com/vi/$trailerYoutubeId/hqdefault.jpg"
        } else {
            bestImageUrl
        }

    val downloadLinks: List<DownloadLink>
        get() = parseDownloadLinks(downloadLinksJson)

    val castList: List<String>
        get() = cast.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    companion object {
        fun encodeDownloadLinks(links: List<DownloadLink>): String {
            val array = JSONArray()
            links.forEach { link ->
                array.put(
                    JSONObject()
                        .put("label", link.label)
                        .put("url", link.url)
                )
            }
            return array.toString()
        }

        fun parseDownloadLinks(json: String): List<DownloadLink> {
            if (json.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(json)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val label = obj.optString("label").trim().ifBlank { "Open Link" }
                        val url = obj.optString("url").trim()
                        if (url.startsWith("https://") || url.startsWith("http://")) {
                            add(DownloadLink(label = label, url = url))
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
