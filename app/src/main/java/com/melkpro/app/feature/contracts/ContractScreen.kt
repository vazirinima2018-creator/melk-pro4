package com.melkpro.app.feature.contracts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.common.PersianUtils
import com.melkpro.app.core.database.ContractEntity
import com.melkpro.app.core.database.CustomerEntity
import com.melkpro.app.core.database.PropertyEntity
import com.melkpro.app.core.design.EmptyState
import com.melkpro.app.core.design.MelkCard
import com.melkpro.app.core.design.MelkProColors

@Composable
fun ContractScreen(
    contracts: List<ContractEntity>,
    properties: List<PropertyEntity>,
    customers: List<CustomerEntity>,
    onBack: () -> Unit,
    onAdd: (NewContractInput) -> Unit,
    onSetStatus: (ContractEntity, String) -> Unit,
    onDelete: (ContractEntity) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }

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
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = MelkProColors.TextPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Text("قراردادها", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
            IconButton(
                onClick = { showAdd = true },
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.PrimaryGreen)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "قرارداد جدید", tint = MelkProColors.OnPrimary)
            }
        }
        Spacer(Modifier.height(12.dp))

        if (contracts.isEmpty()) {
            EmptyState(Icons.Rounded.Description, "قراردادی ثبت نشده است", "از دکمه + یک قرارداد اضافه کنید")
            return@Column
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(contracts, key = { it.id }) { c ->
                val prop = properties.firstOrNull { it.id == c.propertyId }
                val cust = customers.firstOrNull { it.id == c.customerId }
                MelkCard {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(c.contractNumber, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                            Text(
                                "ملک: ${prop?.title ?: c.propertyId}  •  مشتری: ${cust?.fullName ?: c.customerId}",
                                fontSize = 12.sp,
                                color = MelkProColors.TextSecondary
                            )
                            Text(
                                "مبلغ کل: ${PersianUtils.formatToman(c.totalAmountToman)}  •  کمیسیون: ${PersianUtils.formatToman(c.commissionAmountToman)}",
                                fontSize = 12.sp,
                                color = MelkProColors.PrimaryGreen
                            )
                            Text(
                                "وضعیت: ${c.status}",
                                fontSize = 12.sp,
                                color = if (c.status == "SIGNED") MelkProColors.Success else MelkProColors.TextSecondary
                            )
                        }
                        if (c.status == "PENDING") {
                            TextButton(onClick = { onSetStatus(c, "SIGNED") }) {
                                Text("امضا", fontSize = 11.sp, color = MelkProColors.PrimaryGreen)
                            }
                        }
                        TextButton(onClick = { onSetStatus(c, "CLOSED") }) {
                            Text("بسته", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                        }
                        TextButton(onClick = { onDelete(c) }) {
                            Text("حذف", fontSize = 11.sp, color = MelkProColors.HeartRed)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showAdd) {
        AddContractDialog(
            properties = properties,
            customers = customers,
            onDismiss = { showAdd = false },
            onConfirm = { input ->
                onAdd(input)
                showAdd = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddContractDialog(
    properties: List<PropertyEntity>,
    customers: List<CustomerEntity>,
    onDismiss: () -> Unit,
    onConfirm: (NewContractInput) -> Unit
) {
    var contractNumber by remember { mutableStateOf("") }
    var propertyId by remember { mutableStateOf(properties.firstOrNull()?.id ?: "") }
    var customerId by remember { mutableStateOf(customers.firstOrNull()?.id ?: "") }
    var total by remember { mutableStateOf("") }
    var commission by remember { mutableStateOf("") }
    var expandedProp by remember { mutableStateOf(false) }
    var expandedCust by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت قرارداد") },
        text = {
            Column {
                OutlinedTextField(
                    value = contractNumber,
                    onValueChange = { contractNumber = it },
                    label = { Text("شماره قرارداد *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text("ملک", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                Spacer(Modifier.height(6.dp))
                if (properties.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = expandedProp, onExpandedChange = { expandedProp = it }) {
                        OutlinedTextField(
                            value = properties.firstOrNull { it.id == propertyId }?.title ?: "ملکی انتخاب نشده",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProp) }
                        )
                        ExposedDropdownMenu(expanded = expandedProp, onDismissRequest = { expandedProp = false }) {
                            properties.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p.title) },
                                    onClick = { propertyId = p.id; expandedProp = false }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("مشتری", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                Spacer(Modifier.height(6.dp))
                if (customers.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = expandedCust, onExpandedChange = { expandedCust = it }) {
                        OutlinedTextField(
                            value = customers.firstOrNull { it.id == customerId }?.fullName ?: "مشتری انتخاب نشده",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCust) }
                        )
                        ExposedDropdownMenu(expanded = expandedCust, onDismissRequest = { expandedCust = false }) {
                            customers.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c.fullName) },
                                    onClick = { customerId = c.id; expandedCust = false }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = total,
                    onValueChange = { total = it.filter { ch -> ch.isDigit() } },
                    label = { Text("مبلغ کل (تومان) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = commission,
                    onValueChange = { commission = it.filter { ch -> ch.isDigit() } },
                    label = { Text("کمیسیون (تومان)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (contractNumber.isBlank()) {
                    error = "شماره قرارداد را وارد کنید"
                    return@TextButton
                }
                if (propertyId.isBlank()) {
                    error = "ملکی انتخاب کنید"
                    return@TextButton
                }
                if (customerId.isBlank()) {
                    error = "مشتری انتخاب کنید"
                    return@TextButton
                }
                val totalValue = total.toLongOrNull() ?: 0L
                val commissionValue = commission.toLongOrNull() ?: 0L
                if (totalValue <= 0) {
                    error = "مبلغ کل باید مثبت باشد"
                    return@TextButton
                }
                onConfirm(NewContractInput(contractNumber, propertyId, customerId, totalValue, commissionValue))
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
