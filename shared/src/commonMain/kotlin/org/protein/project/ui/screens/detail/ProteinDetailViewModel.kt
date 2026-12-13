package org.protein.project.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.protein.project.data.AppContainer
import org.protein.project.data.local.FavoritesStore
import org.protein.project.domain.Protein
import org.protein.project.domain.ProteinRepository

class ProteinDetailViewModel(
    private val accession: String,
    private val repository: ProteinRepository = AppContainer.proteinRepository,
    private val favoritesStore: FavoritesStore = AppContainer.favoritesStore
) : ViewModel() {

    private val _state = MutableStateFlow<ProteinDetailState>(ProteinDetailState.Loading)
    val state: StateFlow<ProteinDetailState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var loadedProtein: Protein? = null

    init {
        observeFavorites()
        loadProtein()
    }

    fun retry() {
        loadProtein()
    }

    fun toggleFavorite() {
        val targetAccession = loadedProtein?.primaryAccession ?: accession
        favoritesStore.toggle(targetAccession)
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoritesStore.ids.collect { favIds ->
                val protein = loadedProtein ?: return@collect
                val current = _state.value
                if (current is ProteinDetailState.Loaded) {
                    _state.value = current.copy(isFavorite = protein.primaryAccession in favIds)
                }
            }
        }
    }

    private fun loadProtein() {
        loadJob?.cancel()
        _state.value = ProteinDetailState.Loading
        loadJob = viewModelScope.launch {
            try {
                val result = repository.getProtein(accession)
                loadedProtein = result
                _state.value = if (result != null) {
                    ProteinDetailState.Loaded(
                        protein = result,
                        isFavorite = result.primaryAccession in favoritesStore.ids.value
                    )
                } else {
                    ProteinDetailState.NotFound
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = ProteinDetailState.Error(message = e.message)
            }
        }
    }
}
