package com.example.kostliv.feature.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun AuthCardTransition(
    targetScreen: String,
    modifier: Modifier = Modifier,
    content: @Composable (String) -> Unit
) {
    AnimatedContent(
        targetState = targetScreen,
        modifier = modifier,
        transitionSpec = {
            (
                    slideInVertically(
                        animationSpec = tween(450),
                        initialOffsetY = { it }
                    ) + fadeIn(
                        animationSpec = tween(350)
                    )
                    ) togetherWith (
                    slideOutVertically(
                        animationSpec = tween(300),
                        targetOffsetY = { it }
                    ) + fadeOut(
                        animationSpec = tween(200)
                    )
                    )
        },
        label = "Auth Card Transition"
    ) { screen ->
        Surface(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(
                topStart = 36.dp,
                topEnd = 36.dp
            ),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            content(screen)
        }
    }
}