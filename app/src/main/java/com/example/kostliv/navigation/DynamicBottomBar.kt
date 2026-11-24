
package com.example.kostliv.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kostliv.feature.profile.SettingsManager
import com.example.kostliv.feature.profile.Strings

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
    val lang = SettingsManager.currentLanguageState

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp)
            .height(82.dp)
    ) {

        // BACKGROUND NAVBAR
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .align(Alignment.BottomCenter),
            color = Color.White,
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Home,
                    label = Strings.get("nav_home"),
                    selected = currentTab == "home",
                    onClick = { onTabSelected("home") }
                )

                BottomItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Checklist,
                    label = Strings.get("nav_activity"),
                    selected = currentTab == "activity",
                    onClick = { onTabSelected("activity") }
                )

                // RUANG UNTUK TOMBOL TENGAH
                Spacer(modifier = Modifier.weight(1f))

                BottomItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.AccountBalanceWallet,
                    label = Strings.get("nav_finance"),
                    selected = currentTab == "finance",
                    onClick = { onTabSelected("finance") }
                )

                BottomItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Person,
                    label = Strings.get("nav_profile"),
                    selected = currentTab == "profile",
                    onClick = { onTabSelected("profile") }
                )
            }
        }

        // TOMBOL TENGAH DENGAN PEMBATAS PUTIH
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(64.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape
                )
                .background(
                    color = Color.White,
                    shape = CircleShape
                )
                .padding(5.dp)
                .background(
                    color = RosePink,
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = remember {
                        MutableInteractionSource()
                    },
                    indication = null,
                    onClick = onCenterAction
                ),
            contentAlignment = Alignment.Center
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
    val color = if (selected) RosePink else MutedPink

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember {
                    MutableInteractionSource()
                },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(25.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 11.sp,
            color = color,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            },
            maxLines = 1
        )
    }
}
