package com.melkpro.app.feature.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.common.PersianUtils
import com.melkpro.app.core.database.FinanceRecordEntity
import com.melkpro.app.core.design.*
import com.melkpro.app.feature.deals.PickerField

@Composable
fun FinanceScreen(
    records: List<FinanceRecordEntity>,
    onBack: () -> Unit,
    onSave: (FinanceRecordEntity) -> Unit,
    onSetStatus: (FinanceRecordEntity, String) -> Unit,
    onDelete: (FinanceRecordEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("همه") }
    var showAdd by remember { mutableStateOf(false) }
    var edit by remember { mutableStateOf<FinanceRecordEntity?>(null) }
    val q = PersianUtils.normalize(query)
    val filtered = records.filter { r ->
        (filter == "همه" || r.direction == filter || r.status == filter || r.category == filter) &&
        (q.isBlank() || listOf(r.title, r.partyName, r.method, r.category, r.notes).any { PersianUtils.normalize(it).contains(q) })
    }
    val income = records.filter { it.direction == "درآمد" }.sumOf { it.amountToman }
    val expense = records.filter { it.direction == "هزینه" }.sumOf { it.amountToman }
    val receivable = records.filter { it.direction == "درآمد" && it.status != "پرداخت‌شده" }.sumOf { it.amountToman }
    val payable = records.filter { it.direction == "هزینه" && it.status != "پرداخت‌شده" }.sumOf { it.amountToman }

    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = MelkProColors.TextPrimary)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("مالی و حسابداری", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
                Text("صندوق، کمیسیون، چک و سررسید", fontSize = 12.sp, color = MelkProColors.TextSecondary)
            }
            IconButton(onClick = { edit = null; showAdd = true }, modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.PrimaryGreen)) {
                Icon(Icons.Rounded.Add, contentDescription = "ثبت مالی", tint = MelkProColors.OnPrimary)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(Icons.Rounded.TrendingUp, "درآمد", PersianUtils.formatCompactToman(income), tint = MelkProColors.Success, onClick = { filter = "درآمد" })
            StatTile(Icons.Rounded.TrendingDown, "هزینه", PersianUtils.formatCompactToman(expense), tint = MelkProColors.HeartRed, onClick = { filter = "هزینه" })
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(Icons.Rounded.CallReceived, "دریافتنی", PersianUtils.formatCompactToman(receivable), tint = MelkProColors.Gold, onClick = { filter = "در انتظار" })
            StatTile(Icons.Rounded.CallMade, "پرداختنی", PersianUtils.formatCompactToman(payable), tint = MelkProColors.PrimaryDark, onClick = { filter = "در انتظار" })
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("جستجوی عنوان، طرف حساب، روش...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) }, singleLine = true, shape = RoundedCornerShape(16.dp))
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("همه","درآمد","هزینه","در انتظار","پرداخت‌شده","کمیسیون","چک","اقساط")) { s ->
                FilterChip(selected = filter == s, onClick = { filter = s }, label = { Text(s, fontSize = 11.sp) })
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { r ->
                MelkCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(r.title, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                                Text("${r.direction} • ${r.category} • ${r.method}", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                                if (r.partyName.isNotBlank()) Text("طرف حساب: ${r.partyName}", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                            }
                            Text(PersianUtils.formatToman(r.amountToman), fontWeight = FontWeight.Black,
                                color = if (r.direction == "درآمد") MelkProColors.Success else MelkProColors.HeartRed, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusChip(r.status)
                            if (r.dueAt > 0) Text("سررسید: ${PersianUtils.formatJalaliDate(r.dueAt)}", fontSize = 10.sp, color = MelkProColors.TextSecondary)
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { onSetStatus(r, if (r.status == "پرداخت‌شده") "در انتظار" else "پرداخت‌شده") }) { Text(if (r.status == "پرداخت‌شده") "برگردان" else "تسویه") }
                            TextButton(onClick = { edit = r; showAdd = true }) { Text("ویرایش") }
                            TextButton(onClick = { onDelete(r) }) { Text("حذف", color = MelkProColors.HeartRed) }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showAdd) FinanceEditor(initial = edit, onDismiss = { showAdd = false }, onSave = { onSave(it); showAdd = false })
}

@Composable private fun StatusChip(status: String) {
    val color = when (status) { "پرداخت‌شده" -> MelkProColors.Success; "سررسید گذشته" -> MelkProColors.HeartRed; else -> MelkProColors.Gold }
    Surface(shape = RoundedCornerShape(50), color = color.copy(alpha = 0.14f)) {
        Text(status, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 10.sp, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FinanceEditor(initial: FinanceRecordEntity?, onDismiss: () -> Unit, onSave: (FinanceRecordEntity) -> Unit) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var direction by remember { mutableStateOf(initial?.direction ?: "درآمد") }
    var category by remember { mutableStateOf(initial?.category ?: "کمیسیون") }
    var amount by remember { mutableStateOf(initial?.amountToman?.takeIf { it > 0 }?.toString().orEmpty()) }
    var method by remember { mutableStateOf(initial?.method ?: "نقدی") }
    var party by remember { mutableStateOf(initial?.partyName.orEmpty()) }
    var due by remember { mutableStateOf(if ((initial?.dueAt ?: 0L) > 0) PersianUtils.formatJalaliDate(initial!!.dueAt) else "") }
    var status by remember { mutableStateOf(initial?.status ?: "در انتظار") }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    val now = System.currentTimeMillis()
    AlertDialog(onDismissRequest = onDismiss, confirmButton = {
        TextButton(onClick = {
            val dueParts = due.split("/").mapNotNull { PersianUtils.toEnglishDigits(it).trim().toIntOrNull() }
            val dueAt = if (dueParts.size == 3) PersianUtils.jalaliToMillis(dueParts[0], dueParts[1], dueParts[2]) else 0L
            onSave((initial ?: FinanceRecordEntity(agencyId = "agency-local-1", createdAt = now, createdBy = "owner-local-1")).copy(
                title = title.trim().ifBlank { "رکورد مالی" }, direction = direction, category = category,
                amountToman = PersianUtils.parseMoney(amount), method = method, partyName = party.trim(),
                dueAt = dueAt, status = status, notes = notes.trim(), updatedAt = now,
                paidAt = if (status == "پرداخت‌شده") (initial?.paidAt?.takeIf { it > 0 } ?: now) else 0L
            ))
        }) { Text("ذخیره") }
    }, dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
        title = { Text(if (initial == null) "ثبت رکورد مالی" else "ویرایش رکورد مالی") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { OutlinedTextField(title, { title = it }, label = { Text("عنوان") }, singleLine = true) }
                item { PickerField("نوع", listOf("درآمد" to "درآمد", "هزینه" to "هزینه"), direction) { direction = it } }
                item { PickerField("دسته", listOf("کمیسیون","اجاره دفتر","تبلیغات","حقوق","چک","اقساط","بیعانه","سایر").map { it to it }, category) { category = it } }
                item { OutlinedTextField(amount, { amount = it }, label = { Text("مبلغ (تومان)") }, singleLine = true) }
                item { PickerField("روش پرداخت", listOf("نقدی","کارت‌به‌کارت","انتقال بانکی","چک","اقساط").map { it to it }, method) { method = it } }
                item { OutlinedTextField(party, { party = it }, label = { Text("طرف حساب") }, singleLine = true) }
                item { OutlinedTextField(due, { due = it }, label = { Text("سررسید شمسی (مثلاً 1405/02/15)") }, singleLine = true) }
                item { PickerField("وضعیت", listOf("در انتظار","پرداخت‌شده","سررسید گذشته","لغو").map { it to it }, status) { status = it } }
                item { OutlinedTextField(notes, { notes = it }, label = { Text("یادداشت") }) }
            }
        })
}
