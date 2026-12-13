package org.protein.project.platform

expect fun readInitialAccessionFromUrl(): String?

expect fun syncBrowserUrl(accession: String?)

expect fun observeBrowserUrlAccession(onAccessionChanged: (String?) -> Unit): () -> Unit
