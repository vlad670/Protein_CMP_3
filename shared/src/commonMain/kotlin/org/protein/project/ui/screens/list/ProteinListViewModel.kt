package org.protein.project.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.protein.project.data.AppContainer
import org.protein.project.data.local.FavoritesStore
import org.protein.project.domain.Protein
import org.protein.project.domain.ProteinRepository
import org.protein.project.platform.ExportResult
import org.protein.project.platform.exportText

class ProteinListViewModel(
    private val repository: ProteinRepository = AppContainer.proteinRepository,
    private val favoritesStore: FavoritesStore = AppContainer.favoritesStore
) : ViewModel() {

    private val _state = MutableStateFlow<ProteinListState>(
        ProteinListState.Loading(favorites = favoritesStore.ids.value)
    )
    val state: StateFlow<ProteinListState> = _state.asStateFlow()

    private var searchJob: Job? = null
    private var currentQuery: String = ""
    private var favoritesOnly: Boolean = false
    private var exportResult: ExportResult? = null

    init {
        observeFavorites()
        loadProteins(query = "", debounceMillis = 0L)
    }

    fun onIntent(intent: ProteinListIntent) {
        when (intent) {
            is ProteinListIntent.OnSearchQueryChange -> {
                currentQuery = intent.query
                if (favoritesOnly) {
                    searchJob?.cancel()
                    showFavoritesState()
                } else {
                    loadProteins(query = currentQuery, debounceMillis = SEARCH_DEBOUNCE_MS)
                }
            }

            ProteinListIntent.OnRetry -> {
                if (favoritesOnly) {
                    showFavoritesState()
                } else {
                    loadProteins(query = currentQuery, debounceMillis = 0L)
                }
            }

            is ProteinListIntent.OnToggleFavorite -> {
                favoritesStore.toggle(intent.accession)
            }

            ProteinListIntent.OnToggleFavoritesOnly -> {
                favoritesOnly = !favoritesOnly
                if (favoritesOnly) {
                    searchJob?.cancel()
                    showFavoritesState()
                } else {
                    loadProteins(query = currentQuery, debounceMillis = 0L)
                }
            }

            ProteinListIntent.OnExportFavorites -> {
                exportFavorites()
            }

            ProteinListIntent.OnDismissExportResult -> {
                exportResult = null
                val current = _state.value
                if (current is ProteinListState.Loaded) {
                    _state.value = current.copy(exportResult = null)
                }
            }
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoritesStore.ids.collect { favIds ->
                if (favoritesOnly) {
                    showFavoritesState(favIds)
                } else {
                    _state.value = when (val current = _state.value) {
                        is ProteinListState.Loading -> current.copy(favorites = favIds)
                        is ProteinListState.Loaded -> current.copy(favorites = favIds)
                        is ProteinListState.Error -> current.copy(favorites = favIds)
                    }
                }
            }
        }
    }

    private fun showFavoritesState(favIds: Set<String> = favoritesStore.ids.value) {
        val items = repository.getFavoriteProteins(favIds, currentQuery)
        _state.value = ProteinListState.Loaded(
            searchQuery = currentQuery,
            items = items,
            totalFound = items.size,
            favoritesOnly = true,
            favorites = favIds,
            fromCache = false,
            exportResult = exportResult
        )
    }

    private fun exportFavorites() {
        val favIds = favoritesStore.ids.value
        val items = repository.getFavoriteProteins(favIds, "")
        val content = formatCsv(items, favIds)
        exportResult = exportText(EXPORT_FILE_NAME, content)
        val current = _state.value
        if (current is ProteinListState.Loaded) {
            _state.value = current.copy(exportResult = exportResult)
        }
    }

    private fun formatCsv(items: List<Protein>, favIds: Set<String>): String {
        val itemsById = items.associateBy { it.primaryAccession }
        val rows = buildList {
            add("accession,entry_name,protein_name,organism,gene")
            favIds.sorted().forEach { accession ->
                val protein = itemsById[accession]
                val cells = listOf(
                    accession,
                    protein?.entryName.orEmpty(),
                    protein?.proteinName.orEmpty(),
                    protein?.organismName.orEmpty(),
                    protein?.geneName.orEmpty()
                )
                add(cells.joinToString(",") { cell -> "\"${cell.replace("\"", "\"\"")}\"" })
            }
        }
        return rows.joinToString("\n")
    }

    private fun loadProteins(query: String, debounceMillis: Long) {
        searchJob?.cancel()
        val favIds = favoritesStore.ids.value
        _state.value = ProteinListState.Loading(
            searchQuery = query,
            favoritesOnly = false,
            favorites = favIds
        )
        searchJob = viewModelScope.launch {
            if (debounceMillis > 0L) {
                delay(debounceMillis)
            }
            try {
                val result = repository.getProteins(query)
                if (!favoritesOnly) {
                    _state.value = ProteinListState.Loaded(
                        searchQuery = query,
                        items = result.items,
                        totalFound = result.totalFound,
                        favoritesOnly = false,
                        favorites = favoritesStore.ids.value,
                        fromCache = result.fromCache,
                        exportResult = exportResult
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!favoritesOnly) {
                    _state.value = ProteinListState.Error(
                        searchQuery = query,
                        message = e.message,
                        favoritesOnly = false,
                        favorites = favoritesStore.ids.value
                    )
                }
            }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 350L
        const val EXPORT_FILE_NAME = "favorite_proteins.csv"
    }
}
