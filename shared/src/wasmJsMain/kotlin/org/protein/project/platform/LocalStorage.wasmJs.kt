@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package org.protein.project.platform

fun localStorageGetItem(key: String): String? =
    js("(() => { try { return window.localStorage.getItem(key); } catch (e) { return null; } })()")

fun localStorageSetItem(key: String, value: String) {
    js("{ try { window.localStorage.setItem(key, value); } catch (e) {} }")
}

fun localStorageRemoveItem(key: String) {
    js("{ try { window.localStorage.removeItem(key); } catch (e) {} }")
}
