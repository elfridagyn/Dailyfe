package com.example.kostliv.feature.reminder

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

sealed interface ReminderRoute {
    object Home : ReminderRoute
    object Add : ReminderRoute
    data class Detail(val id: Int) : ReminderRoute
    data class Edit(val id: Int) : ReminderRoute
}

/**
 * Satu pintu masuk untuk seluruh fitur Reminder.
 * Integrator cukup memanggil ReminderNavGraph() dari AppNavigation.kt.
 *
 * @param onExit dipanggil saat tombol back ditekan di layar daftar.
 * @param showAddButton tombol + sementara supaya alur bisa dicoba.
 *        Set false kalau tombol + di navbar bersama sudah dipakai.
 */
@Composable
fun ReminderNavGraph(
    onExit: () -> Unit = {},
    showAddButton: Boolean = true,
    viewModel: ReminderViewModel = viewModel()
) {
    val backStack = remember { mutableStateListOf<ReminderRoute>(ReminderRoute.Home) }

    fun navigate(route: ReminderRoute) {
        backStack.add(route)
    }

    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) else onExit()
    }

    BackHandler(enabled = backStack.size > 1) { back() }

    when (val current = backStack.last()) {
        ReminderRoute.Home -> {
            Box(Modifier.fillMaxSize()) {
                ReminderListScreen(
                    onAddClick = { navigate(ReminderRoute.Add) },
                    onItemClick = { id -> navigate(ReminderRoute.Detail(id)) },
                    viewModel = viewModel
                )
                if (showAddButton) {
                    FloatingActionButton(
                        onClick = { navigate(ReminderRoute.Add) },
                        containerColor = ReminderColors.DeepRose,
                        contentColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(20.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah pengingat")
                    }
                }
            }
        }

        ReminderRoute.Add -> ReminderFormScreen(
            reminderId = null,
            onBack = { back() },
            onSaved = { back() },
            viewModel = viewModel
        )

        is ReminderRoute.Detail -> ReminderDetailScreen(
            reminderId = current.id,
            onBack = { back() },
            onEdit = { id -> navigate(ReminderRoute.Edit(id)) },
            onDeleted = { back() },
            viewModel = viewModel
        )

        is ReminderRoute.Edit -> ReminderFormScreen(
            reminderId = current.id,
            onBack = { back() },
            onSaved = { back() },
            viewModel = viewModel
        )
    }
}

@Preview(showBackground = true, name = "Alur Reminder (Interactive)")
@Composable
private fun ReminderNavGraphPreview() {
    ReminderNavGraph()
}