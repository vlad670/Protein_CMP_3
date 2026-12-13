package org.protein.project.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.protein.project.data.local.SettingsStore
import org.protein.project.ui.locale.setAppLocale

var isDarkTheme by mutableStateOf(false)
    private set

var currentLanguage by mutableStateOf("ru")
    private set

private var boundSettingsStore: SettingsStore? = null
private var settingsInitialized = false

fun initAppSettings(store: SettingsStore) {
    boundSettingsStore = store
    if (settingsInitialized) return
    settingsInitialized = true
    isDarkTheme = store.isDarkTheme()
    val savedLang = store.getLanguage()
    setAppLocale(savedLang)
    currentLanguage = savedLang
}

fun toggleTheme() {
    val next = !isDarkTheme
    isDarkTheme = next
    boundSettingsStore?.setDarkTheme(next)
}

fun toggleLanguage() {
    val next = if (currentLanguage == "ru") "en" else "ru"
    setAppLocale(next)
    currentLanguage = next
    boundSettingsStore?.setLanguage(next)
}
