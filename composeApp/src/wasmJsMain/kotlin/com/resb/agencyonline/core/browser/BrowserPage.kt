package com.resb.agencyonline.core.browser

actual fun reloadBrowserPage() {
    js("window.location.reload()")
}
