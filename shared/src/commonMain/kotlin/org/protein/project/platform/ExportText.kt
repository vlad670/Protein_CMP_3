package org.protein.project.platform

import androidx.compose.runtime.Immutable

expect fun exportText(fileName: String, content: String): ExportResult

@Immutable
sealed interface ExportResult {
    @Immutable
    data class SavedTo(val path: String) : ExportResult

    @Immutable
    data object Handed : ExportResult

    @Immutable
    data class Failed(val reason: String) : ExportResult
}
