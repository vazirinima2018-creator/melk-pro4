package com.melkpro.app.feature.transactions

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
import com.melkpro.app.core.database.TransactionEntity
import com.melkpro.app.core.design.MelkProColors

@Composable
fun TransactionsScreen(
    transactions: List<TransactionEntity>,
    onBack: () -> Unit,
    onAdd: (String, String, Long) -> Unit,
    onDelete: (TransactionEntity) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val income = transactions.filter { it.type == "درآمد" }.sumOf { it.amountToman }
    val expense = transactions.filter { it.type == "هزینه" }.sumOf { it.amountToman }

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
            Text("تراکنش‌ها", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.height(14.dp))
        Surface(shape = RoundedCornerShape(20.dp), color = MelkProColors.Surface, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                SummaryRow("کل درآمد", PersianUtils.formatToman(income), MelkProColors.PrimaryGreen)
                Spacer(Modifier.height(8.dp))
                SummaryRow("کل هزینه", PersianUtils.formatToman(expense), MelkProColors.HeartRed)
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                SummaryRow("مانده", PersianUtils.formatToman(income - expense), MelkProColors.TextPrimary)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { showAdd = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
            ) { Text("＋ تراکنش جدید", color = Color.White) }
        }
        Spacer(Modifier.height(10.dp))

        if (transactions.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("تراکنشی ثبت نشده است", color = MelkProColors.TextSecondary, fontSize = 14.sp)
            }
            return@Column
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            items(transactions, key = { it.id }) { item ->
                Surface(shape = RoundedCornerShape(16.dp), color = MelkProColors.Surface, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MelkProColors.TextPrimary)
                            Text(
                                "${item.type}  •  ${PersianUtils.formatJalaliDate(item.occurredAt)}",
                                fontSize = 12.sp, color = MelkProColors.TextSecondary
                            )
                            Text(
                                (if (item.type == "هزینه") "− " else "+ ") + PersianUtils.formatToman(item.amountToman),
                                fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                color = if (item.type == "هزینه") MelkProColors.HeartRed else MelkProColors.PrimaryGreen
                            )
                        }
                        IconButton(onClick = { onDelete(item) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف تراکنش", tint = MelkProColors.TextSecondary)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showAdd) {
        AddTransactionDialog(
            onDismiss = { showAdd = false },
            onConfirm = { title, type, amount ->
                onAdd(title, type, amount)
                showAdd = false
            }
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String, color: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = MelkProColors.TextSecondary)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("درآمد") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت تراکنش جدید") },
        text = {
            Column {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("عنوان *") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("درآمد", "هزینه").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("مبلغ (تومان) *") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = amount.replace(",", "").trim().toLongOrNull()
                if (title.isBlank() || parsed == null || parsed <= 0L) {
                    error = "عنوان و مبلغ معتبر وارد کنید"
                    return@TextButton
                }
                onConfirm(title, type, parsed)
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
