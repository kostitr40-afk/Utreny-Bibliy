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
            subtitle = "RU • Православное радио: тихая музыка и слово",
            url = "https://radiovera.hostingradio.ru:8007/radiovera_128",
            sourceType = "РАДИО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_svitle_uk",
            title = "Світле Радіо «Еммануїл»",
            subtitle = "UK • Християнське радіо: мир, музика і Слово",
            url = "https://online.svitle.org/hls/svitle/default.m3u8",
            sourceType = "РАДІО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radiom_uk",
            title = "Радіо М",
            subtitle = "UK • Християнське радіо для всієї родини",
            url = "https://live.radiom.ua/stream_mp3",
            sourceType = "РАДІО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radonezh",
            title = "Радио «Радонеж»",
            subtitle = "RU • Духовные беседы и песнопения",
            url = "http://icecast.radonezh.cdnvideo.ru:8000/rad",
            sourceType = "РАДИО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_grad_petrov",
            title = "Радио «Град Петров»",
            subtitle = "RU • Христианское радио • Санкт-Петербург",
            url = "https://stream.grad-petrov.ru:8094/aac",
            sourceType = "РАДИО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radiomv_worship",
            title = "RadioMV — Прославление",
            subtitle = "RU • Христианская музыка и поклонение",
            url = "https://ice.radiomv.co:8440/russian.mp3",
            sourceType = "ХВАЛА",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_svitanok_uk",
            title = "Радіо Світанок",
            subtitle = "UK • Ранкова християнська музика",
            url = "https://online.radiosvitanok.org.ua/live",
            sourceType = "РАДІО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_hope_uk",
            title = "Голос Надії",
            subtitle = "UK/RU • Християнське радіо",
            url = "http://stream.hope.ua:7777/golos/128",
            sourceType = "РАДІО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_blagodat_uk",
            title = "Канал Благодаті (РКБ)",
            subtitle = "UK • Християнські пісні та слово",
            url = "https://a5.asurahosting.com:9340/radio.mp3",
            sourceType = "ХВАЛА",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_golos_mira",
            title = "Голос Мира",
            subtitle = "RU/UK • Христианское радио",
            url = "https://sv5.golosmira.com/radio/8020/rgm.mp3",
            sourceType = "РАДИО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radiomv_nt",
            title = "RadioMV — Новый Завет",
            subtitle = "RU • Аудиочтение Нового Завета 24/7",
            url = "https://ice.radiomv.co:8440/russian_new_testament.mp3",
            sourceType = "СЛОВО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_segenswelle_ru",
            title = "Библия онлайн (RU)",
            subtitle = "RU • Непрерывное чтение Писания",
            url = "http://segenswelle.de:8000/bibellesung-ru",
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

        // 1. Query Radio Browser prioritizing Russian and Ukrainian Christian / Orthodox stations
        val langFilters = when (language.lowercase()) {
            "uk" -> listOf("ukrainian", "russian")
            "ru" -> listOf("russian", "ukrainian")
            else -> listOf("russian", "ukrainian", "")
        }
        val radioTags = when {
            style.equals("choir", ignoreCase = true) -> listOf("orthodox", "christian")
            language == "ru" || language == "uk" -> listOf("christian", "orthodox", "worship", "gospel")
            vocalMode == WorshipVocalMode.INSTRUMENTAL -> listOf("worship", "christian")
            else -> listOf("worship", "christian", "gospel")
        }
        for (langFilter in langFilters) {
            for (tag in radioTags) {
                runCatching {
                    val encTag = URLEncoder.encode(tag, "UTF-8")
                    val langParam = if (langFilter.isNotBlank()) "&language=${URLEncoder.encode(langFilter, "UTF-8")}" else ""
                    val radioUrl =
                        "https://de1.api.radio-browser.info/json/stations/search?tag=$encTag$langParam&limit=8&hidebroken=true&order=votes&reverse=true"
                    val req = Request.Builder()
                        .url(radioUrl)
                        .header("User-Agent", "MorningBibleAndroid/1.4")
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
                                val stLang = st.optString("language", "").trim()
                                val tags = st.optString("tags", "").take(38)
                                if (streamUrl.startsWith("http") && name.isNotBlank()) {
                                    results.add(
                                        WorshipTrackItem(
                                            id = "radio_${st.optString("stationuuid", i.toString())}",
                                            title = name,
                                            subtitle = listOfNotNull(
                                                stLang.uppercase().takeIf { it.isNotBlank() },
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
                if (results.size >= 14) break
            }
            if (results.size >= 14) break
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
                                    subtitle = "$artistName • Отрывок 30 сек",
                                    url = previewUrl,
                                    sourceType = "ПЕСНЯ",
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
            Result.failure(IllegalStateException("Не удалось найти треки. Проверьте интернет или включите тихий фон."))
        }
    }
}
