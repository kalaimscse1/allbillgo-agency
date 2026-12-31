package com.resb.agencyonline.core.network

import kotlinx.serialization.json.Json

val backendJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
}
