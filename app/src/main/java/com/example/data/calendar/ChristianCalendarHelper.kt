package com.example.data.calendar

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ChristianFeastInfo(
    val title: String,
    val subtitle: String,
    val isMajorFeast: Boolean = false
)

data class DayStreakCell(
    val dateKey: String,
    val dayLabel: String,
    val dayOfMonth: Int,
    val isToday: Boolean,
    val isCompleted: Boolean,
    val feast: ChristianFeastInfo? = null
)

/**
 * Computes Christian/Orthodox fixed & movable liturgical highlights (including Easter via Meeus-Julian
 * / Orthodox algorithm) and builds streak/calendar metrics for the morning prayer tracker.
 */
object ChristianCalendarHelper {

    private val dateKeyFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(nowMillis: Long = System.currentTimeMillis()): String =
        dateKeyFormat.format(Date(nowMillis))

    fun formatRussianDate(dateKey: String): String = runCatching {
        val d = dateKeyFormat.parse(dateKey) ?: return dateKey
        SimpleDateFormat("d MMMM", Locale.forLanguageTag("ru")).format(d)
    }.getOrDefault(dateKey)

    fun calculateCurrentStreak(completedKeys: Set<String>, nowMillis: Long = System.currentTimeMillis()): Int {
        if (completedKeys.isEmpty()) return 0
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val today = dateKeyFormat.format(cal.time)
        // Allow active streak if user completed today OR yesterday
        if (today !in completedKeys) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterday = dateKeyFormat.format(cal.time)
            if (yesterday !in completedKeys) return 0
        }
        var streak = 0
        while (dateKeyFormat.format(cal.time) in completedKeys) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun calculateBestStreak(completedKeys: Set<String>): Int {
        if (completedKeys.isEmpty()) return 0
        val sorted = completedKeys.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            val prev = runCatching { dateKeyFormat.parse(sorted[i - 1])?.time }.getOrNull() ?: continue
            val curr = runCatching { dateKeyFormat.parse(sorted[i])?.time }.getOrNull() ?: continue
            val diffDays = Math.round((curr - prev) / 86_400_000.0).toInt()
            if (diffDays == 1) {
                current++
                if (current > best) best = current
            } else if (diffDays > 1) {
                current = 1
            }
        }
        return best
    }

    fun buildLast7Days(completedKeys: Set<String>, nowMillis: Long = System.currentTimeMillis()): List<DayStreakCell> {
        val todayK = todayKey(nowMillis)
        val dayShortNames = mapOf(
            Calendar.MONDAY to "Пн",
            Calendar.TUESDAY to "Вт",
            Calendar.WEDNESDAY to "Ср",
            Calendar.THURSDAY to "Чт",
            Calendar.FRIDAY to "Пт",
            Calendar.SATURDAY to "Сб",
            Calendar.SUNDAY to "Вс"
        )
        return (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val key = dateKeyFormat.format(cal.time)
            DayStreakCell(
                dateKey = key,
                dayLabel = dayShortNames[cal.get(Calendar.DAY_OF_WEEK)] ?: "",
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                isToday = key == todayK,
                isCompleted = key in completedKeys,
                feast = getFeastForDate(cal)
            )
        }
    }

    fun buildMonthCells(
        year: Int,
        monthZeroBased: Int,
        completedKeys: Set<String>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<DayStreakCell?> {
        val todayK = todayKey(nowMillis)
        val first = Calendar.getInstance().apply {
            set(year, monthZeroBased, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val firstDayWeek = first.get(Calendar.DAY_OF_WEEK)
        // Monday-first offset: Mon=0 .. Sun=6
        val leadingBlanks = (firstDayWeek + 5) % 7
        val daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH)

        val cells = mutableListOf<DayStreakCell?>()
        repeat(leadingBlanks) { cells.add(null) }
        for (day in 1..daysInMonth) {
            val cal = Calendar.getInstance().apply {
                set(year, monthZeroBased, day, 12, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val key = dateKeyFormat.format(cal.time)
            cells.add(
                DayStreakCell(
                    dateKey = key,
                    dayLabel = "",
                    dayOfMonth = day,
                    isToday = key == todayK,
                    isCompleted = key in completedKeys,
                    feast = getFeastForDate(cal)
                )
            )
        }
        return cells
    }

    fun getTodayFeast(nowMillis: Long = System.currentTimeMillis()): ChristianFeastInfo {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return getFeastForDate(cal) ?: when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> ChristianFeastInfo("Воскресный день", "День Воскресения Христова", true)
            Calendar.WEDNESDAY -> ChristianFeastInfo("Среда", "Традиционный день молитвы и воздержания", false)
            Calendar.FRIDAY -> ChristianFeastInfo("Пятница", "День памяти Крестной жертвы Христа", false)
            else -> ChristianFeastInfo("Утреннее правило", "Время тишины, слова и благодарности", false)
        }
    }

    fun getFeastForDate(cal: Calendar): ChristianFeastInfo? {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1 // 1..12
        val day = cal.get(Calendar.DAY_OF_MONTH)

        // Major fixed Orthodox/Christian feasts
        val fixed = when (month to day) {
            1 to 7 -> ChristianFeastInfo("Рождество Христово", "Великий праздник воплощения Спасителя", true)
            1 to 19 -> ChristianFeastInfo("Крещение Господне", "Богоявление — обновление духа", true)
            2 to 15 -> ChristianFeastInfo("Сретение Господне", "Встреча с праведным Симеоном", true)
            4 to 7 -> ChristianFeastInfo("Благовещение", "Благая весть Пресвятой Богородице", true)
            8 to 19 -> ChristianFeastInfo("Преображение Господне", "Фаворский свет и обновление сердца", true)
            8 to 28 -> ChristianFeastInfo("Успение Богородицы", "Праздник надежды и мира", true)
            9 to 21 -> ChristianFeastInfo("Рождество Богородицы", "Начало спасительного пути", true)
            9 to 27 -> ChristianFeastInfo("Воздвижение Креста", "День прославления Креста Господня", true)
            10 to 14 -> ChristianFeastInfo("Покров Богородицы", "Молитва о мире и защите", false)
            12 to 4 -> ChristianFeastInfo("Введение во храм", "Посвящение жизни Богу", true)
            12 to 25 -> ChristianFeastInfo("Рождество (зап. кал.)", "Светлый праздник Рождества", false)
            else -> null
        }
        if (fixed != null) return fixed

        // Movable Orthodox Easter & related feasts
        val easter = computeOrthodoxEaster(year)
        val easterDayOfYear = easter.get(Calendar.DAY_OF_YEAR)
        val currYearMatches = easter.get(Calendar.YEAR) == year
        if (currYearMatches) {
            val diff = cal.get(Calendar.DAY_OF_YEAR) - easterDayOfYear
            return when (diff) {
                -48 -> ChristianFeastInfo("Начало Великого поста", "Чистый понедельник — путь к Пасхе", false)
                -7 -> ChristianFeastInfo("Вербное воскресенье", "Вход Господень в Иерусалим", true)
                -2 -> ChristianFeastInfo("Страстная пятница", "День Крестной жертвы Христа", true)
                0 -> ChristianFeastInfo("Светлая Пасха", "Христос Воскресе! Праздник праздников", true)
                39 -> ChristianFeastInfo("Вознесение Господне", "Слава Воскресшего Спасителя", true)
                49 -> ChristianFeastInfo("День Святой Троицы", "Пятидесятница — сошествие Святого Духа", true)
                else -> null
            }
        }
        return null
    }

    /**
     * Meeus's Julian algorithm converted to Gregorian calendar for Orthodox Pascha.
     */
    private fun computeOrthodoxEaster(year: Int): Calendar {
        val a = year % 4
        val b = year % 7
        val c = year % 19
        val d = (19 * c + 15) % 30
        val e = (2 * a + 4 * b - d + 34) % 7
        val month = (d + e + 114) / 31
        val day = ((d + e + 114) % 31) + 1
        // Julian -> Gregorian offset (+13 days for 1900-2099)
        val julianOffset = if (year >= 2100) 14 else 13
        return Calendar.getInstance().apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, julianOffset)
        }
    }
}
