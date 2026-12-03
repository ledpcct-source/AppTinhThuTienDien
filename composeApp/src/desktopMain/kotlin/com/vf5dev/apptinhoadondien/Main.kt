package com.vf5dev.apptinhoadondien

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.vf5dev.apptinhoadondien.presentation.App

fun main() = application {
    val windowState = rememberWindowState(width = 460.dp, height = 820.dp)
    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "Sổ Điện Trọ - Quản Lý Điện Nước & Thu Tiền"
    ) {
        App()
    }
}
