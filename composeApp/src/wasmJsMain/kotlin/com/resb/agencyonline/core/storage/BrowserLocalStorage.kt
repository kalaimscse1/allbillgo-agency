package com.resb.agencyonline.core.storage

import kotlin.js.js

internal fun browserLocalStorageGet(key: String): String? = js("localStorage.getItem(key)")

internal fun browserLocalStorageSet(key: String, value: String): Unit =
    js("{ localStorage.setItem(key, value); }")

internal fun browserLocalStorageRemove(key: String): Unit =
    js("{ localStorage.removeItem(key); }")
