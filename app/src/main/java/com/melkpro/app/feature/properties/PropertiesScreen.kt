package com.melkpro.app.feature.properties

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items as staggeredItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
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
import com.melkpro.app.core.database.PropertyEntity
import com.melkpro.app.core.design.*

private val propertyTypeFilters = listOf("همه", "آپارتمان", "ویلا", "پنت‌هاوس", "اداری")
private val sortOptions = listOf("جدیدترین", "ارزان‌ترین", "گران‌ترین", "بزرگ‌ترین")

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PropertiesScreen(
    properties: List<PropertyEntity>,
    compareIds: Set<String>,
    onBack: () -> Unit,
    onSelectProperty: (PropertyEntity) -> Unit,
    onToggleFavorite: (PropertyEntity) -> Unit,
    onToggleCompare: (PropertyEntity) -> Unit,
    onOpenCompare: () -> Unit,
    onOpenAdd: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("همه") }
    var sortBy by remember { mutableStateOf("جدیدترین") }
    var showFilterSheet by remember { mutableStateOf(false) }
    var dealFilter by remember { mutableStateOf("همه") }
    var districtFilter by remember { mutableStateOf("") }
    var minArea by remember { mutableStateOf("") }
    var maxPrice by remember { mutableStateOf("") }
    var favoriteOnly by remember { mutableStateOf(false) }

    val visibleProperties = properties.filter { prop ->
        val typeOk = selectedFilter == "همه" || prop.propertyType == selectedFilter
        val dealOk = dealFilter == "همه" || prop.dealType == dealFilter
        val districtOk = districtFilter.isBlank() || prop.district.contains(districtFilter.trim(), ignoreCase = true)
        val areaOk = minArea.trim().toIntOrNull()?.let { prop.areaSqm >= it } ?: true
        val priceOk = maxPrice.replace(",", "").trim().toLongOrNull()?.let { prop.priceToman <= it } ?: true
        val favOk = !favoriteOnly || prop.isFavorite
        val q = query.trim()
        val queryOk = q.isBlank() || prop.title.contains(q, ignoreCase = true) ||
            prop.district.contains(q, ignoreCase = true) || prop.address.contains(q, ignoreCase = true)
        typeOk && dealOk && districtOk && areaOk && priceOk && favOk && queryOk
    }.let { list ->
        when (sortBy) {
            "ارزان‌ترین" -> list.sortedBy { it.priceToman }
            "گران‌ترین" -> list.sortedByDescending { it.priceToman }
            "بزرگ‌ترین" -> list.sortedByDescending { it.areaSqm }
            else -> list.sortedByDescending { it.createdAt }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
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
            Text("املاک", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
            IconButton(
                onClick = { showFilterSheet = true },
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = "فیلتر پیشرفته", tint = MelkProColors.PrimaryGreen)
            }
            IconButton(
                onClick = onOpenAdd,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.PrimaryGreen)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "ملک جدید", tint = MelkProColors.OnPrimary)
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("جستجوی عنوان، منطقه یا آدرس") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MelkProColors.PrimaryGreen) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(propertyTypeFilters) { chip ->
                val isSelected = chip == selectedFilter
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) MelkProColors.PrimaryGreen else MelkProColors.Surface,
                    modifier = Modifier.clickable { selectedFilter = chip }
                ) {
                    Text(
                        text = chip,
                        color = if (isSelected) MelkProColors.OnPrimary else MelkProColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "${PersianUtils.toPersianDigits(visibleProperties.size.toString())} ملک",
                fontSize = 12.sp, color = MelkProColors.TextSecondary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("مرتب‌سازی:", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                Spacer(Modifier.width(4.dp))
                sortOptions.forEach { opt ->
                    FilterChip(
                        selected = sortBy == opt,
                        onClick = { sortBy = opt },
                        label = { Text(opt, fontSize = 10.sp) },
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        if (compareIds.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MelkProColors.PrimaryLight,
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCompare).padding(bottom = 10.dp)
            ) {
                Row(
                    Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${PersianUtils.toPersianDigits(compareIds.size.toString())} ملک برای مقایسه انتخاب شد",
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MelkProColors.PrimaryDark
                    )
                    Text("مقایسه ←", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MelkProColors.PrimaryGreen)
                }
            }
        }

        if (visibleProperties.isEmpty()) {
            EmptyState(Icons.Rounded.Apartment, "ملکی با این فیلترها یافت نشد", "فیلترها را تغییر دهید یا ملکی ثبت کنید")
            return@Column
        }
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            verticalItemSpacing = 12.dp,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            staggeredItems(visibleProperties, key = { it.id }) { prop ->
                MelkCard(modifier = Modifier.clickable { onSelectProperty(prop) }) {
                    Column(Modifier.padding(8.dp)) {
                        Box {
                            PropertyArtwork(prop.propertyType, Modifier.fillMaxWidth().height(126.dp))
                            IconButton(
                                onClick = { onToggleFavorite(prop) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            ) {
                                Icon(
                                    imageVector = if (prop.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "علاقه‌مندی",
                                    tint = if (prop.isFavorite) MelkProColors.HeartRed else MelkProColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MelkProColors.PrimaryGreen,
                                modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                            ) {
                                Text(
                                    prop.dealType,
                                    color = MelkProColors.OnPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(prop.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MelkProColors.TextPrimary, maxLines = 2)
                        Text(prop.district, fontSize = 11.sp, color = MelkProColors.TextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            PersianUtils.formatToman(prop.priceToman),
                            fontSize = 12.sp, fontWeight = FontWeight.Black, color = MelkProColors.PrimaryGreen
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${PersianUtils.toPersianDigits(prop.areaSqm.toString())} متر • ${PersianUtils.toPersianDigits(prop.bedrooms.toString())} خواب", fontSize = 10.sp, color = MelkProColors.TextSecondary, modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = { onToggleCompare(prop) },
                                modifier = Modifier.size(28.dp).clip(CircleShape)
                                    .background(if (compareIds.contains(prop.id)) MelkProColors.PrimaryGreen else MelkProColors.SurfaceAlt)
                            ) {
                                Icon(
                                    Icons.Rounded.CompareArrows,
                                    contentDescription = "مقایسه",
                                    tint = if (compareIds.contains(prop.id)) MelkProColors.OnPrimary else MelkProColors.TextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)
            ) {
                Text("فیلتر پیشرفته", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
                Spacer(Modifier.height(12.dp))
                Text("نوع معامله", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MelkProColors.TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("همه", "فروش", "اجاره", "رهن").forEach { d ->
                        FilterChip(selected = dealFilter == d, onClick = { dealFilter = d }, label = { Text(d) })
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = districtFilter, onValueChange = { districtFilter = it }, label = { Text("منطقه") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = minArea, onValueChange = { minArea = it }, label = { Text("حداقل متراژ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = maxPrice, onValueChange = { maxPrice = it }, label = { Text("حداکثر قیمت (تومان)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("فقط علاقه‌مندی‌ها", fontSize = 13.sp, color = MelkProColors.TextPrimary, modifier = Modifier.weight(1f))
                    Switch(checked = favoriteOnly, onCheckedChange = { favoriteOnly = it })
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = {
                        dealFilter = "همه"; districtFilter = ""; minArea = ""; maxPrice = ""; favoriteOnly = false
                    }, modifier = Modifier.weight(1f)) { Text("پاک کردن") }
                    Button(
                        onClick = { showFilterSheet = false },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
                    ) { Text("اعمال فیلتر", color = MelkProColors.OnPrimary) }
                }
            }
        }
    }
}
