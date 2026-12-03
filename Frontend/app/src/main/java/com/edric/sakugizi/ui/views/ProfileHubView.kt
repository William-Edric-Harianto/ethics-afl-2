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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.components.SakuCard
import com.edric.sakugizi.ui.components.SakuConfirmBottomSheet
import com.edric.sakugizi.ui.components.SakuIcon
import com.edric.sakugizi.ui.components.SakuMascot
import com.edric.sakugizi.ui.components.SakuSectionHeading
import com.edric.sakugizi.ui.components.SakuUiCatalog
import com.edric.sakugizi.ui.components.UiBodyData
import com.edric.sakugizi.ui.components.UiUserProfile
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCarbsBg
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveSoftBg
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuDivider
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuProteinBg
import com.edric.sakugizi.ui.theme.SakuProteinText
import com.edric.sakugizi.ui.theme.SakuSageCardBg
import com.edric.sakugizi.ui.theme.SakuSageCardBorder
import com.edric.sakugizi.ui.theme.SakuSageDivider
import com.edric.sakugizi.ui.theme.SakuSageHeadingText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuTealBg
import kotlin.math.roundToInt

private data class ProfileMenuRowData(
    val title: String,
    val desc: String,
    val icon: String,
    val bg: Color,
    val iconColor: Color,
    val onClick: () -> Unit
)

/**
 * S22 (Profile Hub) & S28 (Logout Confirmation Sheet) — Tab Profil.
 */
