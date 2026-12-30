package com.example.i18n

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val phase1Supported: Boolean
) {
    HI("hi", "हिन्दी", "Hindi", true),
    EN("en", "English", "English", true),
    PA("pa", "ਪੰਜਾਬੀ", "Punjabi", false),
    MR("mr", "मराठी", "Marathi", false),
    GU("gu", "ગુજરાતી", "Gujarati", false),
    BN("bn", "বাংলা", "Bengali", false),
    TE("te", "తెలుగు", "Telugu", false),
    TA("ta", "தமிழ்", "Tamil", false),
    KN("kn", "ಕನ್ನಡ", "Kannada", false),
    ML("ml", "മലയാളം", "Malayalam", false),
    OR("or", "ଓଡ଼ିଆ", "Odia", false),
    AS("as", "অসমীয়া", "Assamese", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: HI
    }
}

/**
 * Simple translation-ready helper: Hindi-first when Hindi (or regional fallback in Phase 1) is selected,
 * English when English is chosen. Structured to accept full resource bundles for all 12 Indian languages.
 */
fun tr(lang: AppLanguage, hi: String, en: String): String =
    if (lang == AppLanguage.EN) en else hi

private val Context.kisanDataStore: DataStore<Preferences> by preferencesDataStore(name = "kisan_mitra_prefs")

class LanguagePreferences(private val context: Context) {
    private val keyLang = stringPreferencesKey("preferred_language")
    private val keySavedSchemes = stringSetPreferencesKey("saved_scheme_ids")

    val languageFlow: Flow<AppLanguage> = context.kisanDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLang])
    }

    val savedSchemeIdsFlow: Flow<Set<String>> = context.kisanDataStore.data.map { prefs ->
        prefs[keySavedSchemes].orEmpty()
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.kisanDataStore.edit { prefs ->
            prefs[keyLang] = language.code
        }
    }

    suspend fun toggleSavedScheme(schemeId: String): Boolean {
        var nowSaved = false
        context.kisanDataStore.edit { prefs ->
            val current = prefs[keySavedSchemes].orEmpty().toMutableSet()
            if (current.contains(schemeId)) {
                current.remove(schemeId)
                nowSaved = false
            } else {
                current.add(schemeId)
                nowSaved = true
            }
            prefs[keySavedSchemes] = current
        }
        return nowSaved
    }
}
