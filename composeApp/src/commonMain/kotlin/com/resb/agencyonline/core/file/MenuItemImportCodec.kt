package com.resb.agencyonline.core.file

internal fun decodeMenuItemImportBase64(encoded: String): ByteArray {
    val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
    val decoded = ByteArray(encoded.length * 3 / 4)
    var buffer = 0
    var bitCount = 0
    var outputIndex = 0
    encoded.forEach { character ->
        if (character == '=') return@forEach
        if (character.isWhitespace()) return@forEach
        val value = alphabet.indexOf(character)
        require(value >= 0) { "The selected file is not valid base64 data" }
        buffer = (buffer shl 6) or value
        bitCount += 6
        if (bitCount >= 8) {
            bitCount -= 8
            decoded[outputIndex++] = (buffer shr bitCount).toByte()
        }
    }
    return decoded.copyOf(outputIndex)
}
