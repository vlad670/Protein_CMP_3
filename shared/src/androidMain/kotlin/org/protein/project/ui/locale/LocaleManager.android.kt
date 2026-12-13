package org.protein.project.ui.locale

import android.os.LocaleList
import java.util.Locale

actual fun setAppLocale(language: String) {
    val locale = Locale.forLanguageTag(language)
    Locale.setDefault(locale)
    LocaleList.setDefault(LocaleList(locale))
}
