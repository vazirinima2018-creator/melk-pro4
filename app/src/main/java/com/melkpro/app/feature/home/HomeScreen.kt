package com.melkpro.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.common.PersianUtils
import com.melkpro.app.core.design.MelkProColors

@Composable
fun HomeScreen(
    propertyCount: Int,
    customerCount: Int,
    transactionCount: Int,
    reminderCount: Int,
    onOpenProperties: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenMore: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text("ملک پرو", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        Text(" برنامه‌ریز آفلاین املاک", fontSize = 13.sp, color = MelkProColors.TextSecondary)
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("املاک", propertyCount, Modifier.weight(1f), onOpenProperties)
            StatCard("مشتریان", customerCount, Modifier.weight(1f), onOpenCustomers)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("تراکنش‌ها", transactionCount, Modifier.weight(1f), onOpenTransactions)
            StatCard("یادآورها", reminderCount, Modifier.weight(1f), onOpenMore)
        }
        Spacer(Modifier.height(22.dp))
        Surface(shape = RoundedCornerShape(20.dp), color = MelkProColors.Surface, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("دسترسی سریع", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Spacer(Modifier.height(12.dp))
                QuickAction("مدیریت املاک و ثبت ملک جدید", onOpenProperties)
                QuickAction("مدیریت مشتریان و املاک پیشنهادی", onOpenCustomers)
                QuickAction("ثبت درآمد و هزینه", onOpenTransactions)
                QuickAction("یادآورها و تنظیمات", onOpenMore)
            }
        }
        Spacer(Modifier.height(20.dp))
        Surface(shape = RoundedCornerShape(20.dp), color = MelkProColors.PrimaryLight, modifier = Modifier.fillMaxWidth()) {
            Text(
                "تمام داده‌ها به‌صورت محلی روی گوشی ذخیره می‌شوند و برای کار به اینترنت نیازی نیست.",
                fontSize = 13.sp, color = MelkProColors.PrimaryDark,
                modifier = Modifier.padding(16.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StatCard(title: String, count: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MelkProColors.Surface,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(PersianUtils.toPersianDigits(count.toString()), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MelkProColors.PrimaryGreen)
            Spacer(Modifier.height(4.dp))
            Text(title, fontSize = 13.sp, color = MelkProColors.TextSecondary)
        }
    }
}

@Composable
private fun QuickAction(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("•", fontSize = 18.sp, color = MelkProColors.PrimaryGreen)
        Spacer(Modifier.width(10.dp))
        Text(label, fontSize = 14.sp, color = MelkProColors.TextPrimary)
    }
}
