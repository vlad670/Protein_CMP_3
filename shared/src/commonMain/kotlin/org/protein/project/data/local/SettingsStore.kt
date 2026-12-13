package org.protein.project.data.local

import org.protein.project.store.KeyValueStore

class SettingsStore(private val store: KeyValueStore) {

    fun isDarkTheme(): Boolean = store.getString(KEY_DARK_THEME)?.toBooleanStrictOrNull() ?: false

    fun setDarkTheme(enabled: Boolean) {
        store.putString(KEY_DARK_THEME, enabled.toString())
    }

    fun getLanguage(): String {
        val saved = store.getString(KEY_LANGUAGE)
        return if (saved == "en" || saved == "ru") saved else "ru"
    }

    fun setLanguage(language: String) {
        store.putString(KEY_LANGUAGE, language)
    }

    private companion object {
        const val KEY_DARK_THEME = "theme_dark"
        const val KEY_LANGUAGE = "language"
    }
}
