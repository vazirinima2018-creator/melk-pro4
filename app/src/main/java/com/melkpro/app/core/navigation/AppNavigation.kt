package com.melkpro.app.core.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.melkpro.app.core.design.MelkProColors

@Composable
fun AppNavigation() {
    var currentTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("خانه", "املاک", "مشتریان", "تراکنش‌ها", "بیشتر")

    Scaffold(
        containerColor = MelkProColors.Background,
        bottomBar = {
            NavigationBar(containerColor = MelkProColors.Surface) {
                tabs.forEachIndexed { idx, title ->
                    NavigationBarItem(
                        selected = currentTab == idx,
                        onClick = { currentTab = idx },
                        icon = {},
                        label = { Text(title) }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("MELK PRO — تب فعال: ${tabs[currentTab]}")
        }
    }
}
