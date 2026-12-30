package com.melkpro.app.feature.more

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.common.PersianUtils
import com.melkpro.app.core.database.ReminderEntity
import com.melkpro.app.core.design.*
import com.melkpro.app.domain.permission.RbacPolicy
import com.melkpro.app.domain.permission.RoleCode

@Composable
fun MoreScreen(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    isPinEnabled: Boolean,
    onEnablePin: (String) -> Unit,
    onVerifyPin: (String) -> Boolean,
    onDisablePin: () -> Unit,
    reminders: List<ReminderEntity>,
    propertyCount: Int,
    customerCount: Int,
    onBack: () -> Unit,
    onOpenCommission: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenFollowUps: () -> Unit,
    onOpenContracts: () -> Unit,
    onOpenMatches: () -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    val pending = reminders.count { !it.isCompleted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = MelkProColors.TextPrimary)
            }
            Spacer(Modifier.width(10.dp))
            Text("بیشتر و تنظیمات", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
            DayNightToggle(isDark = isDark, onToggle = onToggleTheme)
        }
        Spacer(Modifier.height(16.dp))

        // Day / Night switch card
        MelkCard {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleTheme).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(46.dp).clip(CircleShape).background(MelkProColors.PrimaryLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = MelkProColors.PrimaryGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("حالت شب و روز", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                    Text(
                        if (isDark) "حالت شب فعال است • برای روز کلیک کنید" else "حالت روز فعال است • برای شب کلیک کنید",
                        fontSize = 12.sp, color = MelkProColors.TextSecondary
                    )
                }
                Switch(checked = isDark, onCheckedChange = { onToggleTheme() })
            }
        }
        Spacer(Modifier.height(16.dp))

        SectionHeader("ابزارهای تخصصی", "همه قابلیت‌ها آفلاین کار می‌کنند")
        Spacer(Modifier.height(8.dp))
        MoreToolRow(Icons.Rounded.Calculate, "ماشین حساب کمیسیون ۱۴۰۵", "تعرفه رسمی خرید، فروش، رهن و اجاره + مالیات", MelkProColors.PrimaryGreen, onOpenCommission)
        MoreToolRow(Icons.Rounded.CalendarMonth, "تقویم بازدید و یادآور", "${PersianUtils.toPersianDigits(pending.toString())} یادآور در انتظار", MelkProColors.Success, onOpenCalendar)
        MoreToolRow(Icons.Rounded.CompareArrows, "مقایسه هوشمند املاک", "مقایسه قیمت، متراژ و ارزش هر متر تا ۳ ملک", MelkProColors.Gold, onOpenCompare)
        MoreToolRow(Icons.Rounded.Backup, "پشتیبان‌گیری از داده‌ها", "ذخیره فایل JSON کامل در پوشه Downloads", MelkProColors.PrimaryDark, onOpenBackup)
        MoreToolRow(
            Icons.Rounded.Person,
            "پیگیری‌های عقب‌افتاده",
            "پیگیری مشتریان با وضعیت در انتظار",
            MelkProColors.HeartRed,
            onOpenFollowUps
        )
        MoreToolRow(
            Icons.Rounded.Description,
            "قراردادها",
            "مدیریت قراردادها و وضعیت امضا/بستن",
            MelkProColors.Gold,
            onOpenContracts
        )
        MoreToolRow(
            Icons.Rounded.Palette,
            "تطبیق ملک و مشتری",
            "محاسبه و ذخیره تطبیق‌های محلی",
            MelkProColors.Success,
            onOpenMatches
        )
        MoreToolRow(
            Icons.Rounded.Lock,
            if (isPinEnabled) "قفل امنیتی فعال (PIN)" else "فعال‌سازی قفل امنیتی (PIN)",
            "محافظت از داده‌های بنگاه با رمز ۴ رقمی",
            MelkProColors.HeartRed,
            { showPinDialog = true }
        )
        Spacer(Modifier.height(16.dp))

        MelkCard {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PremiumBadge("تعرفه رسمی ۱۴۰۵")
                    Spacer(Modifier.width(8.dp))
                    Text("جدول حق کمیسیون", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                }
                Spacer(Modifier.height(12.dp))
                TariffLine("خرید و فروش", "۰٫۵٪ از مبلغ معامله از هر طرف")
                TariffLine("رهن و اجاره", "۲۵٪ اجاره ماهانه از هر طرف")
                TariffLine("رهن کامل", "۰٫۵٪ از مبلغ رهن از هر طرف")
                TariffLine("تمدید اجاره", "۱۲٫۵٪ اجاره ماهانه از هر طرف")
                TariffLine("مالیات ارزش افزوده", "۱۰٪ بر حق کمیسیون هر طرف")
                Spacer(Modifier.height(8.dp))
                Text(
                    "برای محاسبه دقیق مبلغ به تومان، از «ماشین حساب کمیسیون ۱۴۰۵» استفاده کنید.",
                    fontSize = 11.sp, color = MelkProColors.TextSecondary, lineHeight = 18.sp
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        MelkCard {
            Column(Modifier.padding(16.dp)) {
                Text("درباره ملک پرو", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text("نسخه ۱٫۰٫۳  •  کاملاً آفلاین  •  سال ۱۴۰۵", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                Text(
                    "املاک: ${PersianUtils.toPersianDigits(propertyCount.toString())}  •  مشتریان: ${PersianUtils.toPersianDigits(customerCount.toString())}  •  یادآورها: ${PersianUtils.toPersianDigits(pending.toString())}",
                    fontSize = 12.sp, color = MelkProColors.TextSecondary
                )
                Text("نقش فعال: ${RoleCode.OWNER.titleFa}", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                Text(
                    "ثبت ملک و مشتری: ${if (RbacPolicy.can(RoleCode.OWNER, "properties:write")) "فعال" else "غیرفعال"}",
                    fontSize = 11.sp, color = MelkProColors.TextSecondary
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showPinDialog) {
        PinDialog(
            isPinEnabled = isPinEnabled,
            onDismiss = { showPinDialog = false },
            onEnable = { pin ->
                onEnablePin(pin)
                showPinDialog = false
            },
            onVerify = onVerifyPin,
            onDisable = {
                onDisablePin()
                showPinDialog = false
            }
        )
    }
}

@Composable
private fun MoreToolRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    MelkCard(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), onClick = onClick) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Text(subtitle, fontSize = 11.sp, color = MelkProColors.TextSecondary)
            }
            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = MelkProColors.TextSecondary)
        }
    }
}

@Composable
private fun TariffLine(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, fontSize = 11.sp, color = MelkProColors.PrimaryDark, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PinDialog(
    isPinEnabled: Boolean,
    onDismiss: () -> Unit,
    onEnable: (String) -> Unit,
    onVerify: (String) -> Boolean,
    onDisable: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isPinEnabled) "غیرفعال‌سازی قفل" else "تنظیم رمز ۴ رقمی") },
        text = {
            Column {
                Text(
                    if (isPinEnabled) "رمز فعلی را وارد کنید" else "رمز ۴ رقمی دلخواه وارد کنید",
                    fontSize = 12.sp, color = MelkProColors.TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text("PIN") },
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
                if (pin.length != 4) {
                    error = "رمز باید ۴ رقم باشد"
                    return@TextButton
                }
                if (isPinEnabled) {
                    if (!onVerify(pin)) {
                        error = "رمز اشتباه است"
                        return@TextButton
                    }
                    onDisable()
                } else {
                    onEnable(pin)
                }
            }) { Text("تأیید") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
