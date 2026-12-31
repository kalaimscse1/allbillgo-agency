package com.resb.agencyonline.core.file

import kotlin.js.js

actual fun pickMenuItemImportFile(onSelected: (fileName: String?, base64: String?, error: String?) -> Unit): Unit = js(
    """
    (function(callback) {
        const input = document.createElement('input');
        input.type = 'file';
        input.accept = '.xlsx,.xls,.csv';
        input.style.display = 'none';
        input.onchange = function() {
            const file = input.files && input.files[0];
            if (!file) {
                if (input.parentNode) input.parentNode.removeChild(input);
                return;
            }
            const reader = new FileReader();
            reader.onload = function() {
                const result = String(reader.result || '');
                const separator = result.indexOf(',');
                if (separator < 0) callback(null, null, 'The selected file could not be read');
                else callback(file.name, result.substring(separator + 1), null);
                if (input.parentNode) input.parentNode.removeChild(input);
            };
            reader.onerror = function() {
                callback(null, null, 'The selected file could not be read');
                if (input.parentNode) input.parentNode.removeChild(input);
            };
            reader.readAsDataURL(file);
        };
        document.body.appendChild(input);
        input.click();
    })(onSelected)
    """,
)
