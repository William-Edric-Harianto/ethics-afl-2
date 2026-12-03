package com.edric.sakugizi.ui.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.components.SakuCard
import com.edric.sakugizi.ui.components.SakuNoticeBanner
import com.edric.sakugizi.ui.components.SakuPageTitle
import com.edric.sakugizi.ui.components.SakuPrimaryButton
import com.edric.sakugizi.ui.components.SakuSubHeader
import com.edric.sakugizi.ui.components.SakuTextField
import com.edric.sakugizi.ui.components.UiUserProfile
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuPrimaryText

/**
 * S27 — Profil: Ubah Profil (Account & Nickname Editor).
 */
@Composable
fun EditAccountView(
    profile: UiUserProfile,
    onBack: () -> Unit,
    onUpdateProfile: (UiUserProfile) -> Unit
) {
    var nickname by remember(profile.name) { mutableStateOf(profile.name) }
    var username by remember(profile.username) { mutableStateOf(profile.username ?: "") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val usernameRegex = remember { Regex("^[a-zA-Z0-9_]*$") }
    val isValid = nickname.trim().isNotEmpty() &&
        usernameRegex.matches(username.trim()) &&
        (password.isEmpty() || password.length >= 6)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuSubHeader(title = "Ubah Profil", onBack = onBack)

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            SakuNoticeBanner(message = message)
        }

        Spacer(Modifier.height(16.dp))
        SakuPageTitle(
            title = "Biar makin akrab",
            description = "Nama panggilanmu membuat sapaan Saku lebih hangat."
        )

        Spacer(Modifier.height(18.dp))
        SakuCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "Nama Panggilan",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = nickname,
                onValueChange = { nickname = it },
                placeholder = "cth: Nadia"
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Username (opsional)",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = username,
                onValueChange = { username = it },
                placeholder = "cth: rani_sehat"
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Kata Sandi Baru (simulasi)",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Minimal 6 karakter, boleh dikosongkan",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
            )

            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(CircleShape)
                    .clickable { showPassword = !showPassword }
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = if (showPassword) "Sembunyikan sandi" else "Lihat sandi",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = SakuActivePillText
                )
            }

            Spacer(Modifier.height(14.dp))
            SakuPrimaryButton(
                text = "Simpan Perubahan",
                enabled = isValid,
                onClick = {
                    val trimmedName = nickname.trim()
                    val trimmedUser = username.trim().ifEmpty { null }
                    val hadPassword = password.isNotEmpty()
                    onUpdateProfile(profile.copy(name = trimmedName, username = trimmedUser))
                    password = ""
                    message = if (hadPassword) {
                        "Nama disimpan. Perubahan sandi hanya simulasi lokal."
                    } else {
                        "Profil lokalmu sudah diperbarui."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S27 — Ubah Profil")
@Composable
private fun EditAccountViewPreview() {
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            EditAccountView(
                profile = UiUserProfile(name = "Nadia", username = "nadia_sehat"),
                onBack = {},
                onUpdateProfile = {}
            )
        }
    }
}
