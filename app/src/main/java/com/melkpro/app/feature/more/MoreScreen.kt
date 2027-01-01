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
    onOpenDeals: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenStaff: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenMatches: () -> Unit,
    onOpenFollowUps: () -> Unit,
    onOpenContracts: () -> Unit,
    userName: String,
    userRole: String,
    onLogout: () -> Unit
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
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = MelkProColors.TextPrimary)
            }
            Spacer(Modifier.width(10.dp))
            Text("بیشتر و تنظیمات", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
            DayNightToggle(isDark = isDark, onToggle = onToggleTheme)
        }
        Spacer(Modifier.height(16.dp))

        MelkCard {
            Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleTheme).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(MelkProColors.PrimaryLight), contentAlignment = Alignment.Center) {
                    Icon(if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode, contentDescription = null, tint = MelkProColors.PrimaryGreen)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("حالت شب / روز", fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                    Text(if (isDark) "حالت شب فعال است" else "حالت روز فعال است", fontSize = 12.sp, color = MelkProColors.TextSecondary)
                }
                Switch(checked = isDark, onCheckedChange = { onToggleTheme() })
            }
        }

        Spacer(Modifier.height(18.dp))
        MelkCard {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(MelkProColors.PrimaryLight), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MelkProColors.PrimaryGreen)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(userName, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                    Text(userRole, fontSize = 12.sp, color = MelkProColors.TextSecondary)
                }
                TextButton(onClick = onLogout) {
                    Text("خروج", color = MelkProColors.HeartRed, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader("ماژول‌های اصلی")
        Spacer(Modifier.height(10.dp))
        MenuRow(Icons.Rounded.Search, "جست‌وجوی سراسری", "املاک، مشتریان، معاملات، اسناد", onOpenSearch)
        MenuRow(Icons.Rounded.Handshake, "معاملات و قراردادها", "پرونده معامله، مراحل، کمیسیون", onOpenDeals)
        MenuRow(Icons.Rounded.AccountBalanceWallet, "مالی و حسابداری", "درآمد، هزینه، چک، اقساط، کمیسیون", onOpenFinance)
        MenuRow(Icons.Rounded.CheckCircle, "پیگیری‌ها و وظایف", "وظیفه، سررسید، وضعیت انجام", onOpenTasks)
        MenuRow(Icons.Rounded.Description, "اسناد و مدارک", "سند، قرارداد، فایل و قفل سند", onOpenDocuments)
        MenuRow(Icons.Rounded.BarChart, "گزارش‌های مدیریتی", "عملکرد فروش، مالی، پیگیری", onOpenReports)
        MenuRow(Icons.Rounded.Groups, "مشاوران، نقش‌ها و تیم", "کاربر، تیم/شعبه، هدف فروش", onOpenStaff)
        MenuRow(Icons.Rounded.ReceiptLong, "تراکنش‌ها و صندوق", "درآمد و هزینه ثبت‌شده", onOpenTransactions)
        MenuRow(Icons.Rounded.Assignment, "قراردادهای رسمی", "ثبت و پیگیری وضعیت قرارداد", onOpenContracts)
        MenuRow(Icons.Rounded.PhoneInTalk, "پیگیری مشتریان", "یادداشت تماس و پیگیری سررسید", onOpenFollowUps)
        MenuRow(Icons.Rounded.AutoFixHigh, "تطبیق ملک و مشتری", "محاسبه امتیاز تطبیق بر اساس نیاز (آفلاین)", onOpenMatches)

        Spacer(Modifier.height(18.dp))
        SectionHeader("ابزارها")
        Spacer(Modifier.height(10.dp))
        MenuRow(Icons.Rounded.Build, "ابزارهای تخصصی املاک", "ماشین‌حساب، تبدیل، فرم و چک‌لیست", onOpenTools)
        MenuRow(Icons.Rounded.Calculate, "ماشین‌حساب کمیسیون ۱۴۰۵", "خرید/فروش، رهن‌واجاره، تمدید", onOpenCommission)
        MenuRow(Icons.Rounded.CompareArrows, "مقایسه املاک", "مقایسه تا ۳ ملک کنار هم", onOpenCompare)
        MenuRow(Icons.Rounded.CalendarMonth, "تقویم و یادآورها", "${PersianUtils.toPersianDigits(pending.toString())} یادآور فعال", onOpenCalendar)
        MenuRow(Icons.Rounded.Backup, "پشتیبان‌گیری / بازیابی", "خروجی JSON کامل آفلاین", onOpenBackup)

        Spacer(Modifier.height(18.dp))
        SectionHeader("امنیت و تنظیمات")
        Spacer(Modifier.height(10.dp))
        MenuRow(Icons.Rounded.Lock, if (isPinEnabled) "تغییر/حذف قفل PIN" else "فعال‌سازی قفل PIN",
            if (isPinEnabled) "رمز ورود فعال است" else "محافظت از ورود به برنامه", onClick = { showPinDialog = true })
        MenuRow(Icons.Rounded.Settings, "تنظیمات بنگاه", "نام بنگاه، مدیر، تلفن، آدرس", onOpenSettings)

        Spacer(Modifier.height(18.dp))
        SectionHeader("خلاصه داده‌ها")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryChip("املاک", PersianUtils.toPersianDigits(propertyCount.toString()), Modifier.weight(1f))
            SummaryChip("مشتریان", PersianUtils.toPersianDigits(customerCount.toString()), Modifier.weight(1f))
            SummaryChip("یادآور", PersianUtils.toPersianDigits(pending.toString()), Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader("دسترسی نقش‌ها (نمایشی)")
        Spacer(Modifier.height(10.dp))
        RbacRow("مالک / مدیر", "دسترسی کامل به همه بخش‌ها")
        RbacRow("مشاور", "املاک، مشتریان، پیگیری، قرارداد")
        RbacRow("حسابدار / منشی", "مالی، اسناد، گزارش و پیگیری")

        Spacer(Modifier.height(14.dp))
        Text("ملک پرو — نسخه آفلاین ۱.۰.۴", fontSize = 11.sp, color = MelkProColors.TextSecondary, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(28.dp))
    }

    if (showPinDialog) {
        PinDialog(isPinEnabled = isPinEnabled, onDismiss = { showPinDialog = false }, onEnable = { onEnablePin(it); showPinDialog = false },
            onVerify = onVerifyPin, onDisable = { onDisablePin(); showPinDialog = false })
    }
}

@Composable
private fun MenuRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    MelkCard(Modifier.fillMaxWidth().padding(bottom = 10.dp), onClick = onClick) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MelkProColors.PrimaryLight), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MelkProColors.PrimaryGreen)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Text(subtitle, fontSize = 11.sp, color = MelkProColors.TextSecondary)
            }
            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = MelkProColors.TextSecondary)
        }
    }
}

