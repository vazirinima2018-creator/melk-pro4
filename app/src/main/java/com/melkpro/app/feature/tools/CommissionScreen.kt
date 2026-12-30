package com.melkpro.app.feature.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.common.PersianUtils
import com.melkpro.app.core.design.MelkCard
import com.melkpro.app.core.design.MelkProColors
import com.melkpro.app.domain.finance.CommissionTariff

@Composable
fun CommissionScreen(
    onBack: () -> Unit,
    onSaveAsTransaction: (String, Long) -> Unit,
    initialSalePrice: Long = 0L,
    initialRahn: Long = 0L,
    initialRent: Long = 0L
) {
    var mode by remember {
        mutableStateOf(
            if (initialRent > 0L) CommissionTariff.DealMode.RENT
            else if (initialRahn > 0L && initialSalePrice == 0L) CommissionTariff.DealMode.FULL_RAHN
            else CommissionTariff.DealMode.SALE
        )
    }
    var salePrice by remember { mutableStateOf(if (initialSalePrice > 0L) initialSalePrice.toString() else "") }
    var rahn by remember { mutableStateOf(if (initialRahn > 0L) initialRahn.toString() else "") }
    var monthlyRent by remember { mutableStateOf(if (initialRent > 0L) initialRent.toString() else "") }

    val price = salePrice.replace(",", "").trim().toLongOrNull() ?: 0L
    val rahnVal = rahn.replace(",", "").trim().toLongOrNull() ?: 0L
    val rentVal = monthlyRent.replace(",", "").trim().toLongOrNull() ?: 0L
    val result = CommissionTariff.calculate(mode, price, rahnVal, rentVal)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = MelkProColors.TextPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Text("ماشین حساب کمیسیون ۱۴۰۵", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.height(14.dp))

        MelkCard {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "تعرفه مصوب اتحادیه مشاوران املاک • سال ${CommissionTariff.YEAR_FA}",
                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MelkProColors.PrimaryGreen
                )
                Spacer(Modifier.height(12.dp))
                CommissionTariff.DealMode.entries.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (mode == item) MelkProColors.PrimaryLight else MelkProColors.SurfaceAlt)
                            .clickable { mode = item }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = mode == item, onClick = { mode = item })
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(item.titleFa, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                            Text(item.descriptionFa, fontSize = 11.sp, color = MelkProColors.TextSecondary)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        MelkCard {
            Column(Modifier.padding(16.dp)) {
                Text("مبالغ معامله", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Spacer(Modifier.height(10.dp))
                if (mode == CommissionTariff.DealMode.SALE) {
                    TariffField("مبلغ خرید و فروش (تومان)", salePrice) { salePrice = it }
                } else {
                    if (mode != CommissionTariff.DealMode.RENT) {
                        TariffField("مبلغ رهن (تومان)", rahn) { rahn = it }
                    }
                    if (mode != CommissionTariff.DealMode.FULL_RAHN) {
                        TariffField("اجاره ماهانه (تومان)", monthlyRent) { monthlyRent = it }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        MelkCard {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, tint = MelkProColors.PrimaryGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("نتیجه محاسبه", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                }
                Spacer(Modifier.height(12.dp))
                ResultRow("فرمول", result.formulaFa)
                ResultRow("حق کمیسیون هر طرف", PersianUtils.formatToman(result.partyBase))
                ResultRow("مالیات ارزش افزوده هر طرف (۱۰٪)", PersianUtils.formatToman(result.partyVat))
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = MelkProColors.Border)
                ResultRow(
                    "قابل پرداخت توسط هر طرف",
                    PersianUtils.formatToman(result.partyTotal),
                    highlight = true
                )
                Spacer(Modifier.height(6.dp))
                ResultRow("جمع کل کمیسیون دو طرف", PersianUtils.formatToman(result.totalCommission))
                ResultRow("جمع مالیات دو طرف", PersianUtils.formatToman(result.totalVat))
                ResultRow("مبلغ کل معامله با کمیسیون و مالیات", PersianUtils.formatToman(result.grandTotal), bold = true)
            }
        }

        Spacer(Modifier.height(14.dp))
        if (result.grandTotal > 0L) {
            Button(
                onClick = {
                    onSaveAsTransaction(
                        "کمیسیون ${mode.titleFa} (تعرفه ۱۴۰۵)",
                        result.totalCommission + result.totalVat
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
            ) {
                Icon(Icons.Rounded.ReceiptLong, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("ثبت این کمیسیون در تراکنش‌ها", color = MelkProColors.OnPrimary, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "نکته: نرخ‌ها مطابق تعرفه رسمی سال ۱۴۰۵ اتحادیه مشاوران املاک است؛ مالیات ارزش افزوده ۱۰٪ بر سهم هر طرف محاسبه می‌شود و در صورت تغییر بخش‌نامه، قابل ویرایش است.",
            fontSize = 11.sp, color = MelkProColors.TextSecondary, lineHeight = 18.sp
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TariffField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
private fun ResultRow(label: String, value: String, highlight: Boolean = false, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            fontSize = 12.sp,
            color = if (highlight) MelkProColors.PrimaryDark else MelkProColors.TextSecondary,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            value,
            fontSize = if (highlight) 14.sp else 12.sp,
            fontWeight = if (highlight || bold) FontWeight.Black else FontWeight.Bold,
            color = if (highlight || bold) MelkProColors.PrimaryGreen else MelkProColors.TextPrimary
        )
    }
}
