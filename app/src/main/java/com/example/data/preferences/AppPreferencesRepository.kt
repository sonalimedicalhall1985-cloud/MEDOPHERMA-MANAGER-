package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppLanguage
import com.example.domain.PosLayoutTheme
import com.example.domain.ThermalPaperWidth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sonaliDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sonali_medical_prefs",
)

data class UserAppPreferences(
    val isDarkTheme: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val layoutTheme: PosLayoutTheme = PosLayoutTheme.COMPACT_LIST,
    val thermalPaperWidth: ThermalPaperWidth = ThermalPaperWidth.MM_80,
    val privacyAccepted: Boolean = false,
    val remindersEnabled: Boolean = true,
    val setupGuideDismissed: Boolean = false,
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val LANGUAGE = stringPreferencesKey("app_language")
        val POS_LAYOUT_THEME = stringPreferencesKey("pos_layout_theme")
        val THERMAL_PAPER_WIDTH = stringPreferencesKey("thermal_paper_width")
        val PRIVACY_ACCEPTED = booleanPreferencesKey("privacy_accepted")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val SETUP_GUIDE_DISMISSED = booleanPreferencesKey("setup_guide_dismissed")
    }

    val preferencesFlow: Flow<UserAppPreferences> = context.sonaliDataStore.data.map { prefs ->
        val langName = prefs[Keys.LANGUAGE] ?: AppLanguage.EN.name
        val language = runCatching { AppLanguage.valueOf(langName) }.getOrDefault(AppLanguage.EN)
        val layoutName = prefs[Keys.POS_LAYOUT_THEME] ?: PosLayoutTheme.COMPACT_LIST.name
        val layoutTheme = runCatching { PosLayoutTheme.valueOf(layoutName) }
            .getOrDefault(PosLayoutTheme.COMPACT_LIST)
        val paperWidthName = prefs[Keys.THERMAL_PAPER_WIDTH] ?: ThermalPaperWidth.MM_80.name
        val thermalPaperWidth = runCatching { ThermalPaperWidth.valueOf(paperWidthName) }
            .getOrDefault(ThermalPaperWidth.MM_80)
        UserAppPreferences(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: false,
            language = language,
            layoutTheme = layoutTheme,
            thermalPaperWidth = thermalPaperWidth,
            privacyAccepted = prefs[Keys.PRIVACY_ACCEPTED] ?: false,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            setupGuideDismissed = prefs[Keys.SETUP_GUIDE_DISMISSED] ?: false,
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.sonaliDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = enabled
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.sonaliDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.name
        }
    }

    suspend fun setLayoutTheme(theme: PosLayoutTheme) {
        context.sonaliDataStore.edit { prefs ->
            prefs[Keys.POS_LAYOUT_THEME] = theme.name
        }
    }

    suspend fun setThermalPaperWidth(width: ThermalPaperWidth) {
        context.sonaliDataStore.edit { prefs ->
            prefs[Keys.THERMAL_PAPER_WIDTH] = width.name
        }
    }

    suspend fun setPrivacyAccepted(accepted: Boolean) {
        context.sonaliDataStore.edit { prefs ->
            prefs[Keys.PRIVACY_ACCEPTED] = accepted
        }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.sonaliDataStore.edit { prefs ->
            prefs[Keys.REMINDERS_ENABLED] = enabled
        }
    }

    suspend fun setSetupGuideDismissed(dismissed: Boolean) {
        context.sonaliDataStore.edit { prefs ->
            prefs[Keys.SETUP_GUIDE_DISMISSED] = dismissed
        }
    }

    suspend fun resetForTests() {
        context.sonaliDataStore.edit { it.clear() }
    }
}
