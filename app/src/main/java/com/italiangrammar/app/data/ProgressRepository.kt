package com.italiangrammar.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.logic.SrsCard
import com.italiangrammar.app.logic.SrsItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** DataStore file name – NEVER change. */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "grammatica_progress")

/** All persisted keys. NEVER rename or reuse a key – only add new ones (see KEYS.md). */
object Keys {
    val XP = intPreferencesKey("xp_total")
    val STREAK = intPreferencesKey("streak_count")
    val STREAK_BEST = intPreferencesKey("streak_best")
    val STREAK_LAST_DAY = stringPreferencesKey("streak_last_day")
    val MANUAL_UNLOCKS = stringSetPreferencesKey("manual_unlocks")
    val RULES_SEEN = stringSetPreferencesKey("rules_seen")
    val SRS_CARDS = stringSetPreferencesKey("srs_cards")
    val BLITZ_BEST = intPreferencesKey("blitz_best")
    val COMBO_BEST = intPreferencesKey("combo_best")
    /** v1.2 – course spaced repetition: StringSet of "<itemId>|<box>|<due>|<lapses>". */
    val COURSE_SRS = stringSetPreferencesKey("course_srs")
    /** v1.2 – step layout version of the course (1 = missing = v1.1 layout, 2 = v1.2 chunks). */
    val COURSE_LAYOUT = intPreferencesKey("course_layout")
    const val STEPS_PASSED_PREFIX = "steps_passed_"   // + chapterId -> Int
    const val BEST_STARS_PREFIX = "best_stars_"       // + stepId    -> Int
    fun stepsPassed(chapterId: String) = intPreferencesKey(STEPS_PASSED_PREFIX + chapterId)
    fun bestStars(stepId: String) = intPreferencesKey(BEST_STARS_PREFIX + stepId)
}

class ProgressRepository(private val context: Context) {

    val state: Flow<ProgressState> = context.dataStore.data.map(::read)

    suspend fun update(transform: (ProgressState) -> ProgressState) {
        context.dataStore.edit { prefs ->
            val before = read(prefs)
            write(prefs, transform(before))
        }
    }

    /** Test support: removes every key (the DataStore instance is shared between Robolectric tests). */
    internal suspend fun wipe() { context.dataStore.edit { it.clear() } }

    private fun read(p: Preferences): ProgressState {
        val steps = mutableMapOf<String, Int>()
        val stars = mutableMapOf<String, Int>()
        p.asMap().forEach { (k, v) ->
            when {
                k.name.startsWith(Keys.STEPS_PASSED_PREFIX) && v is Int -> steps[k.name.removePrefix(Keys.STEPS_PASSED_PREFIX)] = v
                k.name.startsWith(Keys.BEST_STARS_PREFIX) && v is Int -> stars[k.name.removePrefix(Keys.BEST_STARS_PREFIX)] = v
            }
        }
        return ProgressState(
            xp = p[Keys.XP] ?: 0,
            streak = p[Keys.STREAK] ?: 0,
            streakBest = p[Keys.STREAK_BEST] ?: 0,
            lastActiveDay = p[Keys.STREAK_LAST_DAY]?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            stepsPassed = steps,
            bestStars = stars,
            manualUnlocks = p[Keys.MANUAL_UNLOCKS] ?: emptySet(),
            rulesSeen = p[Keys.RULES_SEEN] ?: emptySet(),
            srs = (p[Keys.SRS_CARDS] ?: emptySet()).mapNotNull(SrsCard::parse).associateBy { it.id },
            blitzBest = p[Keys.BLITZ_BEST] ?: 0,
            comboBest = p[Keys.COMBO_BEST] ?: 0,
            courseSrs = (p[Keys.COURSE_SRS] ?: emptySet()).mapNotNull(SrsItem::parse).associateBy { it.id },
            layout = p[Keys.COURSE_LAYOUT] ?: 0,
        )
    }

    private fun write(p: MutablePreferences, s: ProgressState) {
        p[Keys.XP] = s.xp
        p[Keys.STREAK] = s.streak
        p[Keys.STREAK_BEST] = s.streakBest
        s.lastActiveDay?.let { p[Keys.STREAK_LAST_DAY] = it.toString() }
        p[Keys.MANUAL_UNLOCKS] = s.manualUnlocks
        p[Keys.RULES_SEEN] = s.rulesSeen
        p[Keys.SRS_CARDS] = s.srs.values.map { it.serialize() }.toSet()
        p[Keys.BLITZ_BEST] = s.blitzBest
        p[Keys.COMBO_BEST] = s.comboBest
        p[Keys.COURSE_SRS] = s.courseSrs.values.map { it.serialize() }.toSet()
        if (s.layout > 0) p[Keys.COURSE_LAYOUT] = s.layout
        // Never delete per-chapter keys, only (over)write known ones.
        s.stepsPassed.forEach { (id, n) -> p[Keys.stepsPassed(id)] = n }
        s.bestStars.forEach { (id, n) -> p[Keys.bestStars(id)] = n }
    }
}
