package com.example.kostliv.feature.profile

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

private val RosePink = Color(0xFFE98FA8)
private val Peach = Color(0xFFF4A58A)
private val DarkPlum = Color(0xFF493B45)
private val BackgroundPink = Color(0xFFFFF7F5)
private val MutedPink = Color(0xFFB99DA5)

@Composable
fun AppSettingsScreen(
    currentCurrency: String,
    onCurrencyChanged: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("dailyfe_settings", Context.MODE_PRIVATE) }
    val currentLang = SettingsManager.currentLanguageState

    var selectedTheme by remember {
        mutableStateOf(prefs.getString("theme", "Sistem (Default)") ?: "Sistem (Default)")
    }
    var selectedLanguage by remember {
        mutableStateOf(prefs.getString("language", "Bahasa Indonesia") ?: "Bahasa Indonesia")
    }
    var selectedCurrency by remember {
        mutableStateOf(currentCurrency)
    }

    var showThemeDialog by remember { mutableStateOf(false) }
    var showLangDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var cacheCleared by remember { mutableStateOf(false) }

    val calculatedCacheSize = remember {
        try {
            val cacheDir = context.cacheDir
            val sizeBytes = if (cacheDir.exists()) cacheDir.walkTopDown().sumOf { it.length() } else 0L
            String.format(Locale.US, "%.1f MB", sizeBytes / (1024.0 * 1024.0))
        } catch (_: Exception) {
            "0.0 MB"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
    ) {
        // Header Gradasi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(Brush.verticalGradient(listOf(RosePink, Peach)))
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Kembali",
                        tint = RosePink,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = Strings.get("app_settings_title"),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = Strings.get("display_system_pref"),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlum
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SettingOptionItem(
                        title = Strings.get("app_theme"),
                        value = selectedTheme,
                        onClick = { showThemeDialog = true }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MutedPink.copy(alpha = 0.2f))

                    SettingOptionItem(
                        title = Strings.get("language"),
                        value = selectedLanguage,
                        onClick = { showLangDialog = true }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MutedPink.copy(alpha = 0.2f))

                    SettingOptionItem(
                        title = Strings.get("currency"),
                        value = selectedCurrency,
                        onClick = { showCurrencyDialog = true }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MutedPink.copy(alpha = 0.2f))

                    Surface(
                        onClick = {
                            try {
                                val cacheDir = context.cacheDir
                                if (cacheDir.exists()) {
                                    cacheDir.deleteRecursively()
                                }
                                cacheCleared = true
                            } catch (_: Exception) {}
                        },
                        color = Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Strings.get("clear_cache"),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPlum
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${Strings.get("clear_cache_sub")} ($calculatedCacheSize)",
                                    fontSize = 11.sp,
                                    color = MutedPink
                                )
                            }
                            Text(
                                text = Strings.get("clean"),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RosePink
                            )
                        }
                    }
                }
            }

            if (cacheCleared) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F8F0)
                ) {
                    Text(
                        text = Strings.get("cache_cleared_msg"),
                        color = Color(0xFF2E7D32),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                LaunchedEffect(Unit) {
                    delay(2000)
                    cacheCleared = false
                }
            }
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text(Strings.get("select_theme"), color = DarkPlum, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("Sistem (Default)", "Mode Terang", "Mode Gelap").forEach { theme ->
                        TextButton(
                            onClick = {
                                selectedTheme = theme
                                prefs.edit().putString("theme", theme).apply()
                                when (theme) {
                                    "Mode Terang" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                                    "Mode Gelap" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                                    else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                                }
                                showThemeDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = theme,
                                color = if (selectedTheme == theme) RosePink else DarkPlum,
                                fontWeight = if (selectedTheme == theme) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            containerColor = Color.White
        )
    }

    if (showLangDialog) {
        AlertDialog(
            onDismissRequest = { showLangDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text(Strings.get("select_lang"), color = DarkPlum, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("Bahasa Indonesia", "English").forEach { lang ->
                        TextButton(
                            onClick = {
                                selectedLanguage = lang
                                prefs.edit().putString("language", lang).apply()
                                SettingsManager.setLanguage(lang)
                                val tag = if (lang == "English") "en" else "id"
                                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                                showLangDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = lang,
                                color = if (selectedLanguage == lang) RosePink else DarkPlum,
                                fontWeight = if (selectedLanguage == lang) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            containerColor = Color.White
        )
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text(Strings.get("select_currency"), color = DarkPlum, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("IDR (Rp)", "USD ($)", "EUR (€)", "SGD (S$)").forEach { curr ->
                        TextButton(
                            onClick = {
                                selectedCurrency = curr
                                prefs.edit().putString("currency", curr).apply()
                                SettingsManager.setCurrency(curr)
                                onCurrencyChanged(curr)
                                showCurrencyDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = curr,
                                color = if (selectedCurrency == curr) RosePink else DarkPlum,
                                fontWeight = if (selectedCurrency == curr) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            containerColor = Color.White
        )
    }
}

@Composable
private fun SettingOptionItem(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPlum,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = value,
                fontSize = 12.sp,
                color = MutedPink
            )

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MutedPink,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
