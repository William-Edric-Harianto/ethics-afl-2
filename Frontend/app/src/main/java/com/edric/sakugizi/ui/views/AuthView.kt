package com.edric.sakugizi.ui.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.components.AuthMode
import com.edric.sakugizi.ui.components.SakuCard
import com.edric.sakugizi.ui.components.SakuIcon
import com.edric.sakugizi.ui.components.SakuMascot
import com.edric.sakugizi.ui.components.SakuPageTitle
import com.edric.sakugizi.ui.components.SakuPrimaryButton
import com.edric.sakugizi.ui.components.SakuSecondaryButton
import com.edric.sakugizi.ui.components.SakuTextField
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCardBorder
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDragHandle
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuFatText
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuScrim
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuWarningAltBg
import com.edric.sakugizi.ui.theme.SakuWarningBg
import com.edric.sakugizi.ui.theme.SakuWarningDarkText
import com.edric.sakugizi.ui.theme.SakuWarningText

/**
 * S10 — Login Gate Bottom Sheet (Guest Auth Wall).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginGateBottomSheet(
    onDismiss: () -> Unit,
    onSelectAuth: (AuthMode) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = SakuCardSurface,
        scrimColor = SakuScrim,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 10.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(SakuDragHandle)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Saku mascot with floating lavender calendar badge
            Box(contentAlignment = Alignment.Center) {
                SakuMascot(small = false)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 8.dp, y = (-12).dp)
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SakuFatBg)
                        .border(2.dp, Color.White, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    SakuIcon(name = "Rencana", tint = SakuFatText, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Yuk, Masuk Dulu!",
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                color = SakuPrimaryText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Untuk menyimpan catatan makan, isi kulkas, anggaran, dan rencana makanmu, kamu perlu akun SakuGizi dulu.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 14.sp,
                lineHeight = 23.sp,
                color = SakuSecondaryText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SakuWarningAltBg)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Pratinjau tanpa backend: masuk dan daftar hanya simulasi lokal di perangkat ini.",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = SakuWarningText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(18.dp))
            SakuPrimaryButton(
                text = "Masuk ke Akun",
                onClick = { onSelectAuth(AuthMode.Masuk) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            SakuSecondaryButton(
                text = "Daftar Akun Baru",
                onClick = { onSelectAuth(AuthMode.Daftar) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nanti saja, lanjut pakai Kalkulator",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 14.sp,
                    color = SakuSecondaryText
                )
            }
        }
    }
}

/**
 * S11 (Masuk) & S12 (Daftar) — Local Authentication Screen.
 */
@Composable
fun AuthView(
    mode: AuthMode,
    onModeChange: (AuthMode) -> Unit,
    onBack: () -> Unit,
    onComplete: (name: String, username: String, isRegister: Boolean) -> Unit
) {
    val isRegister = mode == AuthMode.Daftar
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val usernameRegex = remember { Regex("^[a-zA-Z0-9_]{3,}$") }
    val isNameValid = !isRegister || name.trim().isNotEmpty()
    val isUsernameValid = usernameRegex.matches(username.trim())
    val isPasswordValid = password.length >= 6
    val isFormValid = isNameValid && isUsernameValid && isPasswordValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp)
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = SakuCardSurface,
            border = BorderStroke(1.dp, SakuCardBorder),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                SakuIcon(name = "back", tint = SakuPrimaryText, contentDescription = "Kembali")
            }
        }

        Spacer(Modifier.height(14.dp))
        SakuMascot(small = true)
        Spacer(Modifier.height(10.dp))

        SakuPageTitle(
            title = if (isRegister) "Buat Akun SakuGizi" else "Selamat Datang Kembali!",
            description = if (isRegister) {
                "Cukup 3 data singkat, data kesehatan bisa diisi nanti."
            } else {
                "Masuk untuk lanjut pantau gizi dan kantongmu."
            }
        )

        Spacer(Modifier.height(18.dp))

        // Amber local simulation disclaimer banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SakuWarningBg)
                .padding(16.dp)
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("Simulasi lokal, bukan akun daring. ")
                    }
                    append("Gunakan data contoh. Kata sandi tidak disimpan atau dikirim.")
                },
                fontFamily = SakuBodyFontFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = SakuWarningDarkText
            )
        }

        Spacer(Modifier.height(18.dp))

        // Form Card
        SakuCard(contentPadding = PaddingValues(20.dp)) {
            AnimatedVisibility(visible = isRegister) {
                Column(modifier = Modifier.padding(bottom = 18.dp)) {
                    Text(
                        text = "Nama Panggilan",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = SakuPrimaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    SakuTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "cth: Rani",
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Untuk menyapamu di beranda",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        color = SakuSecondaryText
                    )
                }
            }

            Text(
                text = "Username",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = username,
                onValueChange = { username = it },
                placeholder = "cth: rani_sehat",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Minimal 3 karakter: huruf, angka, atau garis bawah.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 12.sp,
                color = SakuSecondaryText
            )

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Kata Sandi",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Minimal 6 karakter",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailing = {
                    Text(
                        text = if (passwordVisible) "Tutup" else "Lihat",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = SakuActivePillText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { passwordVisible = !passwordVisible }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            )

            Spacer(Modifier.height(22.dp))

            SakuPrimaryButton(
                text = if (isRegister) "Daftar Sekarang" else "Masuk",
                enabled = isFormValid,
                onClick = {
                    val trimmedName = name.trim()
                    val trimmedUser = username.trim()
                    password = ""
                    onComplete(trimmedName, trimmedUser, isRegister)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isRegister) "Sudah punya akun? " else "Belum punya akun? ",
                fontFamily = SakuBodyFontFamily,
                fontSize = 14.sp,
                color = SakuSecondaryText
            )
            Text(
                text = if (isRegister) "Masuk" else "Daftar di sini",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = SakuActivePillText,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        password = ""
                        onModeChange(if (isRegister) AuthMode.Masuk else AuthMode.Daftar)
                    }
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S11 — Masuk")
@Composable
private fun AuthMasukViewPreview() {
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            AuthView(
                mode = AuthMode.Masuk,
                onModeChange = {},
                onBack = {},
                onComplete = { _, _, _ -> }
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S12 — Daftar")
@Composable
private fun AuthDaftarViewPreview() {
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            AuthView(
                mode = AuthMode.Daftar,
                onModeChange = {},
                onBack = {},
                onComplete = { _, _, _ -> }
            )
        }
    }
}
