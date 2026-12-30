package com.melkpro.app.core.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MelkLogoMark(modifier: Modifier = Modifier) {
    val green = MelkProColors.PrimaryGreen
    val dark = MelkProColors.PrimaryDark
    val canvasColor = MelkProColors.OnPrimary
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(color = green)
        val roof = Path().apply {
            moveTo(w * 0.20f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.22f)
            lineTo(w * 0.80f, h * 0.48f)
            close()
        }
        drawPath(roof, color = canvasColor)
        drawRect(
            color = canvasColor,
            topLeft = Offset(w * 0.28f, h * 0.48f),
            size = Size(w * 0.44f, h * 0.30f)
        )
        drawRect(
            color = green,
            topLeft = Offset(w * 0.44f, h * 0.58f),
            size = Size(w * 0.12f, h * 0.20f)
        )
        val check = Path().apply {
            moveTo(w * 0.56f, h * 0.68f)
            lineTo(w * 0.62f, h * 0.74f)
            lineTo(w * 0.74f, h * 0.60f)
        }
        drawPath(check, color = dark, style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.045f))
    }
}

/** Offline decorative property artwork inspired by the reference design cards. */
@Composable
fun PropertyArtwork(
    propertyType: String,
    modifier: Modifier = Modifier
) {
    val mint = MelkProColors.PrimaryLight
    val green = MelkProColors.PrimaryGreen
    val soft = MelkProColors.SurfaceAlt
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(mint, soft)
                )
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // subtle sun / accent circle
            drawCircle(
                color = green.copy(alpha = 0.10f),
                radius = w * 0.16f,
                center = Offset(w * 0.78f, h * 0.26f)
            )
            // ground line
            drawLine(
                color = green.copy(alpha = 0.18f),
                start = Offset(w * 0.10f, h * 0.84f),
                end = Offset(w * 0.90f, h * 0.84f),
                strokeWidth = 2.dp.toPx()
            )
            val houseColor = green.copy(alpha = 0.55f)
            val roofColor = green.copy(alpha = 0.78f)
            if (propertyType == "ویلا") {
                drawRect(
                    color = houseColor,
                    topLeft = Offset(w * 0.18f, h * 0.48f),
                    size = Size(w * 0.64f, h * 0.36f)
                )
                val roof = Path().apply {
                    moveTo(w * 0.12f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.26f)
                    lineTo(w * 0.88f, h * 0.50f)
                    close()
                }
                drawPath(roof, roofColor)
                drawRect(
                    color = soft,
                    topLeft = Offset(w * 0.44f, h * 0.62f),
                    size = Size(w * 0.14f, h * 0.22f)
                )
            } else if (propertyType == "اداری") {
                drawRect(
                    color = roofColor,
                    topLeft = Offset(w * 0.28f, h * 0.22f),
                    size = Size(w * 0.44f, h * 0.62f)
                )
                for (row in 0..2) {
                    for (col in 0..2) {
                        drawRect(
                            color = soft,
                            topLeft = Offset(w * (0.33f + col * 0.12f), h * (0.30f + row * 0.15f)),
                            size = Size(w * 0.07f, h * 0.08f)
                        )
                    }
                }
            } else {
                drawRect(
                    color = houseColor,
                    topLeft = Offset(w * 0.22f, h * 0.42f),
                    size = Size(w * 0.56f, h * 0.42f)
                )
                val roof = Path().apply {
                    moveTo(w * 0.16f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.24f)
                    lineTo(w * 0.84f, h * 0.44f)
                    close()
                }
                drawPath(roof, roofColor)
                drawRect(
                    color = soft,
                    topLeft = Offset(w * 0.30f, h * 0.54f),
                    size = Size(w * 0.12f, h * 0.12f)
                )
                drawRect(
                    color = soft,
                    topLeft = Offset(w * 0.58f, h * 0.54f),
                    size = Size(w * 0.12f, h * 0.12f)
                )
                drawRect(
                    color = soft,
                    topLeft = Offset(w * 0.44f, h * 0.68f),
                    size = Size(w * 0.12f, h * 0.16f)
                )
            }
        }
    }
}

@Composable
fun MelkCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MelkProColors.Surface,
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .border(1.dp, MelkProColors.Border.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
            if (subtitle != null) {
                Text(subtitle, fontSize = 12.sp, color = MelkProColors.TextSecondary)
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MelkProColors.PrimaryGreen)
            }
        }
    }
}

@Composable
fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color = MelkProColors.PrimaryGreen,
    onClick: () -> Unit
) {
    MelkCard(
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
            Text(label, fontSize = 12.sp, color = MelkProColors.TextSecondary)
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String = ""
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MelkProColors.PrimaryLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MelkProColors.PrimaryGreen, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary, textAlign = TextAlign.Center)
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 12.sp, color = MelkProColors.TextSecondary, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun DayNightToggle(isDark: Boolean, onToggle: () -> Unit) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(MelkProColors.Surface)
            .border(1.dp, MelkProColors.Border, CircleShape)
    ) {
        Icon(
            imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            contentDescription = if (isDark) "حالت روز" else "حالت شب",
            tint = MelkProColors.PrimaryGreen
        )
    }
}

@Composable
fun PremiumBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MelkProColors.Gold.copy(alpha = 0.18f)
    ) {
        Text(
            text,
            color = MelkProColors.Gold,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
