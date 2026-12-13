package org.protein.project.store

import java.io.File
import java.util.Properties

class FileKeyValueStore(private val file: File) : KeyValueStore {

    private val properties = Properties()

    init {
        try {
            if (file.isFile) {
                file.inputStream().use { properties.load(it) }
            }
        } catch (_: Exception) {
            properties.clear()
        }
    }

    @Synchronized
    override fun getString(key: String): String? = properties.getProperty(key)

    @Synchronized
    override fun putString(key: String, value: String) {
        properties.setProperty(key, value)
        flush()
    }

    @Synchronized
    override fun remove(key: String) {
        properties.remove(key)
        flush()
    }

    private fun flush() {
        try {
            file.parentFile?.mkdirs()
            file.outputStream().use { properties.store(it, STORE_NAME) }
        } catch (_: Exception) {
        }
    }
}
