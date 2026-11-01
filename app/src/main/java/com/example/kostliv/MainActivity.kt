package com.example.kostliv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.example.kostliv.feature.habit.HabitOverviewScreen
import com.example.kostliv.feature.habit.HabitViewModel
import com.example.kostliv.ui.theme.KostLivTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KostLivTheme {
                val habitViewModel = remember { HabitViewModel() }

                HabitOverviewScreen(
                    viewModel = habitViewModel
                )
            }
        }
    }
}