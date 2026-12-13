package org.protein.project.store

import android.content.Context
import org.protein.project.platform.AndroidStoreContext

actual fun createKeyValueStore(): KeyValueStore {
    val context = requireNotNull(AndroidStoreContext.value)
    return SharedPreferencesKeyValueStore(
        prefs = context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)
    )
}
