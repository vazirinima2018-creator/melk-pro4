package com.melkpro.app.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.melkpro.app.core.design.MelkProColors
import com.melkpro.app.core.design.MelkProTypography
import com.melkpro.app.feature.customers.AddCustomerScreen
import com.melkpro.app.feature.customers.CustomerDetailScreen
import com.melkpro.app.feature.customers.CustomerViewModel
import com.melkpro.app.feature.customers.CustomersScreen
import com.melkpro.app.feature.contracts.ContractScreen
import com.melkpro.app.feature.contracts.ContractViewModel
import com.melkpro.app.feature.home.HomeScreen
import com.melkpro.app.feature.matches.MatchScreen
import com.melkpro.app.feature.matches.MatchViewModel
import com.melkpro.app.feature.followups.FollowUpViewModel
import com.melkpro.app.feature.followups.FollowUpsScreen
import com.melkpro.app.feature.more.MoreScreen
import com.melkpro.app.feature.more.ReminderViewModel
import com.melkpro.app.feature.properties.AddPropertyScreen
import com.melkpro.app.feature.properties.PropertiesScreen
import com.melkpro.app.feature.properties.PropertyDetailScreen
import com.melkpro.app.feature.properties.PropertyViewModel
import com.melkpro.app.feature.tools.*
import com.melkpro.app.feature.transactions.TransactionViewModel
import com.melkpro.app.feature.transactions.TransactionsScreen

private data class NavTab(val title: String, val icon: ImageVector)

