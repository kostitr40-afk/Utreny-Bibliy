package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.seed.DailyDevotionalSeed
import com.example.data.seed.EthiopianCanonCatalog
import com.example.data.seed.SeedScriptureData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [
        BibleTranslationEntity::class,
        BibleBookEntity::class,
        BibleVerseEntity::class,
        BibleVerseFtsEntity::class,
        BookmarkEntity::class,
        ReadingHistoryEntity::class,
        DailyPromiseEntity::class,
        GoldenVerseEntity::class,
        PersonalNoteEntity::class,
        AlarmScheduleEntity::class,
        MorningCheckInEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MorningBibleDatabase : RoomDatabase() {

    abstract fun bibleDao(): BibleDao

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val dao = bibleDao()

        if (dao.getTranslationById(SeedScriptureData.RU_TRANSLATION_ID) == null) {
            val ruVerses = SeedScriptureData.buildRussianVerses()
            dao.replaceTranslationContent(
                translation = BibleTranslationEntity(
                    id = SeedScriptureData.RU_TRANSLATION_ID,
                    name = "Эфиопский канон (Русский, базовый пакет)",
                    language = "ru",
                    shortCode = "ETH-RU",
                    sourceFormat = "BUILT-IN",
                    bookCount = EthiopianCanonCatalog.allBooks.size,
                    verseCount = ruVerses.size,
                    isActive = true,
                    importedAt = System.currentTimeMillis()
                ),
                books = EthiopianCanonCatalog.toEntities(SeedScriptureData.RU_TRANSLATION_ID),
                verses = ruVerses
            )
        }

        if (dao.getTranslationById(SeedScriptureData.EN_TRANSLATION_ID) == null) {
            val enVerses = SeedScriptureData.buildEnglishVerses()
            dao.replaceTranslationContent(
                translation = BibleTranslationEntity(
                    id = SeedScriptureData.EN_TRANSLATION_ID,
                    name = "Ethiopian Canon (English Starter Pack)",
                    language = "en",
                    shortCode = "ETH-EN",
                    sourceFormat = "BUILT-IN",
                    bookCount = EthiopianCanonCatalog.allBooks.size,
                    verseCount = enVerses.size,
                    isActive = false,
                    importedAt = System.currentTimeMillis() + 1L
                ),
                books = EthiopianCanonCatalog.toEntities(SeedScriptureData.EN_TRANSLATION_ID),
                verses = enVerses
            )
        }

        if (dao.getPromiseCount() < 366) {
            dao.insertPromises(DailyDevotionalSeed.buildAll366Promises())
        }

        if (dao.getGoldenVerseCount() < 366) {
            dao.insertGoldenVerses(DailyDevotionalSeed.buildAll366GoldenVerses())
        }

        if (dao.getAlarmCount() == 0) {
            dao.insertAlarm(
                AlarmScheduleEntity(
                    label = "Утренняя молитва",
                    hour = 6,
                    minute = 30,
                    daysMask = 0b0111111, // Mon-Sat
                    enabled = false,
                    fadeInSeconds = 45,
                    autoOpenBible = true,
                    autoStartMusic = true
                )
            )
        }
    }

    companion object {
        val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `morning_check_ins` (
                        `dateKey` TEXT NOT NULL,
                        `completedAt` INTEGER NOT NULL,
                        `readReference` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        PRIMARY KEY(`dateKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: MorningBibleDatabase? = null

        fun getInstance(context: Context): MorningBibleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MorningBibleDatabase::class.java,
                    "morning_bible_ethiopian.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
