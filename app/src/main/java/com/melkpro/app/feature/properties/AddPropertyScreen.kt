package com.melkpro.app.feature.properties

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.design.MelkProColors

private val propertyTypes = listOf("آپارتمان", "ویلا", "پنت‌هاوس", "اداری")
private val dealTypes = listOf("فروش", "اجاره", "رهن")

@Composable
fun AddPropertyScreen(
    onBack: () -> Unit,
    onSave: (NewPropertyInput) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var propertyType by remember { mutableStateOf("آپارتمان") }
    var dealType by remember { mutableStateOf("فروش") }
    var price by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var bedrooms by remember { mutableStateOf("") }
    var bathrooms by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var consultantName by remember { mutableStateOf("") }
    var consultantPhone by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
            }
            Spacer(Modifier.width(12.dp))
            Text("ثبت ملک جدید", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
        }

        Spacer(Modifier.height(16.dp))

        SectionLabel("نوع ملک")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            propertyTypes.forEach { type ->
                FilterChip(
                    selected = propertyType == type,
                    onClick = { propertyType = type },
                    label = { Text(type) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        SectionLabel("نوع معامله")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dealTypes.forEach { type ->
                FilterChip(
                    selected = dealType == type,
                    onClick = { dealType = type },
                    label = { Text(type) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Field("عنوان ملک *", title) { title = it }
        Field("توضیحات", description) { description = it }
        Field("قیمت / رهن (تومان)", price) { price = it }
        Field("متراژ (متر مربع)", area) { area = it }
        Field("تعداد خواب", bedrooms) { bedrooms = it }
        Field("تعداد سرویس", bathrooms) { bathrooms = it }
        Field("منطقه", district) { district = it }
        Field("آدرس", address) { address = it }
        Field("نام مشاور", consultantName) { consultantName = it }
        Field("تلفن مشاور", consultantPhone) { consultantPhone = it }

        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("انصراف") }

            Button(
                onClick = {
                    if (title.isBlank()) {
                        error = "لطفاً عنوان ملک را وارد کنید"
                        return@Button
                    }
                    onSave(
                        NewPropertyInput(
                            title = title,
                            description = description,
                            propertyType = propertyType,
                            dealType = dealType,
                            priceToman = price.replace(",", "").trim().toLongOrNull() ?: 0L,
                            areaSqm = area.trim().toIntOrNull() ?: 0,
                            bedrooms = bedrooms.trim().toIntOrNull() ?: 0,
                            bathrooms = bathrooms.trim().toIntOrNull() ?: 0,
                            district = district,
                            address = address,
                            consultantName = consultantName,
                            consultantPhone = consultantPhone
                        )
                    )
                },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
            ) { Text("ذخیره ملک", color = Color.White) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MelkProColors.TextSecondary,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        shape = RoundedCornerShape(14.dp)
    )
}
