@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package org.protein.project.platform

private const val HASH_PREFIX = "#/protein/"

actual fun readInitialAccessionFromUrl(): String? {
    val hash = getLocationHash()
    if (!hash.startsWith(HASH_PREFIX)) return null
    val raw = hash.removePrefix(HASH_PREFIX).trim()
    return if (raw.isEmpty()) null else decodeUriPart(raw)
}

actual fun syncBrowserUrl(accession: String?) {
    val targetHash = if (accession.isNullOrBlank()) "" else "$HASH_PREFIX${encodeUriPart(accession)}"
    val currentHash = getLocationHash()
    if (targetHash.isEmpty()) {
        if (currentHash.isNotEmpty()) {
            pushBrowserUrl(getLocationPathAndSearch())
        }
    } else if (currentHash != targetHash) {
        pushBrowserUrl(targetHash)
    }
}

actual fun observeBrowserUrlAccession(onAccessionChanged: (String?) -> Unit): () -> Unit {
    val handler = addUrlListener {
        onAccessionChanged(readInitialAccessionFromUrl())
    }
    return { removeUrlListener(handler) }
}

private fun getLocationHash(): String = js("window.location.hash || ''")

private fun getLocationPathAndSearch(): String = js("window.location.pathname + window.location.search")

private fun pushBrowserUrl(url: String) {
    js("window.history.pushState(null, '', url)")
}

private fun encodeUriPart(value: String): String = js("encodeURIComponent(value)")

private fun decodeUriPart(value: String): String =
    js("(() => { try { return decodeURIComponent(value); } catch (e) { return value; } })()")

private fun addUrlListener(callback: () -> Unit): JsAny = js(
    """(() => {
        const h = () => callback();
        window.addEventListener('popstate', h);
        window.addEventListener('hashchange', h);
        return h;
    })()"""
)

private fun removeUrlListener(handler: JsAny) {
    js(
        """{
        window.removeEventListener('popstate', handler);
        window.removeEventListener('hashchange', handler);
        }"""
    )
}
