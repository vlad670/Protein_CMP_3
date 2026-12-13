package org.protein.project.ui.screens.list

import androidx.compose.runtime.Immutable
import org.protein.project.domain.Protein
import org.protein.project.platform.ExportResult

@Immutable
sealed class ProteinListState {
    abstract val searchQuery: String
    abstract val favoritesOnly: Boolean
    abstract val favorites: Set<String>

    @Immutable
    data class Loading(
        override val searchQuery: String = "",
        override val favoritesOnly: Boolean = false,
        override val favorites: Set<String> = emptySet()
    ) : ProteinListState()

    @Immutable
    data class Loaded(
        override val searchQuery: String,
        val items: List<Protein>,
        val totalFound: Int,
        override val favoritesOnly: Boolean = false,
        override val favorites: Set<String> = emptySet(),
        val fromCache: Boolean = false,
        val exportResult: ExportResult? = null
    ) : ProteinListState()

    @Immutable
    data class Error(
        override val searchQuery: String,
        val message: String? = null,
        override val favoritesOnly: Boolean = false,
        override val favorites: Set<String> = emptySet()
    ) : ProteinListState()
}
