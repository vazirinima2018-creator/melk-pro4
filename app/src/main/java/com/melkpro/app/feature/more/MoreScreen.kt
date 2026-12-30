package com.melkpro.app.feature.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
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
import com.melkpro.app.core.database.ReminderEntity
import com.melkpro.app.core.design.MelkProColors
import com.melkpro.app.domain.permission.RbacPolicy
import com.melkpro.app.domain.permission.RoleCode

@Composable
fun MoreScreen(
    reminders: List<ReminderEntity>,
    propertyCount: Int,
    customerCount: Int,
    onBack: () -> Unit,
    onAddReminder: (String, Long) -> Unit,
    onToggleReminder: (ReminderEntity, Boolean) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val pending = reminders.filter { !it.isCompleted }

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
            Text("بیشتر", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { showAdd = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
            ) { Text("＋ یادآور جدید", color = Color.White) }
        }
        Spacer(Modifier.height(12.dp))
        Text("یادآورها (${pending.size})", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        Spacer(Modifier.height(8.dp))

        if (reminders.isEmpty()) {
            Text("یادآوری ثبت نشده است", fontSize = 13.sp, color = MelkProColors.TextSecondary)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(reminders, key = { it.id }) { reminder ->
                    Surface(shape = RoundedCornerShape(14.dp), color = MelkProColors.Surface, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = reminder.isCompleted,
                                onCheckedChange = { onToggleReminder(reminder, it) }
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    reminder.title,
                                    fontSize = 14.sp,
                                    fontWeight = if (reminder.isCompleted) FontWeight.Normal else FontWeight.SemiBold,
                                    color = if (reminder.isCompleted) MelkProColors.TextSecondary else MelkProColors.TextPrimary
                                )
                                Text(
                                    PersianUtils.formatJalaliDate(reminder.remindAt),
                                    fontSize = 12.sp, color = MelkProColors.TextSecondary
                                )
                            }
                            IconButton(onClick = { onDeleteReminder(reminder) }) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف یادآور", tint = MelkProColors.TextSecondary)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        }

        Surface(shape = RoundedCornerShape(18.dp), color = MelkProColors.Surface, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("درباره ملک پرو", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text("نسخه ۱٫۰٫۲  •  کاملاً آفلاین", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                Text("املاک ثبت‌شده: ${PersianUtils.toPersianDigits(propertyCount.toString())}  •  مشتریان: ${PersianUtils.toPersianDigits(customerCount.toString())}", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                Text("نقش فعال: ${RoleCode.OWNER.titleFa}", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                Text(
                    "ثبت ملک و مشتری: ${if (RbacPolicy.can(RoleCode.OWNER, "properties:write")) "فعال" else "غیرفعال"}",
                    fontSize = 11.sp, color = MelkProColors.TextSecondary
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showAdd) {
        AddReminderDialog(
            onDismiss = { showAdd = false },
            onConfirm = { title, days ->
                onAddReminder(title, System.currentTimeMillis() + days * 86_400_000L)
                showAdd = false
            }
        )
    }
}

@Composable
private fun AddReminderDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var days by remember { mutableStateOf(1L) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت یادآور") },
        text = {
            Column {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("عنوان یادآور *") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text("زمان یادآوری", fontSize = 13.sp, color = MelkProColors.TextSecondary)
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
                if (title.isBlank()) {
                    error = "عنوان را وارد کنید"
                    return@TextButton
                }
                onConfirm(title, days)
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
