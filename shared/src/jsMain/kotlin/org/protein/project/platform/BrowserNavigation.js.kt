package org.protein.project.platform

import kotlinx.browser.window
import org.w3c.dom.events.Event

private const val HASH_PREFIX = "#/protein/"

actual fun readInitialAccessionFromUrl(): String? {
    val hash = window.location.hash
    if (!hash.startsWith(HASH_PREFIX)) return null
    val raw = hash.removePrefix(HASH_PREFIX).trim()
    return if (raw.isEmpty()) null else decodeUriPart(raw)
}

actual fun syncBrowserUrl(accession: String?) {
    val targetHash = if (accession.isNullOrBlank()) "" else "$HASH_PREFIX${encodeUriPart(accession)}"
    val currentHash = window.location.hash
    if (targetHash.isEmpty()) {
        if (currentHash.isNotEmpty()) {
            window.history.pushState(null, "", window.location.pathname + window.location.search)
        }
    } else if (currentHash != targetHash) {
        window.history.pushState(null, "", targetHash)
    }
}

actual fun observeBrowserUrlAccession(onAccessionChanged: (String?) -> Unit): () -> Unit {
    val listener: (Event) -> Unit = {
        onAccessionChanged(readInitialAccessionFromUrl())
    }
    window.addEventListener("popstate", listener)
    window.addEventListener("hashchange", listener)
    return {
        window.removeEventListener("popstate", listener)
        window.removeEventListener("hashchange", listener)
    }
}

private fun encodeUriPart(value: String): String = js("encodeURIComponent(value)").unsafeCast<String>()

private fun decodeUriPart(value: String): String = try {
    js("decodeURIComponent(value)").unsafeCast<String>()
} catch (_: Throwable) {
    value
}
