@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package org.protein.project.ui.locale

actual fun setAppLocale(language: String) {
    overrideNavigatorLanguage(language)
}

private fun overrideNavigatorLanguage(lang: String) {
    js(
        """{
        window.__appLocale = lang;
        Object.defineProperty(window.navigator, 'language', {
            get: function() { return window.__appLocale; },
            configurable: true
        });
        Object.defineProperty(window.navigator, 'languages', {
            get: function() { return [window.__appLocale]; },
            configurable: true
        });
        }"""
    )
}
