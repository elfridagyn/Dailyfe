
package com.example.kostliv.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp)
            .padding(bottom = 8.dp)
            .height(92.dp)
    ) {

        // CARD NAVBAR
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .align(Alignment.BottomCenter),
            color = Color.White,
            shape = RoundedCornerShape(25.dp),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                BottomItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Home,
                    label = "Beranda",
                    selected = currentTab == "home",
                    onClick = { onTabSelected("home") }
                )

                BottomItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.CalendarMonth,
                    label = "Aktivitas",
                    selected = currentTab == "activity",
                    onClick = { onTabSelected("activity") }
                )

                // RUANG KHUSUS TOMBOL TENGAH
                Spacer(modifier = Modifier.weight(1f))

                BottomItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.AccountBalanceWallet,
                    label = "Keuangan",
                    selected = currentTab == "finance",
                    onClick = { onTabSelected("finance") }
                )

                BottomItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Person,
                    label = "Profil",
                    selected = currentTab == "profile",
                    onClick = { onTabSelected("profile") }
                )
            }
        }

        // TOMBOL PLUS FLOATING
        IconButton(
            onClick = onCenterAction,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .size(50.dp)
                .background(
                    color = RosePink,
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = centerAction.icon,
                contentDescription = centerAction.label,
                tint = Color.White,
                modifier = Modifier.size(27.dp)
            )
        }
    }
}

@Composable
private fun BottomItem(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(70.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) RosePink else MutedPink,
                modifier = Modifier.size(25.dp)
            )
        }

        Text(
            text = label,
            fontSize = 10.sp,
            color = if (selected) RosePink else MutedPink,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Medium
            }
        )
    }
}
