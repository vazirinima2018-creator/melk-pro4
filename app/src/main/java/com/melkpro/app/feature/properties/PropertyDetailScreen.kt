package com.melkpro.app.feature.properties

import android.content.Intent
import android.net.Uri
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.common.PersianUtils
import com.melkpro.app.core.database.PropertyEntity
import com.melkpro.app.core.design.*

@Composable
fun PropertyDetailScreen(
    property: PropertyEntity,
    agencyName: String,
    isComparing: Boolean,
    onBack: () -> Unit,
    onScheduleVisit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleCompare: () -> Unit,
    onCalculateCommission: () -> Unit,
    visitMessage: String? = null
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = MelkProColors.Background,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MelkProColors.Surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = onScheduleVisit,
                    colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Icon(Icons.Rounded.EventNote, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("زمان‌بندی بازدید", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.OnPrimary)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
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
                Text("جزئیات ملک", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
                IconButton(
                    onClick = {
                        val shareText = "${property.title}\n${property.dealType} • ${property.propertyType}\n" +
                            "${PersianUtils.formatToman(property.priceToman)}\n" +
                            "${PersianUtils.toPersianDigits(property.areaSqm.toString())} متر • ${property.district}\n$agencyName"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching { context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری ملک")) }
                    },
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "اشتراک‌گذاری", tint = MelkProColors.PrimaryGreen)
                }
                IconButton(
                    onClick = onToggleCompare,
                    modifier = Modifier.size(44.dp).clip(CircleShape)
                        .background(if (isComparing) MelkProColors.PrimaryGreen else MelkProColors.Surface)
                ) {
                    Icon(
                        Icons.Rounded.CompareArrows,
                        contentDescription = "مقایسه",
                        tint = if (isComparing) MelkProColors.OnPrimary else MelkProColors.PrimaryGreen
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (visitMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MelkProColors.PrimaryLight,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Text(
                        visitMessage,
                        color = MelkProColors.PrimaryDark,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                PropertyArtwork(property.propertyType, Modifier.fillMaxWidth().height(240.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MelkProColors.PrimaryGreen,
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                ) {
                    Text(
                        "${property.dealType} • ${property.propertyType}",
                        color = MelkProColors.OnPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).clip(CircleShape).background(Color.White)
                ) {
                    Icon(
                        if (property.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "علاقه‌مندی",
                        tint = if (property.isFavorite) MelkProColors.HeartRed else MelkProColors.TextSecondary
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(property.title, fontSize = 20.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                PersianUtils.formatToman(property.priceToman),
                fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.PrimaryGreen
            )
            if (property.rentToman > 0L || property.depositToman > 0L) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "رهن: ${PersianUtils.formatToman(property.depositToman)}  •  اجاره: ${PersianUtils.formatToman(property.rentToman)}",
                    fontSize = 12.sp, color = MelkProColors.TextSecondary
                )
            }
            Spacer(Modifier.height(14.dp))
            MelkCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpecPill(Icons.Rounded.Bed, "${PersianUtils.toPersianDigits(property.bedrooms.toString())} خواب")
                    VerticalDivider(modifier = Modifier.height(24.dp), color = MelkProColors.Border)
                    SpecPill(Icons.Rounded.Bathtub, "${PersianUtils.toPersianDigits(property.bathrooms.toString())} سرویس")
                    VerticalDivider(modifier = Modifier.height(24.dp), color = MelkProColors.Border)
                    SpecPill(Icons.Rounded.SquareFoot, "${PersianUtils.toPersianDigits(property.areaSqm.toString())} متر")
                }
            }
            Spacer(Modifier.height(14.dp))
            MelkCard {
                Column(Modifier.padding(16.dp)) {
                    SectionHeader("مشخصات و موقعیت", property.status)
                    InfoLine("منطقه", property.district)
                    InfoLine("آدرس", property.address.ifBlank { "ثبت نشده" })
                    InfoLine("قیمت هر متر", PersianUtils.formatToman(property.priceToman / maxOf(1, property.areaSqm)))
                    InfoLine("کد ملک", PersianUtils.toPersianDigits(property.id.take(8).uppercase()))
                    if (property.description.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text("توضیحات", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(property.description, fontSize = 13.sp, color = MelkProColors.TextSecondary, lineHeight = 20.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            MelkCard {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        if (property.consultantPhone.isNotBlank()) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${property.consultantPhone}")))
                            }
                        }
                    }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.PrimaryLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = MelkProColors.PrimaryGreen)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("مدیر آگهی", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                            Text(property.consultantName.ifBlank { agencyName }, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MelkProColors.TextPrimary)
                            Text(property.consultantPhone.ifBlank { agencyName }, fontSize = 11.sp, color = MelkProColors.TextSecondary)
                        }
                    }
                    Surface(shape = RoundedCornerShape(50), color = MelkProColors.PrimaryGreen) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = MelkProColors.OnPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تماس", color = MelkProColors.OnPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = onCalculateCommission,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Calculate, contentDescription = null, tint = MelkProColors.PrimaryGreen)
                Spacer(Modifier.width(8.dp))
                Text("محاسبه کمیسیون ۱۴۰۵ این ملک", color = MelkProColors.PrimaryGreen, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SpecPill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = MelkProColors.PrimaryGreen, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = MelkProColors.TextSecondary)
        Spacer(Modifier.width(12.dp))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MelkProColors.TextPrimary)
    }
}
