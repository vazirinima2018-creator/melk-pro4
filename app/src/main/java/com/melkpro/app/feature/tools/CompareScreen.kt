package com.melkpro.app.feature.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CompareArrows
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
import com.melkpro.app.core.design.EmptyState
import com.melkpro.app.core.design.MelkCard
import com.melkpro.app.core.design.MelkProColors
import com.melkpro.app.core.design.PropertyArtwork

@Composable
fun CompareScreen(
    selected: List<PropertyEntity>,
    onBack: () -> Unit,
    onRemove: (PropertyEntity) -> Unit
) {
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
            Text("مقایسه املاک (${PersianUtils.toPersianDigits(selected.size.toString())}/۳)", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.height(14.dp))

        if (selected.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.CompareArrows,
                title = "هیچ ملکی برای مقایسه انتخاب نشده",
                subtitle = "از لیست املاک، دکمه مقایسه را روی حداکثر ۳ ملک بزنید"
            )
            return@Column
        }

        val cheapest = selected.minByOrNull { it.priceToman }
        val largest = selected.maxByOrNull { it.areaSqm }
        val bestPerSqm = selected.minByOrNull { it.priceToman / maxOf(1, it.areaSqm) }

        selected.forEach { prop ->
            MelkCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Column(Modifier.padding(14.dp)) {
                    PropertyArtwork(prop.propertyType, Modifier.fillMaxWidth().height(120.dp))
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(prop.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onRemove(prop) }) {
                            Text("حذف", fontSize = 12.sp, color = MelkProColors.HeartRed)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    CompareRow("نوع و معامله", "${prop.propertyType} • ${prop.dealType}")
                    CompareRow("قیمت", PersianUtils.formatToman(prop.priceToman), badge = if (cheapest?.id == prop.id) "ارزان‌ترین" else null)
                    CompareRow("متراژ", "${PersianUtils.toPersianDigits(prop.areaSqm.toString())} متر مربع", badge = if (largest?.id == prop.id) "بزرگ‌ترین" else null)
                    CompareRow("قیمت هر متر", PersianUtils.formatToman(prop.priceToman / maxOf(1, prop.areaSqm)), badge = if (bestPerSqm?.id == prop.id) "بهترین ارزش" else null)
                    CompareRow("خواب / سرویس", "${PersianUtils.toPersianDigits(prop.bedrooms.toString())} خواب • ${PersianUtils.toPersianDigits(prop.bathrooms.toString())} سرویس")
                    CompareRow("منطقه", prop.district)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CompareRow(label: String, value: String, badge: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = MelkProColors.TextSecondary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (badge != null) {
                Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(50), color = MelkProColors.PrimaryLight) {
                    Text(badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MelkProColors.PrimaryDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                }
                Spacer(Modifier.width(6.dp))
            }
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        }
    }
}
