package com.example.canchapp_kmp.data.local

import com.example.canchapp_kmp.data.local.db.CanchAppDatabase

object DatabaseProvider {
    private var _db: CanchAppDatabase? = null

    fun getInstance(factory: DatabaseDriverFactory): CanchAppDatabase {
        return _db ?: CanchAppDatabase(factory.createDriver()).also { _db = it }
    }
}
