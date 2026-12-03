package com.edric.sakugizi.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.components.FoodArt
import com.edric.sakugizi.ui.components.IntroArt
import com.edric.sakugizi.ui.components.SakuCard
import com.edric.sakugizi.ui.components.SakuFilterChipRow
import com.edric.sakugizi.ui.components.SakuNoticeBanner
import com.edric.sakugizi.ui.components.SakuPrimaryButton
import com.edric.sakugizi.ui.components.SakuSecondaryButton
import com.edric.sakugizi.ui.components.SakuSwitchRow
import com.edric.sakugizi.ui.components.SakuUiCatalog
import com.edric.sakugizi.ui.components.UiFoodEntry
import com.edric.sakugizi.ui.components.UiPlannedMeal
import com.edric.sakugizi.ui.components.UiStockItem
import com.edric.sakugizi.ui.components.UiUserProfile
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCaloriePeachText
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCarbsBg
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuFoodTileBg
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuProteinBg
import com.edric.sakugizi.ui.theme.SakuSageDivider
import com.edric.sakugizi.ui.theme.SakuSagePlannerBg
import com.edric.sakugizi.ui.theme.SakuSageSubText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuTealText
import com.edric.sakugizi.ui.theme.SakuWarningBg
import com.edric.sakugizi.ui.theme.SakuWarningText
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * S15 (Empty State) & S17 (Generated Plan & Actions) — Tab Rencana.
 */
