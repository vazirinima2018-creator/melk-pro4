package com.melkpro.app.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.melkpro.app.core.design.MelkProColors
import com.melkpro.app.feature.properties.AddPropertyScreen
import com.melkpro.app.feature.properties.PropertiesScreen
import com.melkpro.app.feature.properties.PropertyDetailScreen
import com.melkpro.app.feature.properties.PropertyViewModel

@Composable
fun AppNavigation() {
    val vm: PropertyViewModel = hiltViewModel()
    val properties by vm.properties.collectAsState()

    var currentTab by remember { mutableIntStateOf(1) }
    var selectedPropertyId by remember { mutableStateOf<String?>(null) }
    var showAddForm by remember { mutableStateOf(false) }
    var visitMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val selectedProperty = properties.firstOrNull { it.id == selectedPropertyId }

    when {
        selectedProperty != null -> {
            PropertyDetailScreen(
                property = selectedProperty,
                agencyName = "ملک پرو",
                onBack = { selectedPropertyId = null },
                onScheduleVisit = {
                    visitMessage = "درخواست بازدید برای «${selectedProperty.title}» ثبت شد"
                },
                onToggleFavorite = { vm.toggleFavorite(selectedProperty) },
                visitMessage = visitMessage
            )
        }

        showAddForm -> {
            AddPropertyScreen(
                onBack = { showAddForm = false },
                onSave = { input ->
                    vm.addProperty(input)
                    showAddForm = false
                    currentTab = 1
                    infoMessage = "ملک «${input.title}» ذخیره شد"
                }
            )
        }

        else -> {
            val tabs = listOf("خانه", "املاک", "مشتریان", "تراکنش‌ها", "بیشتر")
            Scaffold(
                containerColor = MelkProColors.Background,
                bottomBar = {
                    NavigationBar(containerColor = MelkProColors.Surface) {
                        tabs.forEachIndexed { idx, title ->
                            NavigationBarItem(
                                selected = currentTab == idx,
                                onClick = {
                                    currentTab = idx
                                    infoMessage = null
                                },
                                icon = {},
                                label = { Text(title) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                ) {
                    if (infoMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MelkProColors.PrimaryLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                infoMessage!!,
                                color = MelkProColors.PrimaryDark,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    when (currentTab) {
                        1 -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { showAddForm = true },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
                                ) {
                                    Text("＋ ملک جدید", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            PropertiesScreen(
                                properties = properties,
                                onBack = { currentTab = 0 },
                                onSelectProperty = {
                                    visitMessage = null
                                    selectedPropertyId = it.id
                                },
                                onToggleFavorite = { vm.toggleFavorite(it) }
                            )
                        }

                        0 -> PlaceholderTab(
                            title = "خانه",
                            description = "تعداد املاک ثبت‌شده: ${properties.size}\nپشتیبانی آفلاین فعال است"
                        )

                        else -> PlaceholderTab(
                            title = tabs[currentTab],
                            description = "این بخش در مرحله بعدی ارتقا فعال خواهد شد"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderTab(title: String, description: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MelkProColors.Surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Spacer(Modifier.height(12.dp))
                Text(
                    description,
                    fontSize = 14.sp,
                    color = MelkProColors.TextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
