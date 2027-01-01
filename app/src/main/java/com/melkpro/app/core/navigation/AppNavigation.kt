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
import com.melkpro.app.feature.contracts.ContractScreen
import com.melkpro.app.feature.contracts.ContractViewModel
import com.melkpro.app.feature.customers.AddCustomerScreen
import com.melkpro.app.feature.customers.CustomerDetailScreen
import com.melkpro.app.feature.customers.CustomerViewModel
import com.melkpro.app.feature.customers.CustomersScreen
import com.melkpro.app.feature.deals.DealsScreen
import com.melkpro.app.feature.followups.FollowUpViewModel
import com.melkpro.app.feature.followups.FollowUpsScreen
import com.melkpro.app.feature.finance.FinanceScreen
import com.melkpro.app.feature.home.HomeScreen
import com.melkpro.app.feature.management.*
import com.melkpro.app.feature.matches.MatchScreen
import com.melkpro.app.feature.matches.MatchViewModel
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
    onDisablePin: () -> Unit,
    agencyName: String,
    agencyPhone: String,
    agencyAddress: String,
    managerName: String,
    onSaveSettings: (String, String, String, String) -> Unit,
    userName: String,
    userRole: String,
    onLogout: () -> Unit
) {
    val propertyVm: PropertyViewModel = hiltViewModel()
    val customerVm: CustomerViewModel = hiltViewModel()
    val transactionVm: TransactionViewModel = hiltViewModel()
    val reminderVm: ReminderViewModel = hiltViewModel()
    val calendarVm: CalendarViewModel = hiltViewModel()
    val backupVm: BackupViewModel = hiltViewModel()
    val mgmt: ManagementViewModel = hiltViewModel()
    val matchVm: MatchViewModel = hiltViewModel()
    val followUpVm: FollowUpViewModel = hiltViewModel()
    val contractVm: ContractViewModel = hiltViewModel()

    val properties by propertyVm.properties.collectAsState()
    val customers by customerVm.customers.collectAsState()
    val requirements by customerVm.requirements.collectAsState()
    val transactions by transactionVm.transactions.collectAsState()
    val reminders by reminderVm.reminders.collectAsState()
    val visits by calendarVm.visits.collectAsState()
    val deals by mgmt.deals.collectAsState()
    val finance by mgmt.finance.collectAsState()
    val tasks by mgmt.tasks.collectAsState()
    val contacts by mgmt.contacts.collectAsState()
    val documents by mgmt.documents.collectAsState()
    val users by mgmt.users.collectAsState()
    val teams by mgmt.teams.collectAsState()
    val goals by mgmt.goals.collectAsState()
    val checklists by mgmt.checklists.collectAsState()
    val matches by matchVm.matches.collectAsState()
    val followUps by followUpVm.followUps.collectAsState()
    val contracts by contractVm.contracts.collectAsState()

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

    LaunchedEffect(activeTool) {
        if (activeTool == "matches") matchVm.computeMatches()
    }

    val selectedProperty = properties.firstOrNull { it.id == selectedPropertyId }
    val selectedCustomer = customers.firstOrNull { it.id == selectedCustomerId }
    val comparedProperties = properties.filter { compareIds.contains(it.id) }

    fun openCommission(sale: Long = 0L, rahn: Long = 0L, rent: Long = 0L) {
        commissionSeed = Triple(sale, rahn, rent); visitMessage = null; activeTool = "commission"
    }
    fun toggleCompare(property: com.melkpro.app.core.database.PropertyEntity) {
        compareIds = if (compareIds.contains(property.id)) compareIds - property.id
        else if (compareIds.size < 3) compareIds + property.id
        else { infoMessage = "حداکثر ۳ ملک را می‌توان مقایسه کرد"; compareIds }
    }

    when {
        selectedProperty != null -> {
            PropertyDetailScreen(
                property = selectedProperty,
                agencyName = agencyName.ifBlank { "ملک پرو" },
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
            val matching = com.melkpro.app.domain.matching.MatchEngine.bestForCustomer(properties, req).map { it.property }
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

        showAddProperty -> AddPropertyScreen(onBack = { showAddProperty = false }, onSave = { input ->
            propertyVm.addProperty(input); showAddProperty = false; currentTab = 1; infoMessage = "ملک «${input.title}» ذخیره شد"
        })

        showAddCustomer -> AddCustomerScreen(onBack = { showAddCustomer = false }, onSave = { input ->
            customerVm.addCustomer(input); showAddCustomer = false; currentTab = 2; infoMessage = "مشتری «${input.fullName}» ذخیره شد"
        })

        activeTool == "commission" -> CommissionScreen(onBack = { activeTool = null }, onSaveAsTransaction = { title, amount ->
            transactionVm.addTransaction(title, "درآمد", amount); activeTool = null; currentTab = 4; infoMessage = "حق کمیسیون در تراکنش‌ها ثبت شد"
        }, initialSalePrice = commissionSeed.first, initialRahn = commissionSeed.second, initialRent = commissionSeed.third)

        activeTool == "compare" -> CompareScreen(selected = comparedProperties, onBack = { activeTool = null }, onRemove = { compareIds = compareIds - it.id })

        activeTool == "calendar" -> CalendarScreen(visits = visits, reminders = reminders, properties = properties, onBack = { activeTool = null },
            onAddVisit = { propertyId, at, notes -> calendarVm.addVisit(propertyId, at, notes); infoMessage = "بازدید ثبت شد" },
            onAddReminder = { title, at -> calendarVm.addReminder(title, at); infoMessage = "یادآور ثبت شد" },
            onCompleteReminder = { reminder, done -> calendarVm.setReminderCompleted(reminder, done) },
            onDeleteReminder = { calendarVm.deleteReminder(it) })

        activeTool == "backup" -> BackupScreen(vm = backupVm, onBack = { activeTool = null })
        activeTool == "deals" -> DealsScreen(deals = deals, properties = properties, customers = customers, onBack = { activeTool = null },
            onSave = { mgmt.saveDeal(it); infoMessage = "پرونده معامله ذخیره شد" }, onSetStage = { d, s -> mgmt.setDealStage(d, s) }, onDelete = { mgmt.deleteDeal(it) })
        activeTool == "finance" -> FinanceScreen(records = finance, onBack = { activeTool = null },
            onSave = { mgmt.saveFinance(it); infoMessage = "رکورد مالی ذخیره شد" }, onSetStatus = { r, s -> mgmt.setFinanceStatus(r, s) }, onDelete = { mgmt.deleteFinance(it) })
        activeTool == "tasks" -> TasksScreen(tasks = tasks, customers = customers, properties = properties, onBack = { activeTool = null },
            onSave = { mgmt.saveTask(it); infoMessage = "پیگیری/وظیفه ذخیره شد" }, onSetStatus = { t, s -> mgmt.setTaskStatus(t, s) }, onDelete = { mgmt.deleteTask(it) })
        activeTool == "documents" -> DocumentsScreen(documents = documents, onBack = { activeTool = null },
            onSave = { mgmt.saveDocument(it); infoMessage = "سند ذخیره شد" }, onToggleLock = { mgmt.toggleDocumentLock(it) }, onDelete = { mgmt.deleteDocument(it) })
        activeTool == "reports" -> ReportsScreen(properties = properties, customers = customers, deals = deals, finance = finance, tasks = tasks, contacts = contacts, onBack = { activeTool = null })
        activeTool == "staff" -> StaffScreen(users = users, teams = teams, goals = goals, onBack = { activeTool = null },
            onSaveUser = { mgmt.saveUser(it); infoMessage = "کاربر ذخیره شد" }, onToggleActive = { mgmt.setUserActive(it, !it.isActive) }, onSaveTeam = { mgmt.saveTeam(it) }, onSaveGoal = { mgmt.saveGoal(it) })
        activeTool == "search" -> GlobalSearchScreen(queryInit = "", properties = properties, customers = customers, deals = deals, documents = documents, onBack = { activeTool = null },
            onOpenProperty = { selectedPropertyId = it.id; activeTool = null }, onOpenCustomer = { selectedCustomerId = it.id; activeTool = null })
        activeTool == "tools" -> ToolsHubScreen(onBack = { activeTool = null }, onOpenCommission = { openCommission() }, onOpenCompare = { activeTool = "compare" },
            onOpenCalendar = { activeTool = "calendar" }, onOpenBackup = { activeTool = "backup" }, onOpenConverters = { activeTool = "converters" }, onOpenChecklists = { activeTool = "checklists" })
        activeTool == "converters" -> ConvertersScreen(onBack = { activeTool = "tools" })
        activeTool == "checklists" -> ChecklistsScreen(onBack = { activeTool = "tools" })
        activeTool == "settings" -> SettingsScreen(agencyName = agencyName, agencyPhone = agencyPhone, agencyAddress = agencyAddress, managerName = managerName,
            onSave = { n, p, a, m -> onSaveSettings(n,p,a,m); infoMessage = "تنظیمات بنگاه ذخیره شد"; activeTool = null }, onBack = { activeTool = null })
        activeTool == "transactions" -> TransactionsScreen(transactions = transactions, onBack = { activeTool = null },
            onAdd = { title, type, amount -> transactionVm.addTransaction(title, type, amount); infoMessage = "تراکنش ثبت شد" },
            onDelete = { transactionVm.softDelete(it) })
        activeTool == "matches" -> MatchScreen(matches = matches, properties = properties, customers = customers, onBack = { activeTool = null })
        activeTool == "followups" -> FollowUpsScreen(followUps = followUps, customers = customers, onBack = { activeTool = null },
            onAdd = { cid, at, notes -> followUpVm.addFollowUp(cid, at, notes); infoMessage = "پیگیری ثبت شد" },
            onSetStatus = { item, status -> followUpVm.setStatus(item, status) },
            onDelete = { followUpVm.softDelete(it) })
        activeTool == "contracts" -> ContractScreen(contracts = contracts, properties = properties, customers = customers, onBack = { activeTool = null },
            onAdd = { contractVm.addContract(it); infoMessage = "قرارداد ثبت شد" },
            onSetStatus = { item, status -> contractVm.setStatus(item, status) },
            onDelete = { contractVm.softDelete(it) })

        else -> {
            val tabs = listOf(
                NavTab("داشبورد", Icons.Rounded.Dashboard),
                NavTab("املاک", Icons.Rounded.Apartment),
                NavTab("مشتریان", Icons.Rounded.Groups),
                NavTab("معاملات", Icons.Rounded.Handshake),
                NavTab("بیشتر", Icons.Rounded.MoreHoriz)
            )
            Scaffold(
                containerColor = MelkProColors.Background,
                bottomBar = {
                    NavigationBar(containerColor = MelkProColors.Surface, tonalElevation = 0.dp) {
                        tabs.forEachIndexed { idx, tab ->
                            NavigationBarItem(
                                selected = currentTab == idx,
                                onClick = { currentTab = idx; infoMessage = null },
                                icon = { Icon(tab.icon, contentDescription = tab.title) },
                                label = { Text(tab.title, style = MelkProTypography.labelSmall.copy(fontWeight = FontWeight.SemiBold)) },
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
                        Surface(shape = RoundedCornerShape(12.dp), color = MelkProColors.PrimaryLight,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text(infoMessage!!, color = MelkProColors.PrimaryDark, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
                        }
                    }

                    when (currentTab) {
                        0 -> HomeScreen(
                            isDark = isDark,
                            onToggleTheme = onToggleTheme,
                            propertyCount = properties.size,
                            customerCount = customers.size,
                            netIncome = transactions.filter { it.type == "درآمد" }.sumOf { it.amountToman } - transactions.filter { it.type == "هزینه" }.sumOf { it.amountToman } +
                                finance.filter { it.direction == "درآمد" && it.status == "پرداخت‌شده" }.sumOf { it.amountToman } - finance.filter { it.direction == "هزینه" && it.status == "پرداخت‌شده" }.sumOf { it.amountToman },
                            reminderCount = reminders.count { !it.isCompleted } + tasks.count { it.status != "انجام‌شده" },
                            featured = properties,
                            onOpenProperties = { currentTab = 1 },
                            onOpenCustomers = { currentTab = 2 },
                            onOpenTransactions = { activeTool = "finance" },
                            onOpenMore = { currentTab = 4 },
                            onOpenCommission = { openCommission() },
                            onOpenCompare = { activeTool = "compare" },
                            onOpenCalendar = { activeTool = "calendar" },
                            onOpenBackup = { activeTool = "backup" },
                            onSelectProperty = { visitMessage = null; selectedPropertyId = it.id }
                        )

                        1 -> PropertiesScreen(
                            properties = properties, compareIds = compareIds, onBack = { currentTab = 0 },
                            onSelectProperty = { visitMessage = null; selectedPropertyId = it.id },
                            onToggleFavorite = { propertyVm.toggleFavorite(it) }, onToggleCompare = { toggleCompare(it) },
                            onOpenCompare = { activeTool = "compare" }, onOpenAdd = { showAddProperty = true }
                        )

                        2 -> CustomersScreen(
                            customers = customers, requirements = requirements, onBack = { currentTab = 0 },
                            onSelectCustomer = { selectedCustomerId = it.id }, onShowAdd = { showAddCustomer = true },
                            onDelete = { customerVm.softDelete(it) }
                        )

                        3 -> DealsScreen(
                            deals = deals, properties = properties, customers = customers, onBack = { currentTab = 0 },
                            onSave = { mgmt.saveDeal(it); infoMessage = "پرونده معامله ذخیره شد" },
                            onSetStage = { d, s -> mgmt.setDealStage(d, s) }, onDelete = { mgmt.deleteDeal(it) }
                        )

                        4 -> MoreScreen(
                            isDark = isDark, onToggleTheme = onToggleTheme, isPinEnabled = isPinEnabled,
                            onEnablePin = onEnablePin, onVerifyPin = onVerifyPin, onDisablePin = onDisablePin,
                            reminders = reminders, propertyCount = properties.size, customerCount = customers.size,
                            onBack = { currentTab = 0 }, onOpenCommission = { openCommission() }, onOpenCompare = { activeTool = "compare" },
                            onOpenCalendar = { activeTool = "calendar" }, onOpenBackup = { activeTool = "backup" },
                            onOpenDeals = { activeTool = "deals" }, onOpenFinance = { activeTool = "finance" },
                            onOpenTasks = { activeTool = "tasks" }, onOpenDocuments = { activeTool = "documents" },
                            onOpenReports = { activeTool = "reports" }, onOpenStaff = { activeTool = "staff" },
                            onOpenSearch = { activeTool = "search" }, onOpenTools = { activeTool = "tools" },
                            onOpenSettings = { activeTool = "settings" },
                            onOpenTransactions = { activeTool = "transactions" },
                            onOpenMatches = { activeTool = "matches" },
                            onOpenFollowUps = { activeTool = "followups" },
                            onOpenContracts = { activeTool = "contracts" },
                            userName = userName,
                            userRole = userRole,
                            onLogout = onLogout
                        )
                    }
                }
            }
        }
    }
}
