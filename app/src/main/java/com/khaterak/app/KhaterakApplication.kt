package com.khaterak.app

import android.app.Application
import com.khaterak.app.data.local.db.KhaterakDatabase

class KhaterakApplication : Application() {
    val database: KhaterakDatabase by lazy {
        KhaterakDatabase.getInstance(this)
    }
}
