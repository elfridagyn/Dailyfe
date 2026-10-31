
package com.example.kostliv.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.QrCodeScanner

@Composable
fun AppNavigation() {

    var currentScreen by remember {
        mutableStateOf("home")
    }

    var currentTab by remember {
        mutableStateOf("home")
    }

    val centerAction = when (currentScreen) {
        "splitbill" -> BottomAction(
            icon = Icons.Outlined.QrCodeScanner,
            label = "Scan"
        )

        "todo" -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tambah"
        )

        "habit" -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tambah"
        )

        "journal" -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tulis"
        )

        else -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tambah"
        )
    }

    // Halaman sementara untuk pengujian navigasi.
    // Nanti akan kita ganti dengan halaman asli Dailyfe.

}
