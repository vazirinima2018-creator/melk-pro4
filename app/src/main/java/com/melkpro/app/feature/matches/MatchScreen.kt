package com.melkpro.app.feature.matches

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.database.CustomerEntity
import com.melkpro.app.core.database.PropertyEntity
import com.melkpro.app.core.database.PropertyMatchEntity
import com.melkpro.app.core.design.EmptyState
import com.melkpro.app.core.design.MelkCard
import com.melkpro.app.core.design.MelkProColors

@Composable
fun MatchScreen(
    matches: List<PropertyMatchEntity>,
    properties: List<PropertyEntity>,
    customers: List<CustomerEntity>,
    onBack: () -> Unit
) {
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
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = MelkProColors.TextPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Text("تطبیق ملک و مشتری", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))

        if (matches.isEmpty()) {
            EmptyState(Icons.Rounded.Palette, "هیچ تطبیقی یافت نشد", "برای اجرای تطبیق، نیازهای مشتری و ملک‌های فعال را اضافه کنید")
            return@Column
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(matches, key = { it.id }) { m ->
                val prop = properties.firstOrNull { it.id == m.propertyId }
                val cust = customers.firstOrNull { it.id == m.customerId }
                MelkCard {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(prop?.title ?: m.propertyId, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                            Text(cust?.fullName ?: m.customerId, fontSize = 12.sp, color = MelkProColors.TextSecondary)
                            Text(
                                "امتیاز تطبیق: ${m.matchScore} از ۶  •  وضعیت: ${m.status}",
                                fontSize = 12.sp,
                                color = MelkProColors.PrimaryGreen
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
