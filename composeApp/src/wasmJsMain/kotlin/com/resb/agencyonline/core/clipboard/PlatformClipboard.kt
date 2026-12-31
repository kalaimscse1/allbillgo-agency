package com.resb.agencyonline.core.clipboard

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.js.js

private external interface BrowserError {
    override fun toString(): String
}

private external interface BrowserWritePromise {
    fun then(onFulfilled: () -> Unit, onRejected: (BrowserError) -> Unit): BrowserWritePromise
}

private external interface BrowserReadPromise {
    fun then(onFulfilled: (String) -> Unit, onRejected: (BrowserError) -> Unit): BrowserReadPromise
}

interface ClipboardManager {
    suspend fun copyToClipboard(text: String): Boolean
    suspend fun pasteFromClipboard(): String?
}

private fun writeClipboardPromise(text: String): BrowserWritePromise =
    js("navigator.clipboard.writeText(text)")

private fun readClipboardPromise(): BrowserReadPromise =
    js("navigator.clipboard.readText()")

private suspend fun writeClipboard(text: String) =
    suspendCancellableCoroutine<Unit> { continuation ->
        val resolve: () -> Unit = {
            if (continuation.isActive) continuation.resume(Unit)
        }
        val reject: (BrowserError) -> Unit = { error ->
            if (continuation.isActive) {
                continuation.resumeWithException(IllegalStateException(error.toString()))
            }
        }
        writeClipboardPromise(text).then(resolve, reject)
    }

private suspend fun readClipboard() =
    suspendCancellableCoroutine<String> { continuation ->
        val resolve: (String) -> Unit = { value ->
            if (continuation.isActive) continuation.resume(value)
        }
        val reject: (BrowserError) -> Unit = { error ->
            if (continuation.isActive) {
                continuation.resumeWithException(IllegalStateException(error.toString()))
            }
        }
        readClipboardPromise().then(resolve, reject)
    }

class PlatformClipboard : ClipboardManager {
    override suspend fun copyToClipboard(text: String): Boolean = try {
        writeClipboard(text)
        true
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        false
    }

    override suspend fun pasteFromClipboard(): String? = try {
        readClipboard()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        null
    }
}