@Composable
fun AppNavigation(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    isPinEnabled: Boolean,
    onEnablePin: (String) -> Unit,
    onVerifyPin: (String) -> Boolean,
    onDisablePin: () -> Unit
) {
    val propertyVm: PropertyViewModel = hiltViewModel()
    val customerVm: CustomerViewModel = hiltViewModel()
    val transactionVm: TransactionViewModel = hiltViewModel()
    val reminderVm: ReminderViewModel = hiltViewModel()
    val calendarVm: CalendarViewModel = hiltViewModel()
    val backupVm: BackupViewModel = hiltViewModel()
    val followUpVm: FollowUpViewModel = hiltViewModel()
    val contractVm: ContractViewModel = hiltViewModel()
    val matchVm: MatchViewModel = hiltViewModel()

    val properties by propertyVm.properties.collectAsState()
    val customers by customerVm.customers.collectAsState()
    val requirements by customerVm.requirements.collectAsState()
    val transactions by transactionVm.transactions.collectAsState()
    val reminders by reminderVm.reminders.collectAsState()
    val visits by calendarVm.visits.collectAsState()
    val followUps by followUpVm.followUps.collectAsState()
    val contracts by contractVm.contracts.collectAsState()
    val matchResults by matchVm.matches.collectAsState()

    var currentTab by remember { mutableIntStateOf(0) }
    var selectedPropertyId by remember { mutableStateOf<String?>(null) }
    var selectedCustomerId by remember { mutableStateOf<String?>(null) }
    var showAddProperty by remember { mutableStateOf(false) }
    var showAddCustomer by remember { mutableStateOf(false) }
    var activeTool by remember { mutableStateOf<String?>(null) }
    var compareIds by remember { mutableStateOf(emptySet<String>()) }
    var commissionSeed by remember { mutableStateOf(Triple(0L, 0L, 0L)) }
    var visitMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val selectedProperty = properties.firstOrNull { it.id == selectedPropertyId }
    val selectedCustomer = customers.firstOrNull { it.id == selectedCustomerId }
    val comparedProperties = properties.filter { compareIds.contains(it.id) }

    fun openCommission(sale: Long = 0L, rahn: Long = 0L, rent: Long = 0L) {
        commissionSeed = Triple(sale, rahn, rent)
        visitMessage = null
        activeTool = "commission"
    }

    fun toggleCompare(property: com.melkpro.app.core.database.PropertyEntity) {
        compareIds = if (compareIds.contains(property.id)) {
            compareIds - property.id
        } else if (compareIds.size < 3) {
            compareIds + property.id
        } else {
            infoMessage = "حداکثر ۳ ملک را می‌توان مقایسه کرد"
            compareIds
        }
    }

    when {
        selectedProperty != null -> {
            PropertyDetailScreen(
                property = selectedProperty,
                agencyName = "ملک پرو",
                isComparing = compareIds.contains(selectedProperty.id),
                onBack = { selectedPropertyId = null },
                onScheduleVisit = {
                    propertyVm.scheduleVisit(selectedProperty)
                    visitMessage = "بازدید و یادآور برای «${selectedProperty.title}» ثبت شد"
                },
                onToggleFavorite = { propertyVm.toggleFavorite(selectedProperty) },
                onToggleCompare = { toggleCompare(selectedProperty) },
                onCalculateCommission = {
                    openCommission(
                        sale = if (selectedProperty.dealType == "فروش") selectedProperty.priceToman else 0L,
                        rahn = if (selectedProperty.dealType != "فروش") selectedProperty.depositToman else 0L,
                        rent = if (selectedProperty.dealType == "اجاره") selectedProperty.rentToman else 0L
                    )
                },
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
                },
                onSetStage = { customerVm.setStage(selectedCustomer, it) }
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

        activeTool == "commission" -> {
            CommissionScreen(
                onBack = { activeTool = null },
                onSaveAsTransaction = { title, amount ->
                    transactionVm.addTransaction(title, "درآمد", amount)
                    activeTool = null
                    currentTab = 3
                    infoMessage = "حق کمیسیون در تراکنش‌ها ثبت شد"
                },
                initialSalePrice = commissionSeed.first,
                initialRahn = commissionSeed.second,
                initialRent = commissionSeed.third
            )
        }

        activeTool == "compare" -> {
            CompareScreen(
                selected = comparedProperties,
                onBack = { activeTool = null },
                onRemove = { compareIds = compareIds - it.id }
            )
        }

        activeTool == "calendar" -> {
            CalendarScreen(
                visits = visits,
                reminders = reminders,
                properties = properties,
                onBack = { activeTool = null },
                onAddVisit = { propertyId, at, notes ->
                    calendarVm.addVisit(propertyId, at, notes)
                    infoMessage = "بازدید ثبت شد"
                },
                onAddReminder = { title, at ->
                    calendarVm.addReminder(title, at)
                    infoMessage = "یادآور ثبت شد"
                },
                onCompleteReminder = { reminder, done -> calendarVm.setReminderCompleted(reminder, done) },
                onDeleteReminder = { calendarVm.deleteReminder(it) }
            )
        }

        activeTool == "backup" -> {
            BackupScreen(vm = backupVm, onBack = { activeTool = null })
        }

        activeTool == "followups" -> {
            FollowUpsScreen(
                followUps = followUps,
                customers = customers,
                onBack = { activeTool = null },
                onAdd = { customerId, at, notes ->
                    followUpVm.addFollowUp(customerId, at, notes)
                },
                onSetStatus = { f, status -> followUpVm.setStatus(f, status) },
                onDelete = { followUpVm.softDelete(it) }
            )
        }

        activeTool == "contracts" -> {
            ContractScreen(
                contracts = contracts,
                properties = properties,
                customers = customers,
                onBack = { activeTool = null },
                onAdd = { input ->
                    contractVm.addContract(input)
                },
                onSetStatus = { c, status -> contractVm.setStatus(c, status) },
                onDelete = { contractVm.softDelete(it) }
            )
        }

        activeTool == "matches" -> {
            LaunchedEffect(Unit) { matchVm.computeMatches() }
            MatchScreen(
                matches = matchResults,
                properties = properties,
                customers = customers,
                onBack = { activeTool = null }
            )
        }

        else -> {
            val tabs = listOf(
                NavTab("خانه", Icons.Rounded.Home),
                NavTab("املاک", Icons.Rounded.Apartment),
                NavTab("مشتریان", Icons.Rounded.Groups),
                NavTab("تراکنش‌ها", Icons.Rounded.ReceiptLong),
                NavTab("بیشتر", Icons.Rounded.MoreHoriz)
            )
            Scaffold(
                containerColor = MelkProColors.Background,
                bottomBar = {
                    NavigationBar(
                        containerColor = MelkProColors.Surface,
                        tonalElevation = 0.dp
                    ) {
                        tabs.forEachIndexed { idx, tab ->
                            NavigationBarItem(
                                selected = currentTab == idx,
                                onClick = {
                                    currentTab = idx
                                    infoMessage = null
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.title) },
                                label = {
                                    Text(
                                        tab.title,
                                        style = MelkProTypography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MelkProColors.OnPrimary,
                                    selectedTextColor = MelkProColors.PrimaryGreen,
                                    indicatorColor = MelkProColors.PrimaryGreen,
                                    unselectedIconColor = MelkProColors.TextSecondary,
                                    unselectedTextColor = MelkProColors.TextSecondary
                                )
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
                            isDark = isDark,
                            onToggleTheme = onToggleTheme,
                            propertyCount = properties.size,
                            customerCount = customers.size,
                            netIncome = transactions.filter { it.type == "درآمد" }.sumOf { it.amountToman } -
                                transactions.filter { it.type == "هزینه" }.sumOf { it.amountToman },
                            reminderCount = reminders.count { !it.isCompleted },
                            featured = properties,
                            onOpenProperties = { currentTab = 1 },
                            onOpenCustomers = { currentTab = 2 },
                            onOpenTransactions = { currentTab = 3 },
                            onOpenMore = { currentTab = 4 },
                            onOpenCommission = { openCommission() },
                            onOpenCompare = { activeTool = "compare" },
                            onOpenCalendar = { activeTool = "calendar" },
                            onOpenBackup = { activeTool = "backup" },
                            onSelectProperty = {
                                visitMessage = null
                                selectedPropertyId = it.id
                            }
                        )

                        1 -> PropertiesScreen(
                            properties = properties,
                            compareIds = compareIds,
                            onBack = { currentTab = 0 },
                            onSelectProperty = {
                                visitMessage = null
                                selectedPropertyId = it.id
                            },
                            onToggleFavorite = { propertyVm.toggleFavorite(it) },
                            onToggleCompare = { toggleCompare(it) },
                            onOpenCompare = { activeTool = "compare" },
                            onOpenAdd = { showAddProperty = true }
                        )

                        2 -> CustomersScreen(
                            customers = customers,
                            requirements = requirements,
                            onBack = { currentTab = 0 },
                            onSelectCustomer = { selectedCustomerId = it.id },
                            onShowAdd = { showAddCustomer = true },
                            onDelete = { customerVm.softDelete(it) }
                        )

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
                            isDark = isDark,
                            onToggleTheme = onToggleTheme,
                            isPinEnabled = isPinEnabled,
                            onEnablePin = onEnablePin,
                            onVerifyPin = onVerifyPin,
                            onDisablePin = onDisablePin,
                            reminders = reminders,
                            propertyCount = properties.size,
                            customerCount = customers.size,
                            onBack = { currentTab = 0 },
                            onOpenCommission = { openCommission() },
                            onOpenCompare = { activeTool = "compare" },
                            onOpenCalendar = { activeTool = "calendar" },
                            onOpenBackup = { activeTool = "backup" },
                            onOpenFollowUps = { activeTool = "followups" },
                            onOpenContracts = { activeTool = "contracts" },
                            onOpenMatches = { activeTool = "matches" }
                        )
                    }
                }
            }
        }
    }
}
