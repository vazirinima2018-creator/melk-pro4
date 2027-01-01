package com.melkpro.app.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.design.MelkLogoMark
import com.melkpro.app.core.design.MelkProColors

@Composable
fun AuthScreen(
    state: AuthState,
    error: String?,
    busy: Boolean,
    onSetup: (String, String, String, String, String) -> Unit,
    onLogin: (String, String) -> Unit
) {
    if (state == AuthState.Loading || state == AuthState.Ready) return
    val isSetup = state == AuthState.Setup

    var agencyName by remember { mutableStateOf("") }
    var managerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MelkProColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        MelkLogoMark(Modifier.size(72.dp))
        Spacer(Modifier.height(14.dp))
        Text("ملک پرو", fontSize = 26.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
        Spacer(Modifier.height(4.dp))
        Text(
            if (isSetup) "برای شروع، بنگاه خود را ثبت کنید" else "برای ورود، نام کاربری و رمز عبور خود را وارد کنید",
            fontSize = 12.sp,
            color = MelkProColors.TextSecondary
        )
        Spacer(Modifier.height(26.dp))

        Surface(shape = RoundedCornerShape(22.dp), color = MelkProColors.Surface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isSetup) {
                    AuthField(agencyName, { agencyName = it }, "نام بنگاه", Icons.Rounded.Business, ImeAction.Next)
                    AuthField(managerName, { managerName = it }, "نام و نام خانوادگی مدیر", Icons.Rounded.Person, ImeAction.Next)
                    AuthField(phone, { phone = it }, "شماره تماس", Icons.Rounded.Phone, ImeAction.Next, KeyboardType.Phone)
                    AuthField(username, { username = it }, "نام کاربری", Icons.Rounded.Tag, ImeAction.Next)
                } else {
                    AuthField(username, { username = it }, "نام کاربری", Icons.Rounded.Tag, ImeAction.Next)
                }
                AuthField(password, { password = it }, "رمز عبور", Icons.Rounded.Lock, ImeAction.Done, password = true)

                if (error != null) {
                    Surface(shape = RoundedCornerShape(12.dp), color = MelkProColors.PrimaryLight, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            error,
                            color = MelkProColors.HeartRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isSetup) onSetup(agencyName, managerName, phone, username, password)
                        else onLogin(username, password)
                    },
                    enabled = !busy,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen, contentColor = MelkProColors.OnPrimary),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(if (busy) "در حال بررسی…" else if (isSetup) "ایجاد حساب مدیر" else "ورود", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text(
            "همه اطلاعات فقط روی همین دستگاه ذخیره می‌شود و بدون اینترنت کار می‌کند.",
            fontSize = 11.sp,
            color = MelkProColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun AuthField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    imeAction: ImeAction,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, fontSize = 12.sp) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = MelkProColors.PrimaryGreen) },
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboardType, imeAction = imeAction),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