@Composable
fun PlannerView(
    plans: List<UiPlannedMeal>,
    stock: List<UiStockItem>,
    profile: UiUserProfile,
    activeHorizon: String,
    onHorizonChange: (String) -> Unit,
    onOpenSetup: () -> Unit,
    onUpdatePlans: (List<UiPlannedMeal>) -> Unit,
    onUpdateStock: (List<UiStockItem>) -> Unit,
    onLogPlannedMeal: (UiFoodEntry, String, String) -> Unit
) {
    var deductStock by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(SakuUiCatalog.todayDateKey()) }
    var localMessage by remember { mutableStateOf("") }

    val datesForHorizon = remember(plans, activeHorizon) {
        plans.filter { it.horizon == activeHorizon }.map { it.date }.distinct()
    }

    LaunchedEffect(activeHorizon, datesForHorizon) {
        if (datesForHorizon.isNotEmpty() && selectedDate !in datesForHorizon) {
            selectedDate = datesForHorizon.first()
        }
    }

    val visiblePlans = remember(plans, activeHorizon, selectedDate) {
        plans.filter {
            it.horizon == activeHorizon && (activeHorizon == "1 Kali Makan" || it.date == selectedDate)
        }
    }

    val totalKcal = visiblePlans.sumOf { SakuUiCatalog.recipeInfo(it.recipeIndex, it.factor).food.kcal }
    val totalCost = visiblePlans.sumOf { SakuUiCatalog.recipeInfo(it.recipeIndex, it.factor).price }
    val divisor = if (activeHorizon == "1 Kali Makan") 3.0 else 1.0
    val targetKcalBound = ((if (profile.goalKcal > 0) profile.goalKcal else 1800) / divisor).roundToInt()
    val targetBudgetBound = ((if (profile.dailyBudget > 0) profile.dailyBudget else 40000.0) / divisor).roundToInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Rencana Makan",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SakuPrimaryText
                )
                SakuSecondaryButton(
                    text = "+ Buat Rencana",
                    onClick = onOpenSetup
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Menu terencana, hari terasa lebih ringan.",
                style = MaterialTheme.typography.bodyLarge,
                color = SakuSecondaryText
            )
        }

        // Horizon Pills
        item {
            SakuFilterChipRow(
                items = listOf("1 Kali Makan", "1 Hari", "Beberapa Hari"),
                selected = activeHorizon,
                onSelect = { h ->
                    onHorizonChange(h)
                    val first = plans.firstOrNull { it.horizon == h }
                    if (first != null) selectedDate = first.date
                }
            )
        }

        // Date selector pills when non-single-meal and dates available
        if (activeHorizon != "1 Kali Makan" && datesForHorizon.isNotEmpty()) {
            item {
                SakuFilterChipRow(
                    items = datesForHorizon,
                    selected = selectedDate,
                    onSelect = { selectedDate = it },
                    labelMapper = { SakuUiCatalog.formatShortDateFromKey(it) }
                )
            }
        }

        if (localMessage.isNotEmpty()) {
            item {
                SakuNoticeBanner(message = localMessage)
            }
        }

        // 2-Column Summary Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SakuSagePlannerBg)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total Kalori Rencana",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        color = SakuSageSubText
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = SakuUiCatalog.formatNumber(totalKcal),
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = SakuPrimaryText
                        )
                        Text(
                            text = " / ${SakuUiCatalog.formatNumber(targetKcalBound)} kkal",
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 11.sp,
                            color = SakuSageSubText,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .width(1.dp)
                        .height(48.dp)
                        .background(SakuSageDivider)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Estimasi Biaya",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        color = SakuSageSubText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = SakuUiCatalog.formatRupiah(totalCost),
                        fontFamily = SakuHeadingFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = SakuPrimaryText
                    )
                    Text(
                        text = "/ ${SakuUiCatalog.formatRupiah(targetBudgetBound)}",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 11.sp,
                        color = SakuSageSubText
                    )
                }
            }
        }

        if (visiblePlans.isEmpty()) {
            // S15 — Empty State
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IntroArt(slide = 2)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Mau makan apa nanti?",
                        style = MaterialTheme.typography.titleLarge,
                        color = SakuPrimaryText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Belum ada rencana untuk pilihan ini.\nYuk, susun menu yang pas buatmu.",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = SakuSecondaryText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    SakuPrimaryButton(
                        text = "Buat Rencana Baru",
                        onClick = onOpenSetup
                    )
                }
            }
        } else {
            // S17 — Deduct Toggle + Plan Cards
            item {
                SakuSwitchRow(
                    label = "Kurangi stok saat dicatat dimakan",
                    checked = deductStock,
                    onCheckedChange = { deductStock = it }
                )
            }

            items(visiblePlans, key = { it.id }) { row ->
                val info = SakuUiCatalog.recipeInfo(row.recipeIndex, row.factor)
                val missing = SakuUiCatalog.missingIngredients(stock, info.needs)

                SakuCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SakuCaloriePeachBg)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = row.slot,
                                fontFamily = SakuBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = SakuCaloriePeachText
                            )
                        }
                        Text(
                            text = SakuUiCatalog.formatRupiah(info.price),
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = SakuTealText
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(SakuFoodTileBg)
                                .padding(2.dp)
                        ) {
                            FoodArt(kind = info.food.kind)
                        }
                        Text(
                            text = info.food.name,
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = SakuPrimaryText,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 4 Nutrition Badges
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PlanBadge("${info.food.kcal} kkal", SakuCaloriePeachBg)
                        PlanBadge("P ${SakuUiCatalog.formatFloatClean(info.food.protein)} g", SakuProteinBg)
                        PlanBadge("K ${SakuUiCatalog.formatFloatClean(info.food.carbs)} g", SakuCarbsBg)
                        PlanBadge("L ${SakuUiCatalog.formatFloatClean(info.food.fat)} g", SakuFatBg)
                    }

                    // Raw ingredient breakdown
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = info.needs.joinToString(" · ") { "${it.name} ${it.qty} g" },
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = SakuSecondaryText
                    )

                    // Fridge availability pill
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (missing.isEmpty()) SakuMintTint else SakuWarningBg)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (missing.isEmpty()) {
                                "✓ Bahan di Kulkas"
                            } else {
                                "Perlu beli ${missing.size} bahan / tambah stok"
                            },
                            fontFamily = SakuBodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = if (missing.isEmpty()) SakuActivePillText else SakuWarningText
                        )
                    }

                    // 2-Button Footer
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SakuSecondaryButton(
                            text = "Tukar Menu",
                            enabled = !row.logged,
                            containerColor = SakuCardSurface,
                            onClick = {
                                val nextRecipe = (row.recipeIndex + 1) % SakuUiCatalog.mealRecipes.size
                                val nextFactor = SakuUiCatalog.computeRecipeFactor(
                                    recipeIndex = nextRecipe,
                                    goalKcal = profile.goalKcal,
                                    dailyBudget = profile.dailyBudget,
                                    useBudget = row.useBudget
                                )
                                onUpdatePlans(
                                    plans.map {
                                        if (it.id == row.id) it.copy(recipeIndex = nextRecipe, factor = nextFactor) else it
                                    }
                                )
                                localMessage = "Menu ditukar & porsi disesuaikan kembali dengan targetmu."
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SakuPrimaryButton(
                            text = if (row.logged) "Sudah Dicatat" else "Catat Dimakan",
                            enabled = !row.logged,
                            onClick = {
                                if (deductStock && missing.isNotEmpty()) {
                                    localMessage = "Stok belum cukup. Tambah bahan atau matikan pengurangan stok untuk tetap mencatat."
                                    return@SakuPrimaryButton
                                }
                                if (deductStock) {
                                    // FIFO deduction across matching g rows
                                    val mutableStock = stock.map { it.copy() }.toMutableList()
                                    info.needs.forEach { need ->
                                        var remainingNeed = need.qty
                                        for (idx in mutableStock.indices) {
                                            val item = mutableStock[idx]
                                            if (item.name == need.name && item.unit == "g" && remainingNeed > 0) {
                                                val take = min(item.qty, remainingNeed)
                                                mutableStock[idx] = item.copy(qty = item.qty - take)
                                                remainingNeed -= take
                                            }
                                        }
                                    }
                                    onUpdateStock(mutableStock.filter { it.qty > 0 })
                                }
                                onLogPlannedMeal(info.food, row.slot, row.date)
                                onUpdatePlans(plans.map { if (it.id == row.id) it.copy(logged = true) else it })
                                localMessage = "Berhasil dicatat! Catatan tersedia di Beranda pada tanggal rencana."
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Disclaimer
        item {
            Text(
                text = "Estimasi bahan mentah, tanpa bumbu dan minyak tambahan.\nHarga dan nilai gizi memakai data contoh lokal.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = SakuSecondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun PlanBadge(text: String, bg: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontFamily = SakuBodyFontFamily,
            fontSize = 11.sp,
            color = Color(0xFF53665A)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S15 — Rencana Kosong")
@Composable
private fun PlannerEmptyViewPreview() {
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            PlannerView(
                plans = emptyList(),
                stock = SakuUiCatalog.initialStock,
                profile = UiUserProfile(),
                activeHorizon = "1 Hari",
                onHorizonChange = {},
                onOpenSetup = {},
                onUpdatePlans = {},
                onUpdateStock = {},
                onLogPlannedMeal = { _, _, _ -> }
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S17 — Rencana Aktif")
@Composable
private fun PlannerPopulatedViewPreview() {
    val today = SakuUiCatalog.todayDateKey()
    val samplePlans = listOf(
        UiPlannedMeal("p1", today, "Sarapan", 0, 1.0, false, "1 Hari"),
        UiPlannedMeal("p2", today, "Makan Siang", 1, 1.0, false, "1 Hari")
    )
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            PlannerView(
                plans = samplePlans,
                stock = SakuUiCatalog.initialStock,
                profile = UiUserProfile(),
                activeHorizon = "1 Hari",
                onHorizonChange = {},
                onOpenSetup = {},
                onUpdatePlans = {},
                onUpdateStock = {},
                onLogPlannedMeal = { _, _, _ -> }
            )
        }
    }
}
