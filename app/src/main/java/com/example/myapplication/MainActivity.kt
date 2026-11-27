package com.example.myapplication

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.notifications.NotificationHelper
import com.example.myapplication.ui.HabitScreen
import com.example.myapplication.ui.HabitViewModel
import com.example.myapplication.ui.JournalScreen
import com.example.myapplication.ui.PerformanceScreen
import com.example.myapplication.ui.StatsScreen

class MainActivity : ComponentActivity() {
    private val vm: HabitViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannel(this)

        setContent {
            MaterialTheme {
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                var tab by remember { mutableIntStateOf(0) }
                val navItems = listOf(
                    "Thói quen" to "📋",
                    "Thống kê" to "📊",
                    "Đánh giá" to "🏆",
                    "Nhật ký" to "📝"
                )

                Scaffold(
                    containerColor = Color(0xFFEBF0F8),
                    bottomBar = {
                        Surface(
                            color = Color.White,
                            shadowElevation = 10.dp
                        ) {
                            NavigationBar(
                                containerColor = Color.White,
                                tonalElevation = 0.dp
                            ) {
                                navItems.forEachIndexed { index, (title, emoji) ->
                                    val selected = tab == index
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { tab = index },
                                        icon = {
                                            Text(
                                                emoji,
                                                fontSize = if (selected) 21.sp else 19.sp
                                            )
                                        },
                                        label = {
                                            Text(
                                                title,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    Box(Modifier.padding(padding)) {
                        when (tab) {
                            0 -> HabitScreen(vm)
                            1 -> StatsScreen(vm)
                            2 -> PerformanceScreen(vm)
                            else -> JournalScreen(vm)
                        }
                    }
                }
            }
        }
    }
}