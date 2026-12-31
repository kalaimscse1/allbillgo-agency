package com.resb.agencyonline.core.file

import kotlin.js.js

interface FileDownloadManager {
    suspend fun downloadFile(fileName: String, content: String, mimeType: String): Boolean
    suspend fun downloadBytes(fileName: String, bytes: ByteArray, mimeType: String): Boolean
}

private fun downloadText(fileName: String, content: String, mimeType: String): Boolean = js(
    """
    (function(name, data, mime) {
        let url = null;
        let anchor = null;
        try {
            if (!document.body) return false;
            const blob = new Blob([data], { type: mime });
            url = URL.createObjectURL(blob);
            anchor = document.createElement('a');
            anchor.href = url;
            anchor.download = name;
            document.body.appendChild(anchor);
            anchor.click();
            return true;
        } catch (error) {
            return false;
        } finally {
            if (anchor && anchor.parentNode) anchor.parentNode.removeChild(anchor);
            if (url) URL.revokeObjectURL(url);
        }
    })(fileName, content, mimeType)
    """,
)

private fun ByteArray.toBase64(): String {
    val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
    return buildString((size + 2) / 3 * 4) {
        var index = 0
        while (index < size) {
            val first = this@toBase64[index].toInt() and 0xff
            val hasSecond = index + 1 < size
            val hasThird = index + 2 < size
            val second = if (hasSecond) this@toBase64[index + 1].toInt() and 0xff else 0
            val third = if (hasThird) this@toBase64[index + 2].toInt() and 0xff else 0
            append(alphabet[first shr 2])
            append(alphabet[((first and 0x03) shl 4) or (second shr 4)])
            append(if (hasSecond) alphabet[((second and 0x0f) shl 2) or (third shr 6)] else '=')
            append(if (hasThird) alphabet[third and 0x3f] else '=')
            index += 3
        }
    }
}

private fun downloadBase64(fileName: String, base64: String, mimeType: String): Boolean = js(
    """
    (function(name, encoded, mime) {
        let url = null;
        let anchor = null;
        try {
            if (!document.body) return false;
            const binary = atob(encoded);
            const data = new Uint8Array(binary.length);
            for (let index = 0; index < binary.length; index++) {
                data[index] = binary.charCodeAt(index);
            }
            const blob = new Blob([data], { type: mime });
            url = URL.createObjectURL(blob);
            anchor = document.createElement('a');
            anchor.href = url;
            anchor.download = name;
            document.body.appendChild(anchor);
            anchor.click();
            return true;
        } catch (error) {
            return false;
        } finally {
            if (anchor && anchor.parentNode) anchor.parentNode.removeChild(anchor);
            if (url) URL.revokeObjectURL(url);
        }
    })(fileName, base64, mimeType)
    """,
)

class PlatformFileDownload : FileDownloadManager {
    override suspend fun downloadFile(fileName: String, content: String, mimeType: String): Boolean =
        downloadText(fileName, content, mimeType)

    override suspend fun downloadBytes(fileName: String, bytes: ByteArray, mimeType: String): Boolean =
        downloadBase64(fileName, bytes.toBase64(), mimeType)
}
