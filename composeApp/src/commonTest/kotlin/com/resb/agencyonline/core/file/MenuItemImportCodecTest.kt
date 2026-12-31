package com.resb.agencyonline.core.file

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith

class MenuItemImportCodecTest {
    @Test
    fun decodesSelectedFileBytes() {
        assertContentEquals("Hello".encodeToByteArray(), decodeMenuItemImportBase64("SGVsbG8="))
    }

    @Test
    fun rejectsInvalidBase64Characters() {
        assertFailsWith<IllegalArgumentException> {
            decodeMenuItemImportBase64("SGVsbG8!")
        }
    }
}
