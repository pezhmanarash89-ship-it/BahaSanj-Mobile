package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.analytics.MovingAverageWindow
import com.example.domain.analytics.TimeRangeFilter
import com.example.ui.localization.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.priceTrackDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pricetrack_prefs"
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.PERSIAN,
    val usePersianDigits: Boolean = true,
    val defaultMaWindow: MovingAverageWindow = MovingAverageWindow.MA_30,
    val defaultTimeRange: TimeRangeFilter = TimeRangeFilter.SIX_MONTHS,
    val displayName: String = ""
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val USE_PERSIAN_DIGITS = booleanPreferencesKey("use_persian_digits")
        val DEFAULT_MA_WINDOW = stringPreferencesKey("default_ma_window")
        val DEFAULT_TIME_RANGE = stringPreferencesKey("default_time_range")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
    }

    private fun resolveInitialLanguage(): AppLanguage {
        val sysLang = Locale.getDefault().language
        return if (sysLang.equals("en", ignoreCase = true)) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.PERSIAN
        }
    }

    val preferences: Flow<UserPreferences> = context.priceTrackDataStore.data.map { prefs ->
        val language = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE]) ?: resolveInitialLanguage()
        val defaultDigits = language == AppLanguage.PERSIAN
        val maName = prefs[Keys.DEFAULT_MA_WINDOW]
        val rangeName = prefs[Keys.DEFAULT_TIME_RANGE]
        val storedName = prefs[Keys.DISPLAY_NAME].orEmpty()
        val sanitizedName = if (storedName == "کاربر PriceTrack") "" else storedName

        UserPreferences(
            language = language,
            usePersianDigits = prefs[Keys.USE_PERSIAN_DIGITS] ?: defaultDigits,
            defaultMaWindow = MovingAverageWindow.entries.firstOrNull { it.name == maName }
                ?: MovingAverageWindow.MA_30,
            defaultTimeRange = TimeRangeFilter.entries.firstOrNull { it.name == rangeName }
                ?: TimeRangeFilter.SIX_MONTHS,
            displayName = sanitizedName
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.priceTrackDataStore.edit {
            it[Keys.APP_LANGUAGE] = language.code
            it[Keys.USE_PERSIAN_DIGITS] = (language == AppLanguage.PERSIAN)
        }
    }

    suspend fun setUsePersianDigits(enabled: Boolean) {
        context.priceTrackDataStore.edit { it[Keys.USE_PERSIAN_DIGITS] = enabled }
    }

    suspend fun setDefaultMaWindow(window: MovingAverageWindow) {
        context.priceTrackDataStore.edit { it[Keys.DEFAULT_MA_WINDOW] = window.name }
    }

    suspend fun setDefaultTimeRange(range: TimeRangeFilter) {
        context.priceTrackDataStore.edit { it[Keys.DEFAULT_TIME_RANGE] = range.name }
    }

    suspend fun setDisplayName(name: String) {
        context.priceTrackDataStore.edit { it[Keys.DISPLAY_NAME] = name.trim() }
    }
}
