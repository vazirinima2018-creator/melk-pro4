package com.melkpro.app.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.melkpro.app.core.design.MelkProColors
import com.melkpro.app.feature.customers.AddCustomerScreen
import com.melkpro.app.feature.customers.CustomerDetailScreen
import com.melkpro.app.feature.customers.CustomerViewModel
import com.melkpro.app.feature.customers.CustomersScreen
import com.melkpro.app.feature.home.HomeScreen
import com.melkpro.app.feature.more.MoreScreen
import com.melkpro.app.feature.more.ReminderViewModel
import com.melkpro.app.feature.properties.AddPropertyScreen
import com.melkpro.app.feature.properties.PropertiesScreen
import com.melkpro.app.feature.properties.PropertyDetailScreen
import com.melkpro.app.feature.properties.PropertyViewModel
import com.melkpro.app.feature.transactions.TransactionViewModel
import com.melkpro.app.feature.transactions.TransactionsScreen

@Composable
fun AppNavigation() {
    val propertyVm: PropertyViewModel = hiltViewModel()
    val customerVm: CustomerViewModel = hiltViewModel()
    val transactionVm: TransactionViewModel = hiltViewModel()
    val reminderVm: ReminderViewModel = hiltViewModel()

    val properties by propertyVm.properties.collectAsState()
    val customers by customerVm.customers.collectAsState()
    val requirements by customerVm.requirements.collectAsState()
    val transactions by transactionVm.transactions.collectAsState()
    val reminders by reminderVm.reminders.collectAsState()

    var currentTab by remember { mutableIntStateOf(0) }
    var selectedPropertyId by remember { mutableStateOf<String?>(null) }
    var selectedCustomerId by remember { mutableStateOf<String?>(null) }
    var showAddProperty by remember { mutableStateOf(false) }
    var showAddCustomer by remember { mutableStateOf(false) }
    var visitMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val selectedProperty = properties.firstOrNull { it.id == selectedPropertyId }
    val selectedCustomer = customers.firstOrNull { it.id == selectedCustomerId }

    when {
        selectedProperty != null -> {
            PropertyDetailScreen(
                property = selectedProperty,
                agencyName = "ملک پرو",
                onBack = { selectedPropertyId = null },
                onScheduleVisit = {
                    propertyVm.scheduleVisit(selectedProperty)
                    visitMessage = "بازدید و یادآور برای «${selectedProperty.title}» ثبت شد"
                },
                onToggleFavorite = { propertyVm.toggleFavorite(selectedProperty) },
                visitMessage = visitMessage
            )
        }

        selectedCustomer != null -> {
            val req = requirements.lastOrNull { it.customerId == selectedCustomer.id }
            val matching = properties.filter { prop ->
                val typeOk = req == null || req.propertyType == prop.propertyType
                val dealOk = req == null || req.dealType == prop.dealType
                val priceOk = req == null || req.maxPriceToman <= 0L || prop.priceToman <= req.maxPriceToman
                val areaOk = req == null || req.minAreaSqm <= 0 || prop.areaSqm >= req.minAreaSqm
                val bedOk = req == null || req.minBedrooms <= 0 || prop.bedrooms >= req.minBedrooms
                val districtOk = req == null || req.preferredDistrict.isBlank() ||
                    prop.district.contains(req.preferredDistrict, ignoreCase = true)
                typeOk && dealOk && priceOk && areaOk && bedOk && districtOk
            }
            CustomerDetailScreen(
                customer = selectedCustomer,
                requirement = req,
                matchingProperties = matching,
                onBack = { selectedCustomerId = null },
                onDelete = {
                    customerVm.softDelete(selectedCustomer)
                    selectedCustomerId = null
                    infoMessage = "مشتری حذف شد"
                }
            )
        }

        showAddProperty -> {
            AddPropertyScreen(
                onBack = { showAddProperty = false },
                onSave = { input ->
                    propertyVm.addProperty(input)
                    showAddProperty = false
                    currentTab = 1
                    infoMessage = "ملک «${input.title}» ذخیره شد"
                }
            )
        }

        showAddCustomer -> {
            AddCustomerScreen(
                onBack = { showAddCustomer = false },
                onSave = { input ->
                    customerVm.addCustomer(input)
                    showAddCustomer = false
                    currentTab = 2
                    infoMessage = "مشتری «${input.fullName}» ذخیره شد"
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
                Column(modifier = Modifier.padding(padding).fillMaxSize()) {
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
                        0 -> HomeScreen(
                            propertyCount = properties.size,
                            customerCount = customers.size,
                            transactionCount = transactions.size,
                            reminderCount = reminders.count { !it.isCompleted },
                            onOpenProperties = { currentTab = 1 },
                            onOpenCustomers = { currentTab = 2 },
                            onOpenTransactions = { currentTab = 3 },
                            onOpenMore = { currentTab = 4 }
                        )

                        1 -> {
                            AddButtonRow(label = "＋ ملک جدید") { showAddProperty = true }
                            PropertiesScreen(
                                properties = properties,
                                onBack = { currentTab = 0 },
                                onSelectProperty = {
                                    visitMessage = null
                                    selectedPropertyId = it.id
                                },
                                onToggleFavorite = { propertyVm.toggleFavorite(it) }
                            )
                        }

                        2 -> {
                            AddButtonRow(label = "＋ مشتری جدید") { showAddCustomer = true }
                            CustomersScreen(
                                customers = customers,
                                requirements = requirements,
                                onBack = { currentTab = 0 },
                                onSelectCustomer = { selectedCustomerId = it.id },
                                onShowAdd = { showAddCustomer = true },
                                onDelete = { customerVm.softDelete(it) }
                            )
                        }

                        3 -> TransactionsScreen(
                            transactions = transactions,
                            onBack = { currentTab = 0 },
                            onAdd = { title, type, amount ->
                                transactionVm.addTransaction(title, type, amount)
                                infoMessage = "تراکنش ثبت شد"
                            },
                            onDelete = { transactionVm.softDelete(it) }
                        )

                        4 -> MoreScreen(
                            reminders = reminders,
                            propertyCount = properties.size,
                            customerCount = customers.size,
                            onBack = { currentTab = 0 },
                            onAddReminder = { title, at ->
                                reminderVm.addReminder(title, at)
                                infoMessage = "یادآور ثبت شد"
                            },
                            onToggleReminder = { reminder, done -> reminderVm.setCompleted(reminder, done) },
                            onDeleteReminder = { reminderVm.softDelete(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddButtonRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
    ) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
        ) { Text(label, color = Color.White, fontWeight = FontWeight.SemiBold) }
    }
}
