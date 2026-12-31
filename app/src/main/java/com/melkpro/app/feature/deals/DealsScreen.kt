package com.melkpro.app.feature.deals

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.melkpro.app.core.database.*
import com.melkpro.app.core.design.*

val dealStages = listOf("ایجاد پرونده","مذاکره","بازدید","توافق اولیه","آماده‌سازی قرارداد","امضای قرارداد","تسویه","تحویل ملک","مختومه")

@Composable
fun DealsScreen(
    deals: List<DealEntity>,
    properties: List<PropertyEntity>,
    customers: List<CustomerEntity>,
    onBack: () -> Unit,
    onSave: (DealEntity) -> Unit,
    onSetStage: (DealEntity, String) -> Unit,
    onDelete: (DealEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var stageFilter by remember { mutableStateOf("همه") }
    var showAdd by remember { mutableStateOf(false) }
    var edit by remember { mutableStateOf<DealEntity?>(null) }
    val q = PersianUtils.normalize(query)
    val filtered = deals.filter { d ->
        (stageFilter == "همه" || d.stage == stageFilter) &&
        (q.isBlank() || listOf(d.buyerName,d.sellerName,d.notes,d.paymentTerms,d.stage).any { PersianUtils.normalize(it).contains(q) })
    }

    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = MelkProColors.TextPrimary)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("معاملات و قراردادها", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
                Text("${PersianUtils.toPersianDigits(filtered.size.toString())} پرونده", fontSize = 12.sp, color = MelkProColors.TextSecondary)
            }
            IconButton(onClick = { edit = null; showAdd = true }, modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.PrimaryGreen)) {
                Icon(Icons.Rounded.Add, contentDescription = "معامله جدید", tint = MelkProColors.OnPrimary)
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("جستجو در معاملات...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) }, singleLine = true, shape = RoundedCornerShape(16.dp))
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("همه") + dealStages) { s ->
                FilterChip(selected = stageFilter == s, onClick = { stageFilter = s }, label = { Text(s, fontSize = 11.sp) })
            }
        }
        Spacer(Modifier.height(10.dp))
        if (filtered.isEmpty()) {
            EmptyState(Icons.Rounded.Handshake, "پرونده معامله‌ای یافت نشد", "با دکمه + معامله جدید ثبت کنید")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { deal ->
                    val prop = properties.firstOrNull { it.id == deal.propertyId }
                    val cust = customers.firstOrNull { it.id == deal.customerId }
                    MelkCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(prop?.title ?: "معامله بدون ملک", fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                                    Text("خریدار/مستأجر: ${deal.buyerName.ifBlank { cust?.fullName ?: "—" }}", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                                    Text("فروشنده/موجر: ${deal.sellerName.ifBlank { "—" }}", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                                }
                                StatusPill(deal.stage)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("مبلغ: ${PersianUtils.formatToman(deal.amountToman)}", fontSize = 12.sp, color = MelkProColors.PrimaryGreen, fontWeight = FontWeight.SemiBold)
                                Text("کمیسیون: ${PersianUtils.formatToman(deal.commissionToman)}", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                            }
                            if (deal.notes.isNotBlank()) Text(deal.notes, fontSize = 11.sp, color = MelkProColors.TextSecondary, maxLines = 2)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(onClick = {
                                    val next = dealStages.getOrNull((dealStages.indexOf(deal.stage) + 1).coerceAtMost(dealStages.lastIndex)) ?: deal.stage
                                    onSetStage(deal, next)
                                }, label = { Text("مرحله بعد") })
                                AssistChip(onClick = { edit = deal; showAdd = true }, label = { Text("ویرایش") })
                                AssistChip(onClick = { onDelete(deal) }, label = { Text("حذف", color = MelkProColors.HeartRed) })
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }

    if (showAdd) {
        DealEditorDialog(
            initial = edit,
            properties = properties,
            customers = customers,
            onDismiss = { showAdd = false },
            onSave = { onSave(it); showAdd = false }
        )
    }
}

@Composable
private fun StatusPill(text: String) {
    Surface(shape = RoundedCornerShape(50), color = MelkProColors.PrimaryLight) {
        Text(text, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), fontSize = 10.sp, color = MelkProColors.PrimaryGreen, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DealEditorDialog(initial: DealEntity?, properties: List<PropertyEntity>, customers: List<CustomerEntity>, onDismiss: () -> Unit, onSave: (DealEntity) -> Unit) {
    var propertyId by remember { mutableStateOf(initial?.propertyId ?: properties.firstOrNull()?.id.orEmpty()) }
    var customerId by remember { mutableStateOf(initial?.customerId ?: customers.firstOrNull()?.id.orEmpty()) }
    var buyer by remember { mutableStateOf(initial?.buyerName.orEmpty()) }
    var seller by remember { mutableStateOf(initial?.sellerName.orEmpty()) }
    var amount by remember { mutableStateOf(initial?.amountToman?.takeIf { it > 0 }?.toString().orEmpty()) }
    var earnest by remember { mutableStateOf(initial?.earnestToman?.takeIf { it > 0 }?.toString().orEmpty()) }
    var commission by remember { mutableStateOf(initial?.commissionToman?.takeIf { it > 0 }?.toString().orEmpty()) }
    var share by remember { mutableStateOf(initial?.consultantShareToman?.takeIf { it > 0 }?.toString().orEmpty()) }
    var terms by remember { mutableStateOf(initial?.paymentTerms.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var stage by remember { mutableStateOf(initial?.stage ?: dealStages.first()) }
    val now = System.currentTimeMillis()

    AlertDialog(onDismissRequest = onDismiss, confirmButton = {
        TextButton(onClick = {
            onSave(
                (initial ?: DealEntity(agencyId = "agency-local-1", createdAt = now, createdBy = "owner-local-1")).copy(
                    propertyId = propertyId, customerId = customerId, buyerName = buyer.trim(), sellerName = seller.trim(),
                    amountToman = PersianUtils.parseMoney(amount), earnestToman = PersianUtils.parseMoney(earnest),
                    commissionToman = PersianUtils.parseMoney(commission), consultantShareToman = PersianUtils.parseMoney(share),
                    paymentTerms = terms.trim(), notes = notes.trim(), stage = stage, updatedAt = now,
                    consultantId = "owner-local-1"
                )
            )
        }) { Text("ذخیره") }
    }, dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
        title = { Text(if (initial == null) "پرونده معامله جدید" else "ویرایش معامله") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { PickerField("ملک", properties.map { it.id to it.title }, propertyId) { propertyId = it } }
                item { PickerField("مشتری", customers.map { it.id to it.fullName }, customerId) { customerId = it } }
                item { OutlinedTextField(buyer, { buyer = it }, label = { Text("نام خریدار/مستأجر") }, singleLine = true) }
                item { OutlinedTextField(seller, { seller = it }, label = { Text("نام فروشنده/موجر") }, singleLine = true) }
                item { OutlinedTextField(amount, { amount = it }, label = { Text("مبلغ معامله (تومان)") }, singleLine = true) }
                item { OutlinedTextField(earnest, { earnest = it }, label = { Text("بیعانه (تومان)") }, singleLine = true) }
                item { OutlinedTextField(commission, { commission = it }, label = { Text("کمیسیون کل (تومان)") }, singleLine = true) }
                item { OutlinedTextField(share, { share = it }, label = { Text("سهم مشاور (تومان)") }, singleLine = true) }
                item { OutlinedTextField(terms, { terms = it }, label = { Text("شرایط پرداخت") }) }
                item { PickerField("مرحله", dealStages.map { it to it }, stage) { stage = it } }
                item { OutlinedTextField(notes, { notes = it }, label = { Text("توضیحات/شروط") }) }
            }
        })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerField(label: String, options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second ?: "انتخاب کنید"
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(value = selectedLabel, onValueChange = {}, readOnly = true, label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth())
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (v, l) ->
                DropdownMenuItem(text = { Text(l) }, onClick = { onSelect(v); expanded = false })
            }
        }
    }
}
