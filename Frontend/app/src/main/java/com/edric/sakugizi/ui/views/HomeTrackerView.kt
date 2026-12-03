package com.edric.sakugizi.ui.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.components.FoodArt
import com.edric.sakugizi.ui.components.SakuCard
import com.edric.sakugizi.ui.components.SakuIcon
import com.edric.sakugizi.ui.components.SakuMascot
import com.edric.sakugizi.ui.components.SakuSectionHeading
import com.edric.sakugizi.ui.components.SakuSegmentedControl
import com.edric.sakugizi.ui.components.SakuUiCatalog
import com.edric.sakugizi.ui.components.UiFoodEntry
import com.edric.sakugizi.ui.components.UiUserProfile
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCaloriePeachText
import com.edric.sakugizi.ui.theme.SakuCalorieRingArc
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCarbsBarDaily
import com.edric.sakugizi.ui.theme.SakuCarbsBg
import com.edric.sakugizi.ui.theme.SakuCardBorder
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuDivider
import com.edric.sakugizi.ui.theme.SakuFatBar
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuFatTileText
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuProteinBarDaily
import com.edric.sakugizi.ui.theme.SakuProteinBg
import com.edric.sakugizi.ui.theme.SakuSageBarColor
import com.edric.sakugizi.ui.theme.SakuSageTargetLine
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuTealText
import com.edric.sakugizi.ui.theme.SakuTealTileBg
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * S13 (Daily Dashboard) & S14 (Weekly / Monthly Trends) — Tab Beranda.
 */
