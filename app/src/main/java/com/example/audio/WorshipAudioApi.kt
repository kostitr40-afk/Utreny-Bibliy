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
            id = "preset_drone",
            title = "Тихий инструментальный эмбиент",
            subtitle = "SomaFM • Спокойный фон для молитвы",
            url = "https://ice1.somafm.com/dronezone-128-mp3",
            sourceType = "RADIO",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_deep",
            title = "Рассветное размышление (Instrumental)",
            subtitle = "SomaFM • Мягкий атмосферный поток",
            url = "https://ice1.somafm.com/deepspaceone-128-mp3",
            sourceType = "RADIO",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_ancient",
            title = "Классический хор и орган",
            subtitle = "SomaFM • Спокойное звучание",
            url = "https://ice1.somafm.com/suburbsofgoa-128-mp3",
            sourceType = "RADIO",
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
            WorshipVocalMode.INSTRUMENTAL -> "instrumental"
            WorshipVocalMode.VOCAL -> "worship song"
            WorshipVocalMode.ANY -> ""
        }
        val queryBase = listOf(keywords.trim(), style.trim(), vocalTerm)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { "christian worship" }

        // 1. Try Radio Browser live Christian/worship stations
        runCatching {
            val tag = if (vocalMode == WorshipVocalMode.INSTRUMENTAL) "ambient" else "christian"
            val encTag = URLEncoder.encode(tag, "UTF-8")
            val radioUrl =
                "https://de1.api.radio-browser.info/json/stations/bytag/$encTag?limit=10&hidebroken=true&order=votes&reverse=true"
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
                                    ).joinToString(" • ").ifBlank { "Интернет-радио" },
                                    url = streamUrl,
                                    sourceType = "RADIO",
                                    isLiveStream = true
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. Try iTunes Search API for worship/ambient previews matching user keywords & language
        runCatching {
            val langSuffix = if (language == "ru") " прославление" else ""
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
