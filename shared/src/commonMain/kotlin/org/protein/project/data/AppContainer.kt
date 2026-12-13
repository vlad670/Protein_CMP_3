package org.protein.project.data

import org.protein.project.data.local.FavoritesStore
import org.protein.project.data.local.SettingsStore
import org.protein.project.data.local.StoredProteinLocalDataSource
import org.protein.project.data.remote.UniProtProteinRepositoryImpl
import org.protein.project.data.remote.createUniProtHttpClient
import org.protein.project.domain.ProteinRepository
import org.protein.project.store.KeyValueStore
import org.protein.project.store.createKeyValueStore

object AppContainer {
    private val keyValueStore: KeyValueStore by lazy { createKeyValueStore() }

    val settingsStore: SettingsStore by lazy { SettingsStore(keyValueStore) }

    val favoritesStore: FavoritesStore by lazy { FavoritesStore(keyValueStore) }

    private val localDataSource: StoredProteinLocalDataSource by lazy {
        StoredProteinLocalDataSource(store = keyValueStore)
    }

    private val httpClient by lazy { createUniProtHttpClient() }

    val proteinRepository: ProteinRepository by lazy {
        UniProtProteinRepositoryImpl(
            httpClient = httpClient,
            localDataSource = localDataSource,
            favoritesStore = favoritesStore
        )
    }
}