@Composable
fun HomeTrackerView(
    meals: List<UiFoodEntry>,
    profile: UiUserProfile,
    onDeleteMeal: (UiFoodEntry) -> Unit,
    onAddMealForSlot: (slot: String, date: String) -> Unit,
    onOpenBudget: () -> Unit,
    onOpenTarget: () -> Unit
) {
    var period by remember { mutableStateOf("Harian") }
    var dateOffset by remember { mutableIntStateOf(0) }
    var expandedSlots by remember { mutableStateOf(setOf("Sarapan")) }

    val todayKey = SakuUiCatalog.todayDateKey()
    val chosenDate = SakuUiCatalog.dateKeyOffset(dateOffset)
    val dateLabel = (if (dateOffset == 0) "Hari Ini, " else "") + SakuUiCatalog.formatShortDateFromOffset(dateOffset)

    fun slotOf(entry: UiFoodEntry): String = entry.slot ?: if (entry.kind == "banana") "Camilan" else "Sarapan"
    fun mealsForDay(key: String): List<UiFoodEntry> = meals.filter { (it.date ?: todayKey) == key }

    val dailyMeals = mealsForDay(chosenDate)
    val daySpent = profile.expenses.filter { it.date == chosenDate }.sumOf { it.amount }
    val count = when (period) {
        "Mingguan" -> 7
        "Bulanan" -> 30
        else -> 1
    }
    val seriesDates = (0 until count).map { i ->
        val off = dateOffset - count + i + 1
        off to mealsForDay(SakuUiCatalog.dateKeyOffset(off))
    }
    val allPeriodMeals = seriesDates.flatMap { it.second }
    val dailyKcal = dailyMeals.sumOf { it.kcal }
    val safeGoal = if (profile.goalKcal > 0) profile.goalKcal else 1800

    val carbsTarget = ((safeGoal * 0.50) / 4.0).roundToInt()
    val proteinTarget = ((safeGoal * 0.25) / 4.0).roundToInt()
    val fatTarget = ((safeGoal * 0.25) / 9.0).roundToInt()

    val avgCarbs = (allPeriodMeals.sumOf { it.carbs.toDouble() } / count).roundToInt()
    val avgProtein = (allPeriodMeals.sumOf { it.protein.toDouble() } / count).roundToInt()
    val avgFat = (allPeriodMeals.sumOf { it.fat.toDouble() } / count).roundToInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SENANG BERTEMU LAGI",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp,
                        color = Color(0xFF68746B)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Halo, ${profile.name}!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SakuPrimaryText
                    )
                }
                SakuMascot(small = true)
            }
        }

        // Date Navigator Pill
        item {
            Surface(
                shape = CircleShape,
                color = SakuCardSurface,
                border = BorderStroke(1.dp, Color(0xFFE8E6DC)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { dateOffset -= 1 },
                        contentAlignment = Alignment.Center
                    ) {
                        SakuIcon(name = "back", tint = SakuPrimaryText, contentDescription = "Tanggal sebelumnya")
                    }
                    Text(
                        text = dateLabel,
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = SakuPrimaryText
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { dateOffset += 1 },
                        contentAlignment = Alignment.Center
                    ) {
                        SakuIcon(name = "arrow", tint = SakuPrimaryText, contentDescription = "Tanggal berikutnya")
                    }
                }
            }
        }

        // Period Segmented Tabs
        item {
            SakuSegmentedControl(
                options = listOf("Harian", "Mingguan", "Bulanan"),
                selected = period,
                onSelect = { period = it }
            )
        }

        // Summary Card (S13 Daily Ring vs S14 Bar Chart)
        item {
            SakuCard(contentPadding = PaddingValues(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (period == "Harian") "Gizimu hari ini" else "Perjalanan gizimu",
                        style = MaterialTheme.typography.titleMedium,
                        color = SakuPrimaryText
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SakuCaloriePeachBg),
                        contentAlignment = Alignment.Center
                    ) {
                        SakuIcon(name = "fire", tint = Color(0xFFA3593F), modifier = Modifier.size(18.dp))
                    }
                }

                if (period == "Harian") {
                    val progress = (dailyKcal.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.size(176.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 12.dp.toPx()
                                val inset = strokePx / 2f
                                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                drawArc(
                                    color = SakuCaloriePeachBg,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = SakuCalorieRingArc,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = SakuUiCatalog.formatNumber(dailyKcal),
                                    fontFamily = SakuHeadingFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 32.sp,
                                    color = SakuPrimaryText
                                )
                                Text(
                                    text = "/ ${SakuUiCatalog.formatNumber(safeGoal)} kkal",
                                    fontFamily = SakuBodyFontFamily,
                                    fontSize = 12.sp,
                                    color = SakuSecondaryText
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SakuCaloriePeachBg)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Tersisa ${SakuUiCatalog.formatNumber(max(0, safeGoal - dailyKcal))} kkal",
                                        fontFamily = SakuBodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = SakuCaloriePeachText
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val avgKcal = (allPeriodMeals.sumOf { it.kcal }.toDouble() / count).roundToInt()
                    val dailyTotals = seriesDates.map { it.second.sumOf { m -> m.kcal } }
                    val chartMax = max(safeGoal * 1.2f, (dailyTotals.maxOrNull() ?: 0).toFloat()).coerceAtLeast(100f)

                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = SakuUiCatalog.formatNumber(avgKcal),
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp,
                            color = SakuPrimaryText
                        )
                        Text(
                            text = " kkal / hari",
                            fontFamily = SakuBodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = SakuSecondaryText,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                    ) {
                        val baselineY = size.height - 6.dp.toPx()
                        val usableH = size.height - 18.dp.toPx()
                        val targetY = baselineY - (safeGoal / chartMax) * usableH

                        drawLine(
                            color = SakuSageTargetLine,
                            start = Offset(0f, targetY),
                            end = Offset(size.width, targetY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                        )

                        val slotWidth = size.width / count
                        val barWidth = (slotWidth - if (count > 10) 3.dp.toPx() else 10.dp.toPx()).coerceAtLeast(3.dp.toPx())
                        dailyTotals.forEachIndexed { idx, kcal ->
                            val barH = ((kcal / chartMax) * usableH).coerceAtLeast(3.dp.toPx())
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            drawRoundRect(
                                color = SakuSageBarColor,
                                topLeft = Offset(left, baselineY - barH),
                                size = Size(barWidth, barH),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = SakuUiCatalog.formatShortDateFromOffset(seriesDates.first().first),
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 12.sp,
                            color = SakuSecondaryText
                        )
                        Text(
                            text = SakuUiCatalog.formatShortDateFromOffset(dateOffset),
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 12.sp,
                            color = SakuSecondaryText
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "– – Target harian · Hari tanpa catatan dihitung 0",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xFF536C57)
                    )
                    Spacer(Modifier.height(14.dp))
                }

                // Macro Progress Bars
                HorizontalDivider(color = SakuDivider)
                Spacer(Modifier.height(14.dp))
                val suffix = if (count > 1) " rata-rata" else ""
                MacroProgressBarRow("Karbohidrat$suffix", avgCarbs, carbsTarget, SakuCarbsBarDaily, SakuCarbsBg)
                Spacer(Modifier.height(12.dp))
                MacroProgressBarRow("Protein$suffix", avgProtein, proteinTarget, SakuProteinBarDaily, SakuProteinBg)
                Spacer(Modifier.height(12.dp))
                MacroProgressBarRow("Lemak$suffix", avgFat, fatTarget, SakuFatBar, SakuFatBg)
            }
        }

        // 2-Column Shortcut Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onOpenBudget,
                    shape = RoundedCornerShape(18.dp),
                    color = SakuTealTileBg,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 86.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SakuIcon(name = "wallet", tint = SakuTealText, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Sisa anggaran",
                                fontFamily = SakuBodyFontFamily,
                                fontSize = 12.sp,
                                color = SakuTealText
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (profile.dailyBudget > 0) {
                                SakuUiCatalog.formatRupiah((profile.dailyBudget - daySpent).roundToInt())
                            } else {
                                "Belum diatur"
                            },
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = SakuTealText
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (daySpent > 0) {
                                "Terpakai ${SakuUiCatalog.formatRupiah(daySpent)}"
                            } else {
                                "Belum ada belanja tercatat"
                            },
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 11.sp,
                            color = SakuTealText
                        )
                    }
                }

                Surface(
                    onClick = onOpenTarget,
                    shape = RoundedCornerShape(18.dp),
                    color = SakuFatBg,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 86.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SakuIcon(name = "leaf", tint = SakuFatTileText, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Target harian",
                                fontFamily = SakuBodyFontFamily,
                                fontSize = 12.sp,
                                color = SakuFatTileText
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${SakuUiCatalog.formatNumber(safeGoal)} kkal",
                            fontFamily = SakuHeadingFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = SakuFatTileText
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = profile.targetGoal ?: "Atur sesuai kebutuhanmu",
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 11.sp,
                            color = SakuFatTileText
                        )
                    }
                }
            }
        }

        // Meal Log Section Heading
        item {
            SakuSectionHeading(title = if (dateOffset == 0) "Catatan Makan Hari Ini" else "Catatan Makan")
        }

        // 4 Collapsible Meal Slot Accordions
        val slots = listOf(
            "Sarapan" to "egg",
            "Makan Siang" to "meal",
            "Makan Malam" to "veg",
            "Camilan" to "banana"
        )
        slots.forEach { (slotName, artKind) ->
            item(key = slotName) {
                val slotItems = dailyMeals.filter { slotOf(it) == slotName }
                val isOpen = slotName in expandedSlots
                val chevronRotation by animateFloatAsState(
                    targetValue = if (isOpen) 90f else 0f,
                    label = "chevron$slotName"
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SakuCardSurface,
                    border = BorderStroke(1.dp, SakuCardBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 60.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        expandedSlots = if (isOpen) expandedSlots - slotName else expandedSlots + slotName
                                    }
                                    .padding(end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FoodArt(kind = artKind, sizeDp = 50.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = slotName,
                                        fontFamily = SakuHeadingFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = SakuPrimaryText
                                    )
                                    Text(
                                        text = "${slotItems.sumOf { it.kcal }} kkal · ${slotItems.size} makanan",
                                        fontFamily = SakuBodyFontFamily,
                                        fontSize = 12.sp,
                                        color = SakuSecondaryText
                                    )
                                }
                                SakuIcon(
                                    name = "arrow",
                                    tint = Color(0xFF69796C),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .rotate(chevronRotation)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SakuMintTint)
                                    .clickable { onAddMealForSlot(slotName, chosenDate) },
                                contentAlignment = Alignment.Center
                            ) {
                                SakuIcon(name = "plus", tint = SakuBrandGreen, modifier = Modifier.size(20.dp))
                            }
                        }

                        AnimatedVisibility(visible = isOpen) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                HorizontalDivider(color = SakuDivider)
                                if (slotItems.isEmpty()) {
                                    Text(
                                        text = "Belum ada catatan. Ketuk + untuk menambah makananmu.",
                                        fontFamily = SakuBodyFontFamily,
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp,
                                        color = SakuSecondaryText,
                                        modifier = Modifier.padding(vertical = 18.dp)
                                    )
                                } else {
                                    slotItems.forEachIndexed { idx, entry ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = entry.name,
                                                    fontFamily = SakuHeadingFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = SakuPrimaryText
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = entry.amount,
                                                    fontFamily = SakuBodyFontFamily,
                                                    fontSize = 12.sp,
                                                    color = SakuSecondaryText
                                                )
                                                Spacer(Modifier.height(8.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    MacroMiniPill("K ${SakuUiCatalog.formatFloatClean(entry.carbs)} g", SakuCarbsBg)
                                                    MacroMiniPill("P ${SakuUiCatalog.formatFloatClean(entry.protein)} g", SakuProteinBg)
                                                    MacroMiniPill("L ${SakuUiCatalog.formatFloatClean(entry.fat)} g", SakuFatBg)
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .clickable { onDeleteMeal(entry) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                SakuIcon(name = "trash", tint = SakuDestructiveText, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        if (idx < slotItems.lastIndex) {
                                            HorizontalDivider(color = SakuDivider)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Encouraging Footer
        item {
            Text(
                text = "Langkah kecilmu hari ini tetap berarti.\nMode lokal · Data tersimpan di perangkat ini.",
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
private fun MacroProgressBarRow(
    label: String,
    value: Int,
    target: Int,
    barColor: Color,
    trackColor: Color
) {
    val ratio = (value.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = SakuBodyFontFamily,
                fontSize = 13.sp,
                color = Color(0xFF5E6C62)
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$value",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = SakuPrimaryText
                )
                Text(
                    text = " / $target g",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    color = SakuSecondaryText
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun MacroMiniPill(text: String, bg: Color) {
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
            color = Color(0xFF5A625B)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S13 — Beranda")
@Composable
private fun HomeTrackerViewPreview() {
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            HomeTrackerView(
                meals = SakuUiCatalog.initialMeals,
                profile = UiUserProfile(
                    name = "Nadia",
                    goalKcal = 1800,
                    dailyBudget = 50000.0,
                    targetGoal = "Pertahankan Berat Badan"
                ),
                onDeleteMeal = {},
                onAddMealForSlot = { _, _ -> },
                onOpenBudget = {},
                onOpenTarget = {}
            )
        }
    }
}
