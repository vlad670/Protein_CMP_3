package org.protein.project.platform

import java.io.File

actual fun exportText(fileName: String, content: String): ExportResult {
    val context = AndroidStoreContext.value
        ?: return ExportResult.Failed("no context")
    return try {
        val file = File(context.filesDir, fileName)
        file.writeText(content)
        ExportResult.SavedTo(file.absolutePath)
    } catch (e: Exception) {
        ExportResult.Failed(e.message ?: e::class.simpleName.orEmpty())
    }
}
