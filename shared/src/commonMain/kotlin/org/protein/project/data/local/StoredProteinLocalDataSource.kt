package org.protein.project.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.protein.project.data.remote.sharedJson
import org.protein.project.domain.Protein
import org.protein.project.store.KeyValueStore

class StoredProteinLocalDataSource(
    private val store: KeyValueStore,
    private val json: Json = sharedJson
) {
    private val proteins = MutableStateFlow(read())

    fun hasAnyCached(): Boolean = proteins.value.isNotEmpty()

    fun search(query: String): List<Protein> {
        val trimmed = query.trim()
        val all = proteins.value
        if (trimmed.isEmpty()) return all
        return all.filter { protein -> matchesQuery(protein, trimmed) }
    }

    fun filterByIds(ids: Set<String>, query: String = ""): List<Protein> {
        if (ids.isEmpty()) return emptyList()
        val trimmed = query.trim()
        return proteins.value.filter { protein ->
            protein.primaryAccession in ids &&
                (trimmed.isEmpty() || matchesQuery(protein, trimmed))
        }
    }

    fun getByAccession(accession: String): Protein? {
        val trimmed = accession.trim()
        val list = proteins.value
        return list.firstOrNull { it.primaryAccession.equals(trimmed, ignoreCase = true) }
            ?: trimmed.takeIf { it.contains("-") }?.substringBefore("-")?.let { base ->
                list.firstOrNull { it.primaryAccession.equals(base, ignoreCase = true) }
            }
    }

    fun upsertAll(items: List<Protein>, pinnedIds: Set<String>) {
        if (items.isEmpty()) return
        val incomingById = items.associateBy { it.primaryAccession }
        val merged = buildList {
            addAll(items)
            proteins.value.forEach { existing ->
                if (existing.primaryAccession !in incomingById) {
                    add(existing)
                }
            }
        }
        saveTrimmed(merged, pinnedIds)
    }

    fun upsert(protein: Protein, pinnedIds: Set<String>) {
        val current = proteins.value
        val next = buildList {
            add(protein)
            current.forEach { existing ->
                if (!existing.primaryAccession.equals(protein.primaryAccession, ignoreCase = true)) {
                    add(existing)
                }
            }
        }
        saveTrimmed(next, pinnedIds)
    }

    private fun saveTrimmed(items: List<Protein>, pinnedIds: Set<String>) {
        val pinned = items.filter { it.primaryAccession in pinnedIds }
        val remainingLimit = (MAX_CACHED_ITEMS - pinned.size).coerceAtLeast(0)
        val unpinned = items.filter { it.primaryAccession !in pinnedIds }.take(remainingLimit)
        val trimmed = (pinned + unpinned).distinctBy { it.primaryAccession }
        proteins.value = trimmed
        try {
            store.putString(KEY, json.encodeToString(trimmed))
        } catch (_: Exception) {
        }
    }

    private fun read(): List<Protein> {
        val raw = store.getString(KEY) ?: return emptyList()
        return try {
            json.decodeFromString<List<Protein>>(raw)
        } catch (_: Exception) {
            store.remove(KEY)
            emptyList()
        }
    }

    private fun matchesQuery(protein: Protein, query: String): Boolean =
        protein.proteinName.contains(query, ignoreCase = true) ||
            protein.primaryAccession.contains(query, ignoreCase = true) ||
            protein.entryName.contains(query, ignoreCase = true) ||
            protein.organismName.contains(query, ignoreCase = true) ||
            (protein.geneName?.contains(query, ignoreCase = true) == true)

    private companion object {
        const val KEY = "catalog"
        const val MAX_CACHED_ITEMS = 100
    }
}