@Composable
fun ProfileHubView(
    profile: UiUserProfile,
    onOpenBudget: () -> Unit,
    onOpenBody: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenTarget: () -> Unit,
    onOpenAccount: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutSheet by remember { mutableStateOf(false) }

    val bmr = SakuUiCatalog.calculateBmr(profile.body)
    val tdee = SakuUiCatalog.calculateTdee(profile.body, profile.activityFactor, profile.tdeeCalibration)
    val savedActivity = SakuUiCatalog.activityOptions.find { it.factor == profile.activityFactor }

    val nutritionRows = listOf(
        ProfileMenuRowData(
            title = "Anggaran Makan",
            desc = if (profile.dailyBudget > 0) {
                "${SakuUiCatalog.formatRupiah(profile.dailyBudget.roundToInt())} / hari"
            } else {
                "Belum diatur · Boleh diisi nanti"
            },
            icon = "wallet",
            bg = SakuTealBg,
            iconColor = Color(0xFF357764),
            onClick = onOpenBudget
        ),
        ProfileMenuRowData(
            title = "Data Tubuh & BMR",
            desc = profile.body?.let {
                "${SakuUiCatalog.formatFloatClean(it.weightKg)} kg · ${SakuUiCatalog.formatFloatClean(it.heightCm)} cm · ${it.age} thn"
            } ?: "Kenali kebutuhan energi dasarmu",
            icon = "heart",
            bg = SakuCaloriePeachBg,
            iconColor = Color(0xFF9B6047),
            onClick = onOpenBody
        ),
        ProfileMenuRowData(
            title = "Aktivitas & TDEE",
            desc = if (profile.activityFactor != null) {
                val calLabel = if (profile.tdeeCalibration != 0) {
                    " · Kalibrasi ${if (profile.tdeeCalibration > 0) "+" else ""}${profile.tdeeCalibration}"
                } else {
                    ""
                }
                "${savedActivity?.name ?: "Tersimpan"}$calLabel"
            } else {
                "Belum diatur · Sesuaikan aktivitasmu"
            },
            icon = "fire",
            bg = SakuCarbsBg,
            iconColor = Color(0xFF8A6B30),
            onClick = onOpenActivity
        ),
        ProfileMenuRowData(
            title = "Target Gizi",
            desc = if (!profile.targetGoal.isNullOrBlank()) {
                "${profile.targetGoal} · ${SakuUiCatalog.formatNumber(profile.goalKcal)} kkal"
            } else {
                "Target awal · Sesuaikan denganmu"
            },
            icon = "leaf",
            bg = SakuFatBg,
            iconColor = Color(0xFF7C5A99),
            onClick = onOpenTarget
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 24.dp)
    ) {
        // Identity Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE6F1DF))
                    .border(4.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                SakuMascot(small = true)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "RUANG KECIL UNTUKMU",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = SakuSecondaryText
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = profile.name,
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    color = SakuPrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (!profile.username.isNullOrBlank()) "@${profile.username}" else "Teman Saku · Mode lokal",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 13.sp,
                    color = SakuSecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onOpenAccount,
                shape = CircleShape,
                color = SakuCardSurface,
                border = BorderStroke(1.dp, Color(0xFFE5E6DC)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SakuIcon(name = "edit", tint = Color(0xFF54725B), modifier = Modifier.size(18.dp))
                }
            }
        }

        // Sage Summary Card ("Sekilas tentangmu")
        Spacer(Modifier.height(22.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(SakuSageCardBg)
                .border(1.dp, SakuSageCardBorder, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sekilas tentangmu",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = SakuSageHeadingText
                )
                SakuIcon(name = "leaf", tint = Color(0xFF547E58), modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricColumn(label = "BMR", value = bmr, modifier = Modifier.weight(1f))
                Box(modifier = Modifier.width(1.dp).height(46.dp).background(SakuSageDivider))
                MetricColumn(label = "TDEE", value = tdee, modifier = Modifier.weight(1f))
                Box(modifier = Modifier.width(1.dp).height(46.dp).background(SakuSageDivider))
                MetricColumn(label = "Target", value = profile.goalKcal, modifier = Modifier.weight(1f))
            }

            if (bmr == 0) {
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .drawBehind {
                            drawRoundRect(
                                color = Color(0xFF9FBC96),
                                cornerRadius = CornerRadius(12.dp.toPx()),
                                style = Stroke(
                                    width = 1.2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                                )
                            )
                        }
                        .clickable(onClick = onOpenBody)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Lengkapi datamu · Boleh nanti",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = SakuSageHeadingText
                    )
                }
            }
        }

        // Keuangan & Gizi Group
        Spacer(Modifier.height(24.dp))
        SakuSectionHeading(title = "Keuangan & Gizi")
        Spacer(Modifier.height(10.dp))
        SakuCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            nutritionRows.forEachIndexed { idx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .clickable(onClick = row.onClick)
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(row.bg),
                        contentAlignment = Alignment.Center
                    ) {
                        SakuIcon(name = row.icon, tint = row.iconColor, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = row.title,
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = SakuPrimaryText
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = row.desc,
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 12.sp,
                            color = SakuSecondaryText
                        )
                    }
                    SakuIcon(name = "arrow", tint = SakuSecondaryText, modifier = Modifier.size(18.dp))
                }
                if (idx < nutritionRows.lastIndex) {
                    HorizontalDivider(color = SakuDivider)
                }
            }
        }

        // Akun Group
        Spacer(Modifier.height(22.dp))
        SakuSectionHeading(title = "Akun")
        Spacer(Modifier.height(10.dp))
        SakuCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clickable(onClick = onOpenAccount)
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SakuProteinBg),
                    contentAlignment = Alignment.Center
                ) {
                    SakuIcon(name = "Profil", tint = SakuProteinText, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = "Ubah Nama Panggilan & Sandi",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = SakuPrimaryText,
                    modifier = Modifier.weight(1f)
                )
                SakuIcon(name = "arrow", tint = SakuSecondaryText, modifier = Modifier.size(18.dp))
            }

            HorizontalDivider(color = SakuDivider)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clickable { showLogoutSheet = true }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SakuDestructiveSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    SakuIcon(name = "back", tint = SakuDestructiveText, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = "Keluar",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = SakuDestructiveText,
                    modifier = Modifier.weight(1f)
                )
                SakuIcon(name = "arrow", tint = SakuDestructiveText, modifier = Modifier.size(18.dp))
            }
        }

        // Footer Links
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(CircleShape)
                .clickable(onClick = onReplayOnboarding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Kenalan lagi dengan Saku",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuActivePillText
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Datamu opsional, kamu yang pegang kendali.\nPratinjau lokal · Bukan akun daring.",
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            lineHeight = 19.sp,
            color = SakuSecondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showLogoutSheet) {
        SakuConfirmBottomSheet(
            title = "Keluar dari akun?",
            message = "Kamu akan kembali ke Mode Tamu (Kalkulator Gizi). Data lokal tetap tersimpan di perangkat ini.",
            confirmLabel = "Ya, Keluar",
            cancelLabel = "Batal",
            onConfirm = {
                showLogoutSheet = false
                onLogout()
            },
            onDismiss = { showLogoutSheet = false }
        )
    }
}

@Composable
private fun MetricColumn(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            color = Color(0xFF526D54)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (value > 0) SakuUiCatalog.formatNumber(value) else "—",
            fontFamily = SakuHeadingFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 19.sp,
            color = SakuPrimaryText
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = if (value > 0) "kkal / hari" else "Belum diisi",
            fontFamily = SakuBodyFontFamily,
            fontSize = 11.sp,
            color = Color(0xFF526D54)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S22 — Profil Hub")
@Composable
private fun ProfileHubViewPreview() {
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            ProfileHubView(
                profile = UiUserProfile(
                    name = "Nadia",
                    username = "nadia_sehat",
                    goalKcal = 1800,
                    dailyBudget = 50000.0,
                    body = UiBodyData(sex = "Perempuan", age = 22, weightKg = 55f, heightCm = 160f),
                    activityFactor = 1.55,
                    targetGoal = "Pertahankan Berat Badan"
                ),
                onOpenBudget = {},
                onOpenBody = {},
                onOpenActivity = {},
                onOpenTarget = {},
                onOpenAccount = {},
                onReplayOnboarding = {},
                onLogout = {}
            )
        }
    }
}
