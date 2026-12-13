@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package org.protein.project.platform

actual fun exportText(fileName: String, content: String): ExportResult = try {
    downloadBlob(fileName, content)
    ExportResult.Handed
} catch (e: Throwable) {
    ExportResult.Failed(e.message ?: "download failed")
}

private fun downloadBlob(fileName: String, content: String) {
    js(
        """{
        const blob = new Blob([content], { type: 'text/csv;charset=utf-8' });
        const href = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = href;
        link.download = fileName;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(href);
        }"""
    )
}
