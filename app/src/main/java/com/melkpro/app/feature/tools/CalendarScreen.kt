package com.melkpro.app.feature.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.NotificationsActive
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
import com.melkpro.app.core.database.PropertyEntity
import com.melkpro.app.core.database.ReminderEntity
import com.melkpro.app.core.database.VisitEntity
import com.melkpro.app.core.design.EmptyState
import com.melkpro.app.core.design.MelkCard
import com.melkpro.app.core.design.MelkProColors

@Composable
fun CalendarScreen(
    visits: List<VisitEntity>,
    reminders: List<ReminderEntity>,
    properties: List<PropertyEntity>,
    onBack: () -> Unit,
    onAddVisit: (String, Long, String) -> Unit,
    onAddReminder: (String, Long) -> Unit,
    onCompleteReminder: (ReminderEntity, Boolean) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    val tabs = listOf("یادآورها", "بازدیدها")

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
            Text("تقویم بازدید و یادآور", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tabs.forEachIndexed { idx, title ->
                FilterChip(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    label = { Text(title) },
                    leadingIcon = {
                        Icon(
                            if (idx == 0) Icons.Rounded.NotificationsActive else Icons.Rounded.EventNote,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { showAdd = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (tab == 0) "یادآور جدید" else "بازدید جدید", color = MelkProColors.OnPrimary)
            }
        }
        Spacer(Modifier.height(12.dp))

        if (tab == 0) {
            if (reminders.isEmpty()) {
                EmptyState(Icons.Rounded.NotificationsActive, "یادآوری ثبت نشده است")
                return@Column
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(reminders, key = { it.id }) { r ->
                    MelkCard {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = r.isCompleted, onCheckedChange = { onCompleteReminder(r, it) })
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    r.title,
                                    fontSize = 14.sp,
                                    fontWeight = if (r.isCompleted) FontWeight.Normal else FontWeight.Bold,
                                    color = if (r.isCompleted) MelkProColors.TextSecondary else MelkProColors.TextPrimary
                                )
                                Text(PersianUtils.formatJalaliDate(r.remindAt), fontSize = 12.sp, color = MelkProColors.PrimaryGreen)
                            }
                            TextButton(onClick = { onDeleteReminder(r) }) {
                                Text("حذف", fontSize = 11.sp, color = MelkProColors.HeartRed)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        } else {
            if (visits.isEmpty()) {
                EmptyState(Icons.Rounded.CalendarMonth, "بازدیدی برنامه‌ریزی نشده", "از جزئیات ملک یا اینجا بازدید ثبت کنید")
                return@Column
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(visits, key = { it.id }) { v ->
                    val prop = properties.firstOrNull { it.id == v.propertyId }
                    MelkCard {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(MelkProColors.PrimaryLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MelkProColors.PrimaryGreen)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(prop?.title ?: v.notes.ifBlank { "بازدید از ملک" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                                Text(
                                    "زمان: ${PersianUtils.formatJalaliDate(v.scheduledAt)}  •  ${v.status}",
                                    fontSize = 12.sp, color = MelkProColors.TextSecondary
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showAdd) {
        AddScheduleDialog(
            isVisitTab = tab == 1,
            properties = properties,
            onDismiss = { showAdd = false },
            onConfirm = { titleOrPropertyId, days ->
                val at = System.currentTimeMillis() + days * 86_400_000L
                if (tab == 1) {
                    val prop = properties.firstOrNull { it.id == titleOrPropertyId }
                    onAddVisit(titleOrPropertyId, at, prop?.title ?: "")
                } else {
                    onAddReminder(titleOrPropertyId, at)
                }
                showAdd = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddScheduleDialog(
    isVisitTab: Boolean,
    properties: List<PropertyEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, Long) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var days by remember { mutableStateOf(1L) }
    var selectedProperty by remember { mutableStateOf(properties.firstOrNull()?.id ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isVisitTab) "ثبت بازدید" else "ثبت یادآور") },
        text = {
            Column {
                if (isVisitTab) {
                    Text("انتخاب ملک", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    if (properties.isNotEmpty()) {
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                            OutlinedTextField(
                                value = properties.firstOrNull { it.id == selectedProperty }?.title ?: "ملکی انتخاب نشده",
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                            )
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                properties.forEach { p ->
                                    DropdownMenuItem(
                                        text = { Text(p.title) },
                                        onClick = { selectedProperty = p.id; expanded = false }
                                    )
                                }
                            }
                        }
                    } else {
                        Text("ابتدا یک ملک ثبت کنید", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                    }
                } else {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("عنوان یادآور *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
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
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (isVisitTab && selectedProperty.isBlank()) {
                    error = "ملکی انتخاب کنید"
                    return@TextButton
                }
                if (!isVisitTab && text.isBlank()) {
                    error = "عنوان یادآور را وارد کنید"
                    return@TextButton
                }
                onConfirm(if (isVisitTab) selectedProperty else text, days)
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
