package com.gooservis.andestral.data.local.database

import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.JsString
import kotlin.js.Promise

data class ObjectStoreConfig(
    val name: String,
    val keyPath: String
)

@OptIn(ExperimentalWasmJsInterop::class)
object IndexedDbInterop {

    suspend fun open(dbName: String, stores: List<ObjectStoreConfig>) {
        awaitVoid(openAppDb(dbName, stores.joinToString("|") { "${it.name}:${it.keyPath}" }))
    }

    suspend fun put(dbName: String, storeName: String, json: String) {
        awaitVoid(putJson(dbName, storeName, json))
    }

    suspend fun get(dbName: String, storeName: String, key: Int): String? {
        return awaitString(getJson(dbName, storeName, key))
    }

    private suspend fun awaitVoid(promise: Promise<JsAny?>) {
        suspendCoroutine { cont ->
            promise.then(
                onFulfilled = {
                    cont.resume(Unit)
                    null
                },
                onRejected = {
                    cont.resume(Unit)
                    null
                }
            )
        }
    }

    private suspend fun awaitString(promise: Promise<JsString?>): String? {
        return suspendCoroutine { cont ->
            promise.then(
                onFulfilled = { value ->
                    cont.resume(value?.let { jsStringToString(it) })
                    null
                },
                onRejected = {
                    cont.resume(null)
                    null
                }
            )
        }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun jsStringToString(value: JsString): String = js("value")

@OptIn(ExperimentalWasmJsInterop::class)
private fun openAppDb(dbName: String, storesConfig: String): Promise<JsAny?> = js(
    """
    new Promise((resolve) => {
        const request = indexedDB.open(dbName, 1);

        request.onupgradeneeded = (event) => {
            const database = event.target.result;
            const stores = storesConfig
                .split('|')
                .filter(Boolean)
                .map((store) => {
                    const [name, keyPath] = store.split(':');
                    return { name, keyPath };
                });

            stores.forEach((store) => {
                if (!database.objectStoreNames.contains(store.name)) {
                    database.createObjectStore(store.name, { keyPath: store.keyPath });
                }
            });
        };

        request.onsuccess = () => {
            request.result.close();
            resolve(null);
        };

        request.onerror = () => resolve(null);
    })
    """
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun putJson(dbName: String, storeName: String, json: String): Promise<JsAny?> = js(
    """
    new Promise((resolve) => {
        const openRequest = indexedDB.open(dbName, 1);

        openRequest.onsuccess = () => {
            const database = openRequest.result;
            const tx = database.transaction(storeName, 'readwrite');
            const store = tx.objectStore(storeName);
            const item = JSON.parse(json);

            store.put(item);

            tx.oncomplete = () => {
                database.close();
                resolve(null);
            };

            tx.onerror = () => {
                database.close();
                resolve(null);
            };
        };

        openRequest.onerror = () => resolve(null);
    })
    """
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun getJson(dbName: String, storeName: String, key: Int): Promise<JsString?> = js(
    """
    new Promise((resolve) => {
        const openRequest = indexedDB.open(dbName, 1);

        openRequest.onsuccess = () => {
            const database = openRequest.result;
            const tx = database.transaction(storeName, 'readonly');
            const store = tx.objectStore(storeName);
            const request = store.get(key);

            request.onsuccess = () => {
                const result = request.result;
                database.close();
                resolve(result == null ? null : JSON.stringify(result));
            };

            request.onerror = () => {
                database.close();
                resolve(null);
            };
        };

        openRequest.onerror = () => resolve(null);
    })
    """
)
