package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

data class FeedFetchResult(
    val posts: List<MoviePost>,
    val feedUpdatedIso: String,
    val totalResults: Int
)

object ScreenbukaNetwork {
    const val SITE_URL = "https://www.screenbukahq.name.ng/"
    const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36 ScreenbukaApp/1.0"

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "*/*")
                    .build()
                chain.proceed(request)
            }
            .build()
    }
}

class ScreenbukaFeedClient(
    private val client: OkHttpClient = ScreenbukaNetwork.okHttpClient
) {
    private val youtubeIdPattern = Pattern.compile(
        """(?:youtube\.com/(?:embed/|watch\?v=|shorts/)|youtu\.be/)([A-Za-z0-9_-]{11})"""
    )
    private val yearPattern = Pattern.compile("""\b(19|20)\d{2}\b""")
    private val ratingPattern = Pattern.compile("""Average rating\s+([0-9]+(?:\.[0-9]+)?\s*/\s*5)""", Pattern.CASE_INSENSITIVE)

    suspend fun fetchLatestPosts(maxResults: Int = 50): FeedFetchResult = withContext(Dispatchers.IO) {
        val allPosts = mutableListOf<MoviePost>()
        var startIndex = 1
        var feedUpdatedIso = ""
        var totalResults = 0
        val pageSize = maxResults.coerceIn(1, 50)

        while (true) {
            val url =
                "${ScreenbukaNetwork.SITE_URL}feeds/posts/default?alt=json&start-index=$startIndex&max-results=$pageSize"
            val body = executeGet(url)
            val root = JSONObject(body)
            val feed = root.optJSONObject("feed")
                ?: throw IOException("Malformed feed response from ScreenbukaHQ")

            if (feedUpdatedIso.isBlank()) {
                feedUpdatedIso = feed.optJSONObject("updated")?.optString("\$t").orEmpty()
            }
            totalResults = feed.optJSONObject("openSearch\$totalResults")
                ?.optString("\$t")
                ?.toIntOrNull() ?: totalResults

            val entries = feed.optJSONArray("entry") ?: break
            if (entries.length() == 0) break

            for (i in 0 until entries.length()) {
                val entry = entries.optJSONObject(i) ?: continue
                parseEntry(entry)?.let(allPosts::add)
            }

            // Cap initial/live fetch at 100 newest posts so sync stays super snappy on mobile data
            val fetchedSoFar = startIndex - 1 + entries.length()
            if (fetchedSoFar >= totalResults || fetchedSoFar >= 100 || entries.length() < pageSize) {
                break
            }
            startIndex += entries.length()
        }

        FeedFetchResult(
            posts = allPosts.distinctBy { it.id }.sortedByDescending { it.publishedMillis },
            feedUpdatedIso = feedUpdatedIso,
            totalResults = totalResults.coerceAtLeast(allPosts.size)
        )
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json, text/plain, */*")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code} while syncing ScreenbukaHQ")
            }
            return response.body?.string()
                ?: throw IOException("Empty response from ScreenbukaHQ")
        }
    }

    private fun parseEntry(entry: JSONObject): MoviePost? {
        val rawId = entry.optJSONObject("id")?.optString("\$t").orEmpty().trim()
        val rawTitle = entry.optJSONObject("title")?.optString("\$t").orEmpty().trim()
        if (rawId.isBlank() || rawTitle.isBlank()) return null

        val publishedIso = entry.optJSONObject("published")?.optString("\$t").orEmpty()
        val publishedMillis = parseIsoTimestamp(publishedIso)
        val categories = parseCategories(entry.optJSONArray("category"))
        val primaryCategory = categories.firstOrNull() ?: "Movies"

        val postUrl = extractAlternateUrl(entry.optJSONArray("link"))
        val mediaThumb = normalizeImageUrl(
            entry.optJSONObject("media\$thumbnail")?.optString("url").orEmpty()
        )
        val htmlContent = entry.optJSONObject("content")?.optString("\$t").orEmpty()
            .ifBlank { entry.optJSONObject("summary")?.optString("\$t").orEmpty() }

        val doc = Jsoup.parseBodyFragment(htmlContent)

        // Poster image from <figure><img> or first valid <img>
        val figureImg = doc.selectFirst("figure img")?.attr("src").orEmpty()
        val anyImg = doc.select("img").firstOrNull {
            val src = it.attr("src")
            src.isNotBlank() && !src.contains("1x1") && !src.contains("tracking")
        }?.attr("src").orEmpty()
        val posterUrl = normalizeImageUrl(figureImg.ifBlank { anyImg })

        // Trailer YouTube ID
        var trailerYoutubeId = ""
        val iframeSrc = doc.select("iframe").firstOrNull()?.attr("src").orEmpty()
        if (iframeSrc.isNotBlank()) {
            trailerYoutubeId = extractYoutubeId(iframeSrc)
        }
        if (trailerYoutubeId.isBlank()) {
            trailerYoutubeId = extractYoutubeId(htmlContent)
        }

        // Info table key-value extraction
        val infoMap = mutableMapOf<String, String>()
        doc.select("table tr").forEach { row ->
            val key = row.selectFirst("th")?.text()?.trim()?.lowercase(Locale.ROOT).orEmpty()
            val value = row.selectFirst("td")?.text()?.trim().orEmpty()
            if (key.isNotBlank() && value.isNotBlank()) {
                infoMap[key] = value
            }
        }

        // Extract synopsis paragraphs, filtering out noisy metadata dumps
        var ratingText = ""
        val synopsisParagraphs = mutableListOf<String>()
        val synopsisSection = doc.select("section").firstOrNull { section ->
            section.selectFirst("h2, h3")?.text()?.contains("synopsis", ignoreCase = true) == true
        }
        val candidateParagraphs = synopsisSection?.select("p") ?: doc.select("p")
        candidateParagraphs.forEach { p ->
            val text = p.text().trim()
            if (text.isBlank()) return@forEach

            val ratingMatcher = ratingPattern.matcher(text)
            if (ratingMatcher.find() && ratingText.isBlank()) {
                ratingText = ratingMatcher.group(1)?.replace(" ", "").orEmpty()
            }

            if (isNoisyParagraph(text)) return@forEach
            synopsisParagraphs.add(text)
        }

        val cleanSynopsis = synopsisParagraphs
            .joinToString("\n\n")
            .ifBlank { "Fresh release on ScreenbukaHQ. Tap Details or Open on Screenbuka to view the full post and links." }

        // Extract download/watch links safely
        val links = mutableListOf<DownloadLink>()
        val downloadSection = doc.select("section").firstOrNull { section ->
            val h = section.selectFirst("h2, h3")?.text().orEmpty()
            h.contains("download", ignoreCase = true) || h.contains("watch", ignoreCase = true) ||
                h.contains("link", ignoreCase = true)
        }
        val anchorElements = downloadSection?.select("a[href]") ?: emptyList()
        anchorElements.forEachIndexed { idx, a ->
            val href = a.attr("href").trim()
            if (href.startsWith("https://") || href.startsWith("http://")) {
                val label = a.text().trim().ifBlank { "Link ${idx + 1}" }
                links.add(DownloadLink(label = label, url = href))
            }
        }

        val releaseYear = infoMap["release year"]
            ?: infoMap["year"]
            ?: extractYear(rawTitle)
        val genre = infoMap["genre"] ?: primaryCategory
        val imdbRaw = infoMap["imdb rating"] ?: infoMap["imdb"].orEmpty()
        val imdbUrl = if (imdbRaw.startsWith("http")) imdbRaw else ""
        if (ratingText.isBlank() && imdbRaw.isNotBlank() && !imdbRaw.startsWith("http")) {
            ratingText = imdbRaw
        }

        val displayTitle = cleanDisplayTitle(rawTitle)
        val fallbackThumb = when {
            mediaThumb.isNotBlank() -> mediaThumb.replace("/default.jpg", "/hqdefault.jpg")
            trailerYoutubeId.isNotBlank() -> "https://img.youtube.com/vi/$trailerYoutubeId/hqdefault.jpg"
            else -> ""
        }

        return MoviePost(
            id = rawId,
            title = rawTitle,
            displayTitle = displayTitle,
            postUrl = postUrl.ifBlank { ScreenbukaNetwork.SITE_URL },
            posterUrl = posterUrl,
            fallbackThumbUrl = fallbackThumb,
            publishedIso = publishedIso,
            publishedMillis = publishedMillis,
            categoriesCsv = categories.joinToString(","),
            primaryCategory = primaryCategory,
            genre = genre,
            releaseYear = releaseYear,
            country = infoMap["country"].orEmpty(),
            language = infoMap["language"].orEmpty(),
            runtime = infoMap["runtime"] ?: infoMap["duration"].orEmpty(),
            director = infoMap["director"].orEmpty(),
            cast = infoMap["cast"] ?: infoMap["stars"].orEmpty(),
            subtitles = infoMap["subtitles"] ?: infoMap["subtitle"].orEmpty(),
            imdbUrl = imdbUrl,
            ratingText = ratingText,
            synopsis = cleanSynopsis,
            trailerYoutubeId = trailerYoutubeId,
            downloadLinksJson = MoviePost.encodeDownloadLinks(links)
        )
    }

    private fun isNoisyParagraph(text: String): Boolean {
        val lower = text.lowercase(Locale.ROOT)
        return lower.startsWith("filename:") ||
            lower.startsWith("average rating") ||
            lower.contains("no votes so far") ||
            lower.contains("be the first to rate") ||
            lower.startsWith("select an available format") ||
            (lower.contains("size:") && lower.contains("duration:") && lower.contains("imdb:")) ||
            lower == "2026" || lower == "2025" || lower == "2024" ||
            text.length < 18
    }

    private fun cleanDisplayTitle(raw: String): String {
        return raw
            .replace(Regex("""\s*\(\d{4}\)\s*"""), " ")
            .replace(Regex("""\s*[-–|]\s*(Nollywood|Hollywood|Bollywood|Korean|K-Drama|Anime|Full)\s*(Movie|Series|Drama)?\s*$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .ifBlank { raw }
    }

    private fun extractYear(text: String): String {
        val matcher = yearPattern.matcher(text)
        return if (matcher.find()) matcher.group() else ""
    }

    private fun extractYoutubeId(text: String): String {
        val matcher = youtubeIdPattern.matcher(text)
        return if (matcher.find()) matcher.group(1).orEmpty() else ""
    }

    private fun parseCategories(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val term = arr.optJSONObject(i)?.optString("term")?.trim().orEmpty()
                if (term.isNotBlank()) add(term)
            }
        }
    }

    private fun extractAlternateUrl(links: JSONArray?): String {
        if (links == null) return ""
        for (i in 0 until links.length()) {
            val obj = links.optJSONObject(i) ?: continue
            if (obj.optString("rel") == "alternate") {
                val href = obj.optString("href").trim()
                if (href.startsWith("https://") || href.startsWith("http://")) {
                    return href
                }
            }
        }
        return ""
    }

    private fun normalizeImageUrl(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.isBlank() -> ""
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("http://") -> trimmed.replaceFirst("http://", "https://")
            else -> trimmed
        }
    }

    private fun parseIsoTimestamp(iso: String): Long {
        if (iso.isBlank()) return System.currentTimeMillis()
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in formats) {
            runCatching {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (pattern.endsWith("'Z'")) {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = sdf.parse(iso)
                if (date != null) return date.time
            }
        }
        return System.currentTimeMillis()
    }
}
