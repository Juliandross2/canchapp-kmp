package com.example.canchapp_kmp.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.canchapp_kmp.data.local.db.CanchAppDatabase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        val driver = JdbcSqliteDriver("jdbc:sqlite:canchapp.db")
        CanchAppDatabase.Schema.create(driver)
        return driver
    }
}
