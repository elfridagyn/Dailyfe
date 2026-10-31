
package com.example.kostliv.navigation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BackgroundColor = Color(0xFFFFF7F5)
private val RosePink = Color(0xFFE98FA8)
private val DarkPlum = Color(0xFF493B45)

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

        "journal" -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tulis"
        )

        else -> BottomAction(
            icon = Icons.Outlined.Add,
            label = "Tambah"
        )
    }

    Scaffold(
        containerColor = BackgroundColor,
        bottomBar = {
            DynamicBottomBar(
                currentTab = currentTab,
                centerAction = centerAction,
                onTabSelected = { tab ->
                    currentTab = tab

                    currentScreen = when (tab) {
                        "home" -> "home"
                        "activity" -> "todo"
                        "finance" -> "dompetku"
                        "profile" -> "profile"
                        else -> "home"
                    }
                },
                onCenterAction = {
                    currentScreen = when (currentScreen) {
                        "splitbill" -> "splitbill_scan"
                        "journal" -> "journal_form"
                        else -> "${currentScreen}_form"
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundColor)
                .padding(innerPadding)
                .padding(20.dp)
        ) {

            Text(
                text = "Dailyfe",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPlum
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when (currentScreen) {
                    "home" -> "Beranda"
                    "todo" -> "To-do List & Schedule"
                    "dompetku" -> "DompetKu"
                    "habit" -> "Habit Tracker"
                    "reminder" -> "Reminders"
                    "journal" -> "Journal & Mood"
                    "splitbill" -> "Split Bill"
                    "profile" -> "Profil"
                    else -> "Halaman Form"
                },
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkPlum
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (currentScreen == "home") {
                Text(
                    text = "Selamat datang di Dailyfe!",
                    color = DarkPlum,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                val features = listOf(
                    "To-do List & Schedule" to "todo",
                    "DompetKu" to "dompetku",
                    "Habit Tracker" to "habit",
                    "Reminders" to "reminder",
                    "Journal & Mood" to "journal",
                    "Split Bill" to "splitbill"
                )

                features.forEach { (name, screen) ->
                    Button(
                        onClick = {
                            currentScreen = screen
                            currentTab = when (screen) {
                                "todo" -> "activity"
                                "dompetku" -> "finance"
                                else -> "home"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RosePink
                        )
                    ) {
                        Text(name, color = Color.White)
                    }
                }
            } else {
                Text(
                    text = "Halaman $currentScreen masih dalam tahap pengembangan.",
                    color = DarkPlum
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        currentScreen = "home"
                        currentTab = "home"
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RosePink
                    )
                ) {
                    Text("Kembali ke Beranda", color = Color.White)
                }
            }
        }
    }
}
