package com.gooservis.andestral.data.local.database

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AndestralDB {

    var db: dynamic = null
        private set

    suspend fun init() {
        db = suspendCancellableCoroutine { cont ->
            val request = js("indexedDB.open('app_db', 1)")

            request.onupgradeneeded = { event: dynamic ->
                val database = event.target.result

                if (!database.objectStoreNames.contains("default")) {
                    database.createObjectStore(
                        "default",
                        js("{ keyPath: 'defaultId' }")
                    )
                }

            }

            request.onsuccess = { event: dynamic ->
                cont.resume(event.target.result)
            }

            request.onerror = {
                cont.resume(null)
            }
        }
    }
}
