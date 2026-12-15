package com.gooservis.andestral.data.local.database

class AndestralDB {
    suspend fun init() {
        IndexedDbInterop.open(
            dbName = "app_db",
            stores = listOf(
                ObjectStoreConfig(
                    name = "default",
                    keyPath = "defaultId"
                )
            )
        )
    }
}
