package com.melkpro.app.feature.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.design.MelkCard
import com.melkpro.app.core.design.MelkProColors
import kotlinx.coroutines.launch

@Composable
fun BackupScreen(
    vm: BackupViewModel,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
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
            Text("پشتیبان‌گیری داده‌ها", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.height(20.dp))
        MelkCard {
            Column(Modifier.padding(18.dp)) {
                Box(
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(MelkProColors.PrimaryLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Backup, contentDescription = null, tint = MelkProColors.PrimaryGreen, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("پشتیبان کامل آفلاین", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text(
                    "یک فایل JSON شامل تمام املاک، مشتریان، معیارها، تراکنش‌ها، بازدیدها و یادآورها در پوشه Downloads گوشی ذخیره می‌شود. نیازی به اینترنت یا حساب کاربری نیست.",
                    fontSize = 13.sp, color = MelkProColors.TextSecondary, lineHeight = 20.sp
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        busy = true
                        status = null
                        scope.launch {
                            status = try {
                                vm.exportBackup()
                            } catch (e: Exception) {
                                "خطا در پشتیبان‌گیری: ${e.message ?: "نامشخص"}"
                            }
                            busy = false
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)
                ) {
                    Text(if (busy) "در حال تهیه پشتیبان..." else "ذخیره پشتیبان در Downloads", color = MelkProColors.OnPrimary, fontWeight = FontWeight.Bold)
                }
                if (status != null) {
                    Spacer(Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(12.dp), color = MelkProColors.PrimaryLight) {
                        Text(status!!, fontSize = 12.sp, color = MelkProColors.PrimaryDark, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
