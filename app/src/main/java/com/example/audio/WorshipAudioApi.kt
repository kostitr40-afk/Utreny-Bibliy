package com.example.audio

import com.example.data.prefs.WorshipVocalMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class WorshipTrackItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String,
    val sourceType: String, // "RADIO", "PREVIEW", "LOCAL", "SAVED_URL"
    val isLiveStream: Boolean = false
)

/**
 * Open, zero-key worship audio discovery using Radio Browser API (live Christian/worship streams)
 * and iTunes Search API (worship/ambient song discovery). No API keys required.
 */
object WorshipAudioApi {

    private val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(9, TimeUnit.SECONDS)
        .build()

    val curatedPresets: List<WorshipTrackItem> = listOf(
        WorshipTrackItem(
            id = "preset_vera",
            title = "Радио ВЕРА",
            subtitle = "Православное радио • тихая музыка и слово",
            url = "http://radiovera.hostingradio.ru:8007/radiovera_128",
            sourceType = "РАДИО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radonezh",
            title = "Радио «Радонеж»",
            subtitle = "Духовные беседы и песнопения",
            url = "http://icecast.radonezh.cdnvideo.ru:8000/rad128",
            sourceType = "РАДИО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_grad_petrov",
            title = "Радио «Град Петров»",
            subtitle = "Христианское радио • Санкт-Петербург",
            url = "https://stream.grad-petrov.ru:8094/aac",
            sourceType = "РАДИО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_afr_music",
            title = "Ancient Faith Music",
            subtitle = "Православные хоры и литургические песнопения",
            url = "https://ancientfaith.streamguys1.com/music",
            sourceType = "ХОР",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_zradio_christian",
            title = "ZRadio Christian Worship",
            subtitle = "Современное христианское прославление",
            url = "http://ice1.zradio.org:80/c/high.mp3",
            sourceType = "ХВАЛА",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_afr_talk",
            title = "Ancient Faith Talk",
            subtitle = "Христианские проповеди и Писание (EN)",
            url = "https://ancientfaith.streamguys1.com/talk",
            sourceType = "СЛОВО",
            isLiveStream = true
        )
    )

    suspend fun searchWorshipAudio(
        keywords: String,
        language: String,
        style: String,
        vocalMode: WorshipVocalMode
    ): Result<List<WorshipTrackItem>> = withContext(Dispatchers.IO) {
        val results = mutableListOf<WorshipTrackItem>()
        val vocalTerm = when (vocalMode) {
            WorshipVocalMode.INSTRUMENTAL -> "christian instrumental"
            WorshipVocalMode.VOCAL -> "worship song"
            WorshipVocalMode.ANY -> "christian worship"
        }
        val queryBase = listOf(keywords.trim(), style.trim(), vocalTerm)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { "christian worship" }

        // 1. Query Radio Browser strictly with Christian / Orthodox / Worship tags
        val radioTags = when {
            style.equals("choir", ignoreCase = true) -> listOf("orthodox", "christian")
            language == "ru" -> listOf("christian", "orthodox", "worship")
            vocalMode == WorshipVocalMode.INSTRUMENTAL -> listOf("worship", "christian")
            else -> listOf("worship", "christian", "gospel")
        }
        for (tag in radioTags) {
            runCatching {
                val encTag = URLEncoder.encode(tag, "UTF-8")
                val radioUrl =
                    "https://de1.api.radio-browser.info/json/stations/bytag/$encTag?limit=8&hidebroken=true&order=votes&reverse=true"
                val req = Request.Builder()
                    .url(radioUrl)
                    .header("User-Agent", "MorningBibleAndroid/1.0")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body?.string().orEmpty()
                        val arr = JSONArray(body)
                        for (i in 0 until arr.length()) {
                            val st = arr.getJSONObject(i)
                            val streamUrl = st.optString("url_resolved", "").ifBlank { st.optString("url", "") }
                            val name = st.optString("name", "").trim()
                            val country = st.optString("country", "").trim()
                            val tags = st.optString("tags", "").take(42)
                            if (streamUrl.startsWith("http") && name.isNotBlank()) {
                                results.add(
                                    WorshipTrackItem(
                                        id = "radio_${st.optString("stationuuid", i.toString())}",
                                        title = name,
                                        subtitle = listOfNotNull(
                                            country.takeIf { it.isNotBlank() },
                                            tags.takeIf { it.isNotBlank() }
                                        ).joinToString(" • ").ifBlank { "Христианское радио" },
                                        url = streamUrl,
                                        sourceType = "РАДИО",
                                        isLiveStream = true
                                    )
                                )
                            }
                        }
                    }
                }
            }
            if (results.size >= 12) break
        }

        // 2. Try iTunes Search API for worship/ambient previews matching user keywords & language
        runCatching {
            val langSuffix = when (language) {
                "ru" -> " прославление"
                "uk" -> " християнська"
                else -> ""
            }
            val encodedTerm = URLEncoder.encode("$queryBase$langSuffix".trim(), "UTF-8")
            val url = "https://itunes.apple.com/search?media=music&entity=song&limit=10&term=$encodedTerm"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "MorningBibleAndroid/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    val root = JSONObject(body)
                    val arr = root.optJSONArray("results") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        val previewUrl = item.optString("previewUrl", "")
                        val trackName = item.optString("trackName", "").trim()
                        val artistName = item.optString("artistName", "").trim()
                        if (previewUrl.startsWith("http") && trackName.isNotBlank()) {
                            results.add(
                                WorshipTrackItem(
                                    id = "itunes_${item.optLong("trackId", i.toLong())}",
                                    title = trackName,
                                    subtitle = "$artistName • Предпрослушивание",
                                    url = previewUrl,
                                    sourceType = "PREVIEW",
                                    isLiveStream = false
                                )
                            )
                        }
                    }
                }
            }
        }

        if (results.isNotEmpty()) {
            Result.success(results.distinctBy { it.url })
        } else {
            Result.failure(IllegalStateException("Каталог недоступен или нет сети. Будет использован резервный трек."))
        }
    }
}
