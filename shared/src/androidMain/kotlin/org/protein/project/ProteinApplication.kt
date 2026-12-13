package org.protein.project

import android.app.Application
import org.protein.project.platform.AndroidStoreContext

class ProteinApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidStoreContext.install(this)
    }
}
