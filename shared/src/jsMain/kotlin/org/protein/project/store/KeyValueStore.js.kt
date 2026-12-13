package org.protein.project.store

actual fun createKeyValueStore(): KeyValueStore = LocalStorageKeyValueStore()
