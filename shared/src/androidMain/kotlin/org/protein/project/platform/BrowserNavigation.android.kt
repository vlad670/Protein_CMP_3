package org.protein.project.platform

actual fun readInitialAccessionFromUrl(): String? = null

actual fun syncBrowserUrl(accession: String?) = Unit

actual fun observeBrowserUrlAccession(onAccessionChanged: (String?) -> Unit): () -> Unit = {}
