package org.protein.project.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.protein.project.store.KeyValueStore

class FavoritesStore(private val store: KeyValueStore) {

    private val _ids = MutableStateFlow(read())
    val ids: StateFlow<Set<String>> = _ids.asStateFlow()

    fun toggle(accession: String) {
        val normalized = accession.trim()
        if (normalized.isEmpty()) return
        val current = _ids.value
        val next = if (normalized in current) current - normalized else current + normalized
        _ids.value = next
        if (next.isEmpty()) {
            store.remove(KEY)
        } else {
            store.putString(KEY, next.joinToString(","))
        }
    }

    fun contains(accession: String): Boolean = accession.trim() in _ids.value

    private fun read(): Set<String> {
        val raw = store.getString(KEY) ?: return emptySet()
        return try {
            raw.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
        } catch (_: Exception) {
            store.remove(KEY)
            emptySet()
        }
    }

    private companion object {
        const val KEY = "favorites"
    }
}
