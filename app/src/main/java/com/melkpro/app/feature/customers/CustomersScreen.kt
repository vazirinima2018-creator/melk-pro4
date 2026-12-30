package com.melkpro.app.feature.customers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.common.PersianUtils
import com.melkpro.app.core.database.CustomerEntity
import com.melkpro.app.core.database.CustomerRequirementEntity
import com.melkpro.app.core.database.PropertyEntity
import com.melkpro.app.core.design.MelkProColors

private val customerTypes = listOf("همه", "خریدار", "مستأجر", "سرمایه‌گذار")
private val dealTypes = listOf("فروش", "اجاره", "رهن")
private val propertyTypes = listOf("آپارتمان", "ویلا", "پنت‌هاوس", "اداری")
val customerStages = listOf(
    "NEW" to "جدید",
    "CONTACTED" to "تماس گرفته‌شده",
    "VIEWING" to "بازدید",
    "NEGOTIATION" to "مذاکره",
    "CLOSED" to "منعقد شده"
)

fun stageLabel(code: String): String = customerStages.firstOrNull { it.first == code }?.second ?: "جدید"

@Composable
fun CustomersScreen(
    customers: List<CustomerEntity>,
    requirements: List<CustomerRequirementEntity>,
    onBack: () -> Unit,
    onSelectCustomer: (CustomerEntity) -> Unit,
    onShowAdd: () -> Unit,
    onDelete: (CustomerEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("همه") }

    val visible = customers.filter { customer ->
        (typeFilter == "همه" || customer.customerType == typeFilter) &&
            (query.isBlank() || customer.fullName.contains(query, ignoreCase = true) ||
                customer.phone.contains(query, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
            }
            Spacer(Modifier.width(12.dp))
            Text("مشتریان", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("جستجوی نام یا تلفن") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            customerTypes.forEach { type ->
                FilterChip(
                    selected = typeFilter == type,
                    onClick = { typeFilter = type },
                    label = { Text(type) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onShowAdd,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
            ) { Text("＋ مشتری جدید", color = Color.White) }
        }
        Spacer(Modifier.height(10.dp))

        if (visible.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("مشتری‌ای یافت نشد", color = MelkProColors.TextSecondary, fontSize = 14.sp)
            }
            return@Column
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            items(visible, key = { it.id }) { customer ->
                val req = requirements.lastOrNull { it.customerId == customer.id }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MelkProColors.Surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCustomer(customer) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MelkProColors.PrimaryLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MelkProColors.PrimaryGreen)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(customer.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MelkProColors.TextPrimary)
                            Text(
                                "${customer.customerType}  •  ${customer.phone}",
                                fontSize = 12.sp, color = MelkProColors.TextSecondary
                            )
                            Text(
                                "بودجه: ${PersianUtils.formatToman(customer.budgetMaxToman)}" +
                                    if (req != null && req.preferredDistrict.isNotBlank()) "  •  ${req.preferredDistrict}" else "",
                                fontSize = 12.sp, color = MelkProColors.PrimaryGreen
                            )
                            Surface(shape = RoundedCornerShape(50), color = MelkProColors.PrimaryLight) {
                                Text(
                                    stageLabel(customer.stage),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MelkProColors.PrimaryDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        IconButton(onClick = { onDelete(customer) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف مشتری", tint = MelkProColors.TextSecondary)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun AddCustomerScreen(
    onBack: () -> Unit,
    onSave: (AddCustomerInput) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var customerType by remember { mutableStateOf("خریدار") }
    var dealType by remember { mutableStateOf("فروش") }
    var propertyType by remember { mutableStateOf("آپارتمان") }
    var budget by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var minArea by remember { mutableStateOf("") }
    var minBedrooms by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
            }
            Spacer(Modifier.width(12.dp))
            Text("ثبت مشتری جدید", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.height(16.dp))

        CustomerField("نام و نام خانوادگی *", fullName) { fullName = it }
        CustomerField("شماره تلفن", phone) { phone = it }
        Spacer(Modifier.height(4.dp))
        Text("نوع مشتری", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MelkProColors.TextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            customerTypes.drop(1).forEach { t ->
                FilterChip(selected = customerType == t, onClick = { customerType = t }, label = { Text(t) })
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("نوع معامله موردنظر", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MelkProColors.TextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dealTypes.forEach { t ->
                FilterChip(selected = dealType == t, onClick = { dealType = t }, label = { Text(t) })
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("نوع ملک موردنظر", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MelkProColors.TextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            propertyTypes.forEach { t ->
                FilterChip(selected = propertyType == t, onClick = { propertyType = t }, label = { Text(t) })
            }
        }
        Spacer(Modifier.height(12.dp))
        CustomerField("حداکثر بودجه (تومان)", budget) { budget = it }
        CustomerField("منطقه موردنظر", district) { district = it }
        CustomerField("حداقل متراژ", minArea) { minArea = it }
        CustomerField("حداقل تعداد خواب", minBedrooms) { minBedrooms = it }
        CustomerField("یادداشت", notes) { notes = it }

        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("انصراف") }
            Button(
                onClick = {
                    if (fullName.isBlank()) {
                        error = "لطفاً نام مشتری را وارد کنید"
                        return@Button
                    }
                    onSave(
                        AddCustomerInput(
                            fullName = fullName,
                            phone = phone,
                            customerType = customerType,
                            budgetMaxToman = budget.replace(",", "").trim().toLongOrNull() ?: 0L,
                            notes = notes,
                            dealType = dealType,
                            propertyType = propertyType,
                            preferredDistrict = district,
                            minAreaSqm = minArea.trim().toIntOrNull() ?: 0,
                            minBedrooms = minBedrooms.trim().toIntOrNull() ?: 0
                        )
                    )
                },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
            ) { Text("ذخیره مشتری", color = Color.White) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun CustomerDetailScreen(
    customer: CustomerEntity,
    requirement: CustomerRequirementEntity?,
    matchingProperties: List<PropertyEntity>,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onSetStage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
            }
            Spacer(Modifier.width(12.dp))
            Text("جزئیات مشتری", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.height(14.dp))
        Surface(shape = RoundedCornerShape(20.dp), color = MelkProColors.Surface, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(customer.fullName, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Spacer(Modifier.height(6.dp))
                Text("${customer.customerType}  •  ${customer.phone}", fontSize = 13.sp, color = MelkProColors.TextSecondary)
                Spacer(Modifier.height(8.dp))
                Text("بودجه: ${PersianUtils.formatToman(customer.budgetMaxToman)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MelkProColors.PrimaryGreen)
                if (customer.notes.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(customer.notes, fontSize = 13.sp, color = MelkProColors.TextSecondary)
                }
                if (requirement != null) {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "معیارها: ${requirement.propertyType} • ${requirement.dealType}" +
                            (if (requirement.preferredDistrict.isNotBlank()) " • ${requirement.preferredDistrict}" else "") +
                            (if (requirement.minAreaSqm > 0) " • حداقل ${requirement.minAreaSqm} متر" else "") +
                            (if (requirement.minBedrooms > 0) " • ${requirement.minBedrooms} خواب" else ""),
                        fontSize = 12.sp, color = MelkProColors.TextSecondary
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "املاک پیشنهادی (${matchingProperties.size})",
            fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary
        )
        Spacer(Modifier.height(10.dp))
        if (matchingProperties.isEmpty()) {
            Text("فعلاً ملکی با این معیارها یافت نشد", fontSize = 13.sp, color = MelkProColors.TextSecondary)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(matchingProperties, key = { it.id }) { prop ->
                    Surface(shape = RoundedCornerShape(16.dp), color = MelkProColors.Surface, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text(prop.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MelkProColors.TextPrimary)
                            Text("${prop.district}  •  ${prop.areaSqm} متر  •  ${prop.bedrooms} خواب", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                            Text(PersianUtils.formatToman(prop.priceToman), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MelkProColors.PrimaryGreen)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("مرحله پیگیری", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(customerStages) { (code, title) ->
                FilterChip(
                    selected = customer.stage == code,
                    onClick = { onSetStage(code) },
                    label = { Text(title, fontSize = 11.sp) }
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text("حذف مشتری", color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CustomerField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        shape = RoundedCornerShape(14.dp)
    )
}
