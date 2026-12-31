package com.resb.agencyonline

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.CanvasBasedWindow
import com.resb.agencyonline.di.startKoin

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    startKoin()
    CanvasBasedWindow(title = "AllbillGo Agency") {
        App()
    }
}
