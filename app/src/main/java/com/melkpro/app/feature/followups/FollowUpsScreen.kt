package com.melkpro.app.feature.followups

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Person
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
import com.melkpro.app.core.database.CustomerEntity
import com.melkpro.app.core.database.FollowUpEntity
import com.melkpro.app.core.design.EmptyState
import com.melkpro.app.core.design.MelkCard
import com.melkpro.app.core.design.MelkProColors

@Composable
fun FollowUpsScreen(
    followUps: List<FollowUpEntity>,
    customers: List<CustomerEntity>,
    onBack: () -> Unit,
    onAdd: (String, Long, String) -> Unit,
    onSetStatus: (FollowUpEntity, String) -> Unit,
    onDelete: (FollowUpEntity) -> Unit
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
            Text("پیگیری‌ها", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
            IconButton(
                onClick = { showAdd = true },
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.PrimaryGreen)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "پیگیری جدید", tint = MelkProColors.OnPrimary)
            }
        }
        Spacer(Modifier.height(12.dp))

        if (followUps.isEmpty()) {
            EmptyState(Icons.Rounded.Person, "پیگیری‌ای ثبت نشده است", "از دکمه + یک پیگیری اضافه کنید")
            return@Column
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(followUps, key = { it.id }) { f ->
                val customer = customers.firstOrNull { it.id == f.customerId }
                MelkCard {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(MelkProColors.PrimaryLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = MelkProColors.PrimaryGreen)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                customer?.fullName ?: "مشتری حذف شده",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MelkProColors.TextPrimary
                            )
                            Text(
                                "بعد از: ${PersianUtils.formatJalaliDate(f.dueAt)}  •  ${f.status}",
                                fontSize = 12.sp,
                                color = if (f.status == "DONE") MelkProColors.TextSecondary else MelkProColors.PrimaryGreen
                            )
                            if (f.notes.isNotBlank()) {
                                Text(f.notes, fontSize = 12.sp, color = MelkProColors.TextSecondary)
                            }
                        }
                        if (f.status == "PENDING") {
                            TextButton(onClick = { onSetStatus(f, "DONE") }) {
                                Text("انجام", fontSize = 11.sp, color = MelkProColors.PrimaryGreen)
                            }
                        }
                        TextButton(onClick = { onDelete(f) }) {
                            Text("حذف", fontSize = 11.sp, color = MelkProColors.HeartRed)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showAdd) {
        AddFollowUpDialog(
            customers = customers,
            onDismiss = { showAdd = false },
            onConfirm = { customerId, at, notes ->
                onAdd(customerId, at, notes)
                showAdd = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFollowUpDialog(
    customers: List<CustomerEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, Long, String) -> Unit
) {
    var selectedCustomer by remember { mutableStateOf(customers.firstOrNull()?.id ?: "") }
    var days by remember { mutableStateOf(1L) }
    var notes by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت پیگیری") },
        text = {
            Column {
                Text("مشتری", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                Spacer(Modifier.height(6.dp))
                if (customers.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = customers.firstOrNull { it.id == selectedCustomer }?.fullName ?: "مشتری انتخاب نشده",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            customers.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c.fullName) },
                                    onClick = { selectedCustomer = c.id; expanded = false }
                                )
                            }
                        }
                    }
                } else {
                    Text("ابتدا یک مشتری ثبت کنید", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                }
                Spacer(Modifier.height(10.dp))
                Text("زمان", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1L, 2L, 7L).forEach { d ->
                        FilterChip(
                            selected = days == d,
                            onClick = { days = d },
                            label = { Text(if (d == 1L) "فردا" else if (d == 2L) "۲ روز بعد" else "۱ هفته بعد") }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("یادداشت (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (selectedCustomer.isBlank()) {
                    error = "مشتری انتخاب کنید"
                    return@TextButton
                }
                val at = System.currentTimeMillis() + days * 86_400_000L
                onConfirm(selectedCustomer, at, notes)
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
