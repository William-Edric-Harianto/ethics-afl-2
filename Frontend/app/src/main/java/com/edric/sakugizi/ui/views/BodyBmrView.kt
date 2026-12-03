package com.edric.sakugizi.ui.views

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.components.SakuCard
import com.edric.sakugizi.ui.components.SakuConfirmBottomSheet
import com.edric.sakugizi.ui.components.SakuIcon
import com.edric.sakugizi.ui.components.SakuNoticeBanner
import com.edric.sakugizi.ui.components.SakuPrimaryButton
import com.edric.sakugizi.ui.components.SakuSubHeader
import com.edric.sakugizi.ui.components.SakuTextField
import com.edric.sakugizi.ui.components.SakuUiCatalog
import com.edric.sakugizi.ui.components.UiBodyData
import com.edric.sakugizi.ui.components.UiUserProfile
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSageCardBg
import com.edric.sakugizi.ui.theme.SakuSageSubText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuSelectedBorder
import com.edric.sakugizi.ui.theme.SakuWarningBg
import com.edric.sakugizi.ui.theme.SakuWarningText

/**
 * S24 — Profil: Data Tubuh & BMR + S28 Delete Body Data Sheet.
 */
@Composable
fun BodyBmrView(
    profile: UiUserProfile,
    onBack: () -> Unit,
    onUpdateProfile: (UiUserProfile) -> Unit,
    onNextActivity: () -> Unit
) {
    var sex by remember(profile.body) { mutableStateOf(profile.body?.sex ?: "") }
    var ageText by remember(profile.body) { mutableStateOf(profile.body?.age?.takeIf { it > 0 }?.toString() ?: "") }
    var weightText by remember(profile.body) { mutableStateOf(profile.body?.weightKg?.takeIf { it > 0f }?.let { SakuUiCatalog.formatFloatClean(it) } ?: "") }
    var heightText by remember(profile.body) { mutableStateOf(profile.body?.heightCm?.takeIf { it > 0f }?.let { SakuUiCatalog.formatFloatClean(it) } ?: "") }
    var message by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val ageVal = ageText.toIntOrNull() ?: 0
    val weightVal = weightText.toFloatOrNull() ?: 0f
    val heightVal = heightText.toFloatOrNull() ?: 0f
    val draftBody = UiBodyData(sex = sex, age = ageVal, weightKg = weightVal, heightCm = heightVal)
    val liveBmr = SakuUiCatalog.calculateBmr(draftBody)

    val anyFilled = sex.isNotEmpty() || ageText.isNotEmpty() || weightText.isNotEmpty() || heightText.isNotEmpty()
    val warning = when {
        !anyFilled || liveBmr > 0 -> ""
        sex.isBlank() -> "Pilih jenis kelamin terlebih dahulu, ya."
        ageVal < 18 || ageVal > 100 -> "Usia perlu di antara 18–100 tahun untuk rumus BMR ini."
        weightVal < 25f || weightVal > 350f -> "Berat badan perlu di antara 25–350 kg."
        heightVal < 100f || heightVal > 240f -> "Tinggi badan perlu di antara 100–240 cm."
        else -> ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuSubHeader(
            title = "Data Tubuh & BMR",
            onBack = onBack,
            trailing = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = profile.body != null) { showDeleteConfirm = true },
                    contentAlignment = Alignment.Center
                ) {
                    SakuIcon(
                        name = "trash",
                        tint = if (profile.body != null) SakuDestructiveText else Color(0xFFBCC2BC),
                        contentDescription = "Hapus data tubuh"
                    )
                }
            }
        )

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            SakuNoticeBanner(message = message)
        }

        // Live Sage BMR Card
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(SakuSageCardBg)
                .border(1.dp, Color(0xFFDEEAD6), RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SakuIcon(name = "heart", tint = Color(0xFF426B4A), modifier = Modifier.size(18.dp))
                Text(
                    text = "Kebutuhan Kalori Dasar (BMR)",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 13.sp,
                    color = Color(0xFF426B4A)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if (liveBmr > 0) SakuUiCatalog.formatNumber(liveBmr) else "—",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = Color(0xFF355F40)
                )
                Text(
                    text = " kkal / hari",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color(0xFF355F40),
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Energi minimal yang tubuhmu butuhkan saat beristirahat.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = SakuSageSubText
            )
        }

        // Form Card
        Spacer(Modifier.height(18.dp))
        SakuCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "Jenis Kelamin",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("Perempuan", "Laki-laki").forEach { option ->
                    val selected = sex == option
                    Surface(
                        onClick = { sex = option },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) SakuMintTint else SakuCanvasBg,
                        border = BorderStroke(1.dp, if (selected) SakuSelectedBorder else Color(0xFFE7E5DD)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 80.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            SakuIcon(
                                name = "Profil",
                                tint = if (selected) SakuActivePillText else SakuSecondaryText,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = option,
                                fontFamily = SakuBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = if (selected) SakuActivePillText else SakuSecondaryText
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            SuffixedNumberField(
                label = "Usia",
                value = ageText,
                onValueChange = { input -> ageText = input.filter { it.isDigit() } },
                placeholder = "18–100",
                suffix = "tahun",
                keyboardType = KeyboardType.Number
            )

            Spacer(Modifier.height(16.dp))
            SuffixedNumberField(
                label = "Berat Badan",
                value = weightText,
                onValueChange = { weightText = it },
                placeholder = "25–350",
                suffix = "kg",
                keyboardType = KeyboardType.Decimal
            )

            Spacer(Modifier.height(16.dp))
            SuffixedNumberField(
                label = "Tinggi Badan",
                value = heightText,
                onValueChange = { heightText = it },
                placeholder = "100–240",
                suffix = "cm",
                keyboardType = KeyboardType.Decimal
            )

            if (warning.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SakuWarningBg)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = warning,
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = SakuWarningText
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            SakuPrimaryButton(
                text = "Simpan Data BMR",
                enabled = liveBmr > 0,
                onClick = {
                    onUpdateProfile(profile.copy(body = draftBody))
                    message = "Data BMR berhasil disimpan. Kamu bisa mengubahnya kapan saja."
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(onClick = onNextActivity),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Lanjut atur Aktivitas (TDEE) →",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuActivePillText
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Estimasi Mifflin–St Jeor untuk dewasa 18–100 tahun. Simpan perubahan sebelum melanjutkan.",
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            lineHeight = 19.sp,
            color = SakuSecondaryText
        )
    }

    if (showDeleteConfirm) {
        SakuConfirmBottomSheet(
            title = "Hapus data tubuh?",
            message = "Data tubuh, BMR, aktivitas, dan kalibrasi TDEE akan dihapus dari perangkat ini. Catatan makanmu tetap aman.",
            confirmLabel = "Ya, Hapus Data",
            cancelLabel = "Batal",
            onConfirm = {
                onUpdateProfile(profile.copy(body = null, activityFactor = null, tdeeCalibration = 0))
                sex = ""
                ageText = ""
                weightText = ""
                heightText = ""
                showDeleteConfirm = false
                message = "Data tubuh & TDEE sudah dihapus."
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
private fun SuffixedNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    suffix: String,
    keyboardType: KeyboardType
) {
    Text(
        text = label,
        fontFamily = SakuBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = SakuPrimaryText
    )
    Spacer(Modifier.height(8.dp))
    SakuTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        containerColor = SakuCanvasBg,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        trailing = {
            Text(
                text = suffix,
                fontFamily = SakuBodyFontFamily,
                fontSize = 13.sp,
                color = SakuSecondaryText
            )
        }
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S24 — Data Tubuh & BMR")
@Composable
private fun BodyBmrViewPreview() {
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            BodyBmrView(
                profile = UiUserProfile(
                    body = UiBodyData(sex = "Perempuan", age = 22, weightKg = 55f, heightCm = 160f)
                ),
                onBack = {},
                onUpdateProfile = {},
                onNextActivity = {}
            )
        }
    }
}
