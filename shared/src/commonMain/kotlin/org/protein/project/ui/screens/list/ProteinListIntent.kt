package org.protein.project.ui.screens.list

sealed interface ProteinListIntent {
    data class OnSearchQueryChange(val query: String) : ProteinListIntent
    data object OnRetry : ProteinListIntent
    data class OnToggleFavorite(val accession: String) : ProteinListIntent
    data object OnToggleFavoritesOnly : ProteinListIntent
    data object OnExportFavorites : ProteinListIntent
    data object OnDismissExportResult : ProteinListIntent
}
