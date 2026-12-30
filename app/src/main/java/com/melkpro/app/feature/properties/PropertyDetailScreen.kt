package com.melkpro.app.feature.properties

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.common.PersianUtils
import com.melkpro.app.core.database.PropertyEntity
import com.melkpro.app.core.design.MelkProColors

@Composable
fun PropertyDetailScreen(
    property: PropertyEntity,
    agencyName: String,
    onBack: () -> Unit,
    onScheduleVisit: () -> Unit,
    onToggleFavorite: () -> Unit,
    visitMessage: String? = null
) {
    Scaffold(
        containerColor = MelkProColors.Background,
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth().background(MelkProColors.Background).padding(16.dp)) {
                Button(
                    onClick = onScheduleVisit,
                    colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text("زمان‌بندی بازدید", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                }
                Spacer(Modifier.width(12.dp))
                Text("جزئیات ملک", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MelkProColors.PrimaryLight)
            ) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).clip(CircleShape).background(Color.White)
                ) {
                    Icon(
                        if (property.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (property.isFavorite) MelkProColors.HeartRed else MelkProColors.TextSecondary
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(property.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Text(PersianUtils.formatToman(property.priceToman), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.PrimaryGreen)
            }
            Spacer(Modifier.height(8.dp))
            Text(property.description, fontSize = 13.sp, color = MelkProColors.TextSecondary)
            Spacer(Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(50), color = MelkProColors.Surface, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${PersianUtils.toPersianDigits(property.bedrooms.toString())} خواب")
                    VerticalDivider(modifier = Modifier.height(20.dp))
                    Text("${PersianUtils.toPersianDigits(property.bathrooms.toString())} سرویس")
                    VerticalDivider(modifier = Modifier.height(20.dp))
                    Text("${PersianUtils.toPersianDigits(property.areaSqm.toString())} متر")
                }
            }
            Spacer(Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = MelkProColors.Surface, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("مدیر آگهی", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                        Text(property.consultantName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(agencyName, fontSize = 12.sp, color = MelkProColors.TextSecondary)
                    }
                    Surface(shape = RoundedCornerShape(50), color = Color(0xFF111613)) {
                        Text("تماس", color = Color.White, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                    }
                }
            }
        }
    }
}
