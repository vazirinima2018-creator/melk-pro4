package com.melkpro.app.feature.properties

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun PropertiesScreen(
    properties: List<PropertyEntity>,
    onBack: () -> Unit,
    onSelectProperty: (PropertyEntity) -> Unit,
    onToggleFavorite: (PropertyEntity) -> Unit
) {
    val filters = listOf("همه", "آپارتمان", "ویلا", "پنت‌هاوس", "اداری")
    var selectedFilter by remember { mutableStateOf("همه") }
    val visibleProperties = if (selectedFilter == "همه") {
        properties
    } else {
        properties.filter { it.propertyType == selectedFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
            }
            Text("لیست املاک", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
            IconButton(
                onClick = {},
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)
            ) {
                Icon(Icons.Default.Tune, contentDescription = "فیلتر")
            }
        }

        Spacer(Modifier.height(14.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { chip ->
                val isSelected = chip == selectedFilter
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) MelkProColors.PrimaryGreen else MelkProColors.Surface,
                    modifier = Modifier.clickable { selectedFilter = chip }
                ) {
                    Text(
                        text = chip,
                        color = if (isSelected) Color.White else MelkProColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        if (visibleProperties.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "ملکی برای نمایش وجود ندارد",
                    color = MelkProColors.TextSecondary,
                    fontSize = 14.sp
                )
            }
            return@Column
        }
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            verticalItemSpacing = 12.dp,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(visibleProperties, key = { it.id }) { prop ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MelkProColors.Surface,
                    modifier = Modifier.clickable { onSelectProperty(prop) }
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MelkProColors.PrimaryLight)
                        ) {
                            IconButton(
                                onClick = { onToggleFavorite(prop) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            ) {
                                Icon(
                                    imageVector = if (prop.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "علاقه‌مندی",
                                    tint = if (prop.isFavorite) MelkProColors.HeartRed else MelkProColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(prop.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MelkProColors.TextPrimary)
                        Text(prop.district, fontSize = 12.sp, color = MelkProColors.TextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            PersianUtils.formatToman(prop.priceToman),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MelkProColors.PrimaryGreen
                        )
                    }
                }
            }
        }
    }
}