@Composable
private fun SummaryChip(label: String, value: String, modifier: Modifier = Modifier) {
    MelkCard(modifier = modifier) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontWeight = FontWeight.Black, fontSize = 18.sp, color = MelkProColors.PrimaryGreen)
            Text(label, fontSize = 11.sp, color = MelkProColors.TextSecondary)
        }
    }
}

@Composable
private fun RbacRow(role: String, desc: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MelkProColors.PrimaryGreen, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(role, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
        Text(desc, fontSize = 10.sp, color = MelkProColors.TextSecondary)
    }
}

@Composable
private fun PinDialog(isPinEnabled: Boolean, onDismiss: () -> Unit, onEnable: (String) -> Unit, onVerify: (String) -> Boolean, onDisable: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var oldPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = onDismiss, confirmButton = {
        TextButton(onClick = {
            if (isPinEnabled) {
                if (!onVerify(oldPin)) { error = "PIN فعلی اشتباه است"; return@TextButton }
                if (pin.length < 4) { error = "PIN باید حداقل ۴ رقم باشد"; return@TextButton }
                if (pin != confirm) { error = "تکرار PIN یکسان نیست"; return@TextButton }
                onEnable(pin)
            } else {
                if (pin.length < 4) { error = "PIN باید حداقل ۴ رقم باشد"; return@TextButton }
                if (pin != confirm) { error = "تکرار PIN یکسان نیست"; return@TextButton }
                onEnable(pin)
            }
        }) { Text("ذخیره") }
    }, dismissButton = {
        Row {
            if (isPinEnabled) TextButton(onClick = { if (onVerify(oldPin)) onDisable() else error = "برای حذف، PIN فعلی را وارد کنید" }) { Text("حذف PIN", color = MelkProColors.HeartRed) }
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    }, title = { Text(if (isPinEnabled) "مدیریت قفل PIN" else "فعال‌سازی قفل PIN") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isPinEnabled) OutlinedTextField(oldPin, { oldPin = it.filter(Char::isDigit).take(8) }, label = { Text("PIN فعلی") }, singleLine = true)
            OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(8) }, label = { Text("PIN جدید") }, singleLine = true)
            OutlinedTextField(confirm, { confirm = it.filter(Char::isDigit).take(8) }, label = { Text("تکرار PIN جدید") }, singleLine = true)
            if (error != null) Text(error!!, color = MelkProColors.HeartRed, fontSize = 12.sp)
        }
    })
}
