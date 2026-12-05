
package com.example.kostliv.feature.reminder

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

sealed interface ReminderRoute {
    object Home : ReminderRoute
    object Add : ReminderRoute
    data class Detail(val id: String) : ReminderRoute
    data class Edit(val id: String) : ReminderRoute
}

@Composable
fun ReminderNavGraph(
    onExit: () -> Unit = {},
    showAddButton: Boolean = false,
    addReminderRequest: Int = 0,
    viewModel: ReminderViewModel = viewModel()
) {
    val backStack = remember {
        mutableStateListOf<ReminderRoute>(ReminderRoute.Home)
    }

    var lastHandledRequest by remember {
        mutableIntStateOf(0)
    }

    fun navigate(route: ReminderRoute) {
        backStack.add(route)
    }

    fun back() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else {
            onExit()
        }
    }

    // Menerima permintaan tambah dari BottomBar
    LaunchedEffect(addReminderRequest) {
        if (
            addReminderRequest > 0 &&
            addReminderRequest != lastHandledRequest
        ) {
            lastHandledRequest = addReminderRequest

            // Hindari menumpuk halaman Add
            if (backStack.lastOrNull() != ReminderRoute.Add) {
                navigate(ReminderRoute.Add)
            }
        }
    }

    BackHandler(enabled = backStack.size > 1) {
        back()
    }

    when (val current = backStack.last()) {

        ReminderRoute.Home -> {
            Box(Modifier.fillMaxSize()) {
                ReminderListScreen(
                    onAddClick = {
                        navigate(ReminderRoute.Add)
                    },
                    onItemClick = { id ->
                        navigate(ReminderRoute.Detail(id))
                    },
                    onBackClick = onExit,
                    viewModel = viewModel
                )

                // FAB lokal dinonaktifkan jika menggunakan BottomBar
                if (showAddButton) {
                    androidx.compose.material3.FloatingActionButton(
                        onClick = {
                            navigate(ReminderRoute.Add)
                        },
                        containerColor = ReminderColors.DeepRose,
                        contentColor = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier
                            .align(androidx.compose.ui.Alignment.BottomEnd)
                            .padding(20.dp)
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Add,
                            contentDescription = "Tambah pengingat"
                        )
                    }
                }
            }
        }

        ReminderRoute.Add -> {
            ReminderFormScreen(
                reminderId = null,
                onBack = { back() },
                onSaved = { back() },
                viewModel = viewModel
            )
        }

        is ReminderRoute.Detail -> {
            ReminderDetailScreen(
                reminderId = current.id,
                onBack = { back() },
                onEdit = { id ->
                    navigate(ReminderRoute.Edit(id))
                },
                onDeleted = { back() },
                viewModel = viewModel
            )
        }

        is ReminderRoute.Edit -> {
            ReminderFormScreen(
                reminderId = current.id,
                onBack = { back() },
                onSaved = { back() },
                viewModel = viewModel
            )
        }
    }
}
