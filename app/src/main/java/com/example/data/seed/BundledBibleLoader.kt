package com.example.data.seed

import android.content.Context
import com.example.data.db.BibleDao
import com.example.data.db.BibleTranslationEntity
import com.example.data.db.BibleVerseEntity
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

/**
 * Low-memory streaming loader for gzipped TSV Bibles bundled in app assets.
 * Format: `bookNumber\tchapter\tverse\ttext\n` (UTF-8).
 * Inserts rows in small batches so even older Android 7.0 devices with 1–2 GB RAM
 * finish seeding smoothly without memory spikes.
 */
object BundledBibleLoader {

    const val UK_TRANSLATION_ID = "uk_ohienko_full"
    const val RU_ASSET_NAME = "bible_ru_full.tsv.gz"
    const val UK_ASSET_NAME = "bible_uk_full.tsv.gz"

    private const val BATCH_SIZE = 1000

    fun assetExists(context: Context, assetName: String): Boolean {
        return runCatching {
            context.assets.list("")?.contains(assetName) == true
        }.getOrDefault(false)
    }

    suspend fun loadIntoDatabase(
        context: Context,
        dao: BibleDao,
        translation: BibleTranslationEntity,
        assetName: String,
        extraVerses: List<BibleVerseEntity> = emptyList(),
        onProgress: ((loadedCount: Int) -> Unit)? = null
    ): Int {
        val books = EthiopianCanonCatalog.toEntities(translation.id)
        dao.resetTranslationShell(translation.copy(bookCount = books.size, verseCount = 0), books)

        val batch = ArrayList<BibleVerseEntity>(BATCH_SIZE)
        var totalCount = 0
        val loadedBooks = HashSet<Int>()

        context.assets.open(assetName).use { rawStream ->
            GZIPInputStream(rawStream).use { gzipStream ->
                BufferedReader(InputStreamReader(gzipStream, Charsets.UTF_8), 16 * 1024).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        val firstTab = line.indexOf('\t')
                        val secondTab = if (firstTab > 0) line.indexOf('\t', firstTab + 1) else -1
                        val thirdTab = if (secondTab > 0) line.indexOf('\t', secondTab + 1) else -1
                        if (firstTab > 0 && secondTab > firstTab && thirdTab > secondTab) {
                            val bookNumber = line.substring(0, firstTab).toIntOrNull()
                            val chapter = line.substring(firstTab + 1, secondTab).toIntOrNull()
                            val verse = line.substring(secondTab + 1, thirdTab).toIntOrNull()
                            val text = line.substring(thirdTab + 1).trim()
                            if (bookNumber != null && chapter != null && verse != null && text.isNotEmpty()) {
                                loadedBooks.add(bookNumber)
                                batch.add(
                                    BibleVerseEntity(
                                        translationId = translation.id,
                                        bookNumber = bookNumber,
                                        chapter = chapter,
                                        verse = verse,
                                        text = text
                                    )
                                )
                                if (batch.size >= BATCH_SIZE) {
                                    dao.insertVerses(batch)
                                    totalCount += batch.size
                                    batch.clear()
                                    onProgress?.invoke(totalCount)
                                }
                            }
                        }
                        line = reader.readLine()
                    }
                }
            }
        }

        if (extraVerses.isNotEmpty()) {
            extraVerses.forEach { ev ->
                if (ev.bookNumber !in loadedBooks) {
                    batch.add(ev.copy(id = 0, translationId = translation.id))
                    if (batch.size >= BATCH_SIZE) {
                        dao.insertVerses(batch)
                        totalCount += batch.size
                        batch.clear()
                    }
                }
            }
        }

        if (batch.isNotEmpty()) {
            dao.insertVerses(batch)
            totalCount += batch.size
            batch.clear()
        }

        dao.updateTranslationStats(translation.id, books.size, totalCount)
        onProgress?.invoke(totalCount)
        return totalCount
    }
}
