package com.melkpro.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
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
                Text("ملک پرو", fontSize = 21.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
                Text("هوشمندترین دستیار آفلاین املاک", fontSize = 11.sp, color = MelkProColors.TextSecondary)
            }
            DayNightToggle(isDark = isDark, onToggle = onToggleTheme)
        }
        Spacer(Modifier.height(18.dp))

        // Brand banner styled after the reference emerald action surface
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MelkProColors.PrimaryGreen,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    PremiumBadge("نسخه ۱۴۰۵ • کامل‌ترین نسخه")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "همه املاک، مشتریان و کمیسیون‌ها در یک جا",
                        fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.OnPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "بدون اینترنت • بدون محدودیت • پشتیبان‌گیر داخلی",
                        fontSize = 11.sp, color = MelkProColors.OnPrimary.copy(alpha = 0.8f)
                    )
                }
                Icon(
                    Icons.Rounded.Handshake,
                    contentDescription = null,
                    tint = MelkProColors.OnPrimary.copy(alpha = 0.9f),
                    modifier = Modifier.size(46.dp)
                )
            }
        }
        Spacer(Modifier.height(18.dp))

        SectionHeader("داشبورد", "آمار لحظه‌ای بنگاه")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(Icons.Rounded.Apartment, "املاک", PersianUtils.toPersianDigits(propertyCount.toString()), onClick = onOpenProperties)
            StatTile(Icons.Rounded.Groups, "مشتریان", PersianUtils.toPersianDigits(customerCount.toString()), tint = MelkProColors.Gold, onClick = onOpenCustomers)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(Icons.Rounded.TrendingUp, "مانده مالی", PersianUtils.formatToman(netIncome), tint = MelkProColors.Success, onClick = onOpenTransactions)
            StatTile(Icons.Rounded.NotificationsActive, "یادآورها", PersianUtils.toPersianDigits(reminderCount.toString()), tint = MelkProColors.HeartRed, onClick = onOpenCalendar)
        }
        Spacer(Modifier.height(20.dp))

        SectionHeader("ابزارهای حرفه‌ای", "قابلیت‌هایی که هیچ اپ مشابهی ندارد")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ToolTile(Icons.Rounded.Calculate, "کمیسیون ۱۴۰۵", MelkProColors.PrimaryGreen, onOpenCommission, Modifier.weight(1f))
            ToolTile(Icons.Rounded.CompareArrows, "مقایسه املاک", MelkProColors.Gold, onOpenCompare, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ToolTile(Icons.Rounded.CalendarMonth, "تقویم بازدید", MelkProColors.Success, onOpenCalendar, Modifier.weight(1f))
            ToolTile(Icons.Rounded.Backup, "پشتیبان‌گیری", MelkProColors.PrimaryDark, onOpenBackup, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))

        SectionHeader("املاک برجسته", "جدیدترین فایل‌ها", "مشاهده همه", onOpenProperties)
        Spacer(Modifier.height(10.dp))
        if (featured.isEmpty()) {
            EmptyState(Icons.Rounded.Apartment, "هنوز ملکی ثبت نشده", "از تب املاک، ملک جدید اضافه کنید")
        } else {
            featured.take(4).forEach { prop ->
                MelkCard(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    onClick = { onSelectProperty(prop) }
                ) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        PropertyArtwork(prop.propertyType, Modifier.size(76.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(prop.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary, maxLines = 1)
                            Text(prop.district, fontSize = 11.sp, color = MelkProColors.TextSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text(PersianUtils.formatToman(prop.priceToman), fontSize = 13.sp, fontWeight = FontWeight.Black, color = MelkProColors.PrimaryGreen)
                        }
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = MelkProColors.TextSecondary)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ToolTile(
    icon: ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MelkCard(modifier = modifier.clickable(onClick = onClick)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        }
    }
}
