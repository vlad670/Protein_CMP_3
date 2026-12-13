package org.protein.project.store

import org.protein.project.platform.localStorageGetItem
import org.protein.project.platform.localStorageRemoveItem
import org.protein.project.platform.localStorageSetItem

class LocalStorageKeyValueStore : KeyValueStore {
    override fun getString(key: String): String? = localStorageGetItem(scoped(key))

    override fun putString(key: String, value: String) = localStorageSetItem(scoped(key), value)

    override fun remove(key: String) = localStorageRemoveItem(scoped(key))

    private fun scoped(key: String): String = "$STORE_NAME.$key"
}
