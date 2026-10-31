
package com.example.kostliv.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RosePink = Color(0xFFE98FA8)
private val MutedPink = Color(0xFFB99DA5)
private val Peach = Color(0xFFF4A58A)

data class BottomAction(
    val icon: ImageVector,
    val label: String
)

@Composable
fun DynamicBottomBar(
    currentTab: String,
    centerAction: BottomAction,
    onTabSelected: (String) -> Unit,
    onCenterAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomItem(
                icon = Icons.Outlined.Home,
                label = "Beranda",
                selected = currentTab == "home",
                onClick = { onTabSelected("home") }
            )

            BottomItem(
                icon = Icons.Outlined.CalendarMonth,
                label = "Aktivitas",
                selected = currentTab == "activity",
                onClick = { onTabSelected("activity") }
            )

            // Tombol tengah yang dapat berubah sesuai halaman
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onCenterAction,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = RosePink,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = centerAction.icon,
                        contentDescription = centerAction.label,
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = centerAction.label,
                    fontSize = 9.sp,
                    color = RosePink,
                    fontWeight = FontWeight.Medium
                )
            }

            BottomItem(
                icon = Icons.Outlined.AccountBalanceWallet,
                label = "Keuangan",
                selected = currentTab == "finance",
                onClick = { onTabSelected("finance") }
            )

            BottomItem(
                icon = Icons.Outlined.Person,
                label = "Profil",
                selected = currentTab == "profile",
                onClick = { onTabSelected("profile") }
            )
        }
    }
}

@Composable
private fun BottomItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) RosePink else MutedPink
            )
        }

        Text(
            text = label,
            fontSize = 9.sp,
            color = if (selected) RosePink else MutedPink,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
