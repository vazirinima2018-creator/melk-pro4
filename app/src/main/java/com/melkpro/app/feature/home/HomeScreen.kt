package com.melkpro.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.common.PersianUtils
import com.melkpro.app.core.database.PropertyEntity
import com.melkpro.app.core.design.*

@Composable
fun HomeScreen(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    propertyCount: Int,
    customerCount: Int,
    netIncome: Long,
    reminderCount: Int,
    featured: List<PropertyEntity>,
    onOpenProperties: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenCommission: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenBackup: () -> Unit,
    onSelectProperty: (PropertyEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            MelkLogoMark(Modifier.size(46.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("ملک پرو", fontSize = 22.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
                Text("مدیریت حرفه‌ای بنگاه املاک (آفلاین)", fontSize = 11.sp, color = MelkProColors.TextSecondary)
            }
            DayNightToggle(isDark = isDark, onToggle = onToggleTheme)
        }
        Spacer(Modifier.height(18.dp))

        Surface(shape = RoundedCornerShape(24.dp), color = MelkProColors.PrimaryGreen, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    PremiumBadge("داشبورد مدیریتی")
                    Spacer(Modifier.height(8.dp))
                    Text("همه فایل‌ها، مشتری‌ها و معاملات در یک نگاه", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.OnPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("نسخه آفلاین — داده‌ها فقط روی همین دستگاه", fontSize = 11.sp, color = MelkProColors.OnPrimary.copy(alpha = 0.85f))
                }
                Icon(Icons.Rounded.Dashboard, contentDescription = null, tint = MelkProColors.OnPrimary.copy(alpha = 0.9f), modifier = Modifier.size(44.dp))
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader("خلاصه وضعیت", actionLabel = "بیشتر", onAction = onOpenMore)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(Icons.Rounded.Apartment, "املاک", PersianUtils.toPersianDigits(propertyCount.toString()), "فایل ثبت‌شده", onClick = onOpenProperties)
            StatTile(Icons.Rounded.Groups, "مشتریان", PersianUtils.toPersianDigits(customerCount.toString()), "سرنخ و مشتری", tint = MelkProColors.PrimaryDark, onClick = onOpenCustomers)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(Icons.Rounded.AccountBalanceWallet, "مانده مالی", PersianUtils.formatCompactToman(netIncome), "درآمد/هزینه تسویه‌شده", tint = MelkProColors.Gold, onClick = onOpenTransactions)
            StatTile(Icons.Rounded.NotificationsActive, "پیگیری/یادآور", PersianUtils.toPersianDigits(reminderCount.toString()), "مورد باز", tint = MelkProColors.HeartRed, onClick = onOpenCalendar)
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader("دسترسی سریع")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction(Icons.Rounded.Calculate, "کمیسیون ۱۴۰۵", onOpenCommission, Modifier.weight(1f))
            QuickAction(Icons.Rounded.CompareArrows, "مقایسه املاک", onOpenCompare, Modifier.weight(1f))
            QuickAction(Icons.Rounded.CalendarMonth, "تقویم/یادآور", onOpenCalendar, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction(Icons.Rounded.Backup, "پشتیبان‌گیری", onOpenBackup, Modifier.weight(1f))
            QuickAction(Icons.Rounded.Search, "جست‌وجوی سراسری", onOpenMore, Modifier.weight(1f))
            QuickAction(Icons.Rounded.Settings, "تنظیمات", onOpenMore, Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("آخرین فایل‌های ملکی", actionLabel = "همه", onAction = onOpenProperties)
        Spacer(Modifier.height(10.dp))
        val list = featured.take(5)
        if (list.isEmpty()) {
            MelkCard {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Apartment, contentDescription = null, tint = MelkProColors.TextSecondary, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("هنوز ملکی ثبت نشده", fontWeight = FontWeight.SemiBold, color = MelkProColors.TextPrimary)
                    Text("از تب املاک اولین فایل را ثبت کنید", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                }
            }
        } else {
            list.forEach { property ->
                PropertyRowCard(property = property, onClick = { onSelectProperty(property) })
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun QuickAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    MelkCard(modifier = modifier, onClick = onClick) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MelkProColors.PrimaryLight), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MelkProColors.PrimaryGreen)
            }
            Spacer(Modifier.height(8.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MelkProColors.TextPrimary)
        }
    }
}

@Composable
private fun PropertyRowCard(property: PropertyEntity, onClick: () -> Unit) {
    MelkCard(onClick = onClick) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(MelkProColors.PrimaryLight), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.HomeWork, contentDescription = null, tint = MelkProColors.PrimaryGreen)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(property.title, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary, maxLines = 1)
                Text("${property.district} • ${PersianUtils.toPersianDigits(property.areaSqm.toString())} متر", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                Text(
                    if (property.dealType == "اجاره") "رهن ${PersianUtils.formatCompactToman(property.depositToman)} / اجاره ${PersianUtils.formatCompactToman(property.rentToman)}"
                    else PersianUtils.formatToman(property.priceToman),
                    fontSize = 12.sp, color = MelkProColors.PrimaryGreen, fontWeight = FontWeight.SemiBold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                StatusPill(property.dealType)
                Spacer(Modifier.height(6.dp))
                Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = MelkProColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun StatusPill(text: String) {
    Surface(shape = RoundedCornerShape(50), color = MelkProColors.PrimaryLight) {
        Text(text, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 10.sp, color = MelkProColors.PrimaryGreen, fontWeight = FontWeight.Bold)
    }
}
