package com.edric.sakugizi.ui.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.components.FoodArt
import com.edric.sakugizi.ui.components.SakuCard
import com.edric.sakugizi.ui.components.SakuFilterChipRow
import com.edric.sakugizi.ui.components.SakuIcon
import com.edric.sakugizi.ui.components.SakuPrimaryButton
import com.edric.sakugizi.ui.components.SakuSearchBar
import com.edric.sakugizi.ui.components.SakuSecondaryButton
import com.edric.sakugizi.ui.components.SakuSectionHeading
import com.edric.sakugizi.ui.components.SakuSegmentedControl
import com.edric.sakugizi.ui.components.SakuTextField
import com.edric.sakugizi.ui.components.SakuUiCatalog
import com.edric.sakugizi.ui.components.UiNutritionItem
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCaloriePeachText
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCardBorder
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveSoftBg
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuFoodTileBg
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSageWeightBg
import com.edric.sakugizi.ui.theme.SakuSageWeightText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuSelectedBorder
import com.edric.sakugizi.ui.theme.SakuSelectedSurface
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * S05 (Cari Nama Makanan), S06 (Atur Porsi), S07 & S08 (Racik Bahan).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorView(
    loggedIn: Boolean,
    onShowResult: (UiNutritionItem) -> Unit
) {
    var mode by remember { mutableStateOf("Cari Nama Makanan") }
    var filter by remember { mutableStateOf("Populer") }
    var searchQuery by remember { mutableStateOf("") }
    var chosenFood by remember { mutableStateOf<UiNutritionItem?>(null) }
    var measure by remember { mutableStateOf("porsi") }
    var quantityText by remember { mutableStateOf("1") }

    // Racik Bahan states
    var ingredientInput by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var weightText by remember { mutableStateOf("150") }
    var unit by remember { mutableStateOf("g") }
    var basket by remember { mutableStateOf<List<UiNutritionItem>>(emptyList()) }
    var mixName by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf("") }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val filteredMenus = remember(filter, searchQuery) {
        SakuUiCatalog.menuData.filter { item ->
            (filter == "Populer" || item.category == filter) &&
                item.name.contains(searchQuery.trim(), ignoreCase = true)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Status Badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Kalkulator Gizi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SakuPrimaryText
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SakuMintTint)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (loggedIn) "Akun Aktif" else "Mode Tamu",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = SakuActivePillText
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Kenali gizinya, nikmati makanannya.",
                style = MaterialTheme.typography.bodyLarge,
                color = SakuSecondaryText
            )
        }

        // Mode Segmented Control
        item {
            Spacer(Modifier.height(4.dp))
            SakuSegmentedControl(
                options = listOf("Cari Nama Makanan", "Racik Bahan"),
                selected = mode,
                onSelect = {
                    mode = it
                    validationError = ""
                }
            )
        }

        if (mode == "Cari Nama Makanan") {
            // S05 Search + Filter Pills
            item {
                SakuSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Ketik nama menu (cth: Nasi Goreng, Soto)..."
                )
                Spacer(Modifier.height(12.dp))
                SakuFilterChipRow(
                    items = listOf("Populer", "Lauk Rumahan", "Sarapan", "Minuman"),
                    selected = filter,
                    onSelect = { filter = it }
                )
                Spacer(Modifier.height(14.dp))
                SakuSectionHeading(title = "Enak & sering dicari")
            }

            if (filteredMenus.isEmpty()) {
                item {
                    Text(
                        text = "Menu belum ketemu.\nCoba kata lain atau racik dari bahan, yuk.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SakuSecondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp)
                    )
                }
            } else {
                items(filteredMenus, key = { it.name }) { food ->
                    val isSelected = chosenFood?.name == food.name
                    Surface(
                        onClick = {
                            chosenFood = food
                            measure = "porsi"
                            quantityText = "1"
                            scope.launch {
                                listState.animateScrollToItem(filteredMenus.size + 2)
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) SakuSelectedSurface else SakuCardSurface,
                        border = BorderStroke(1.dp, if (isSelected) SakuSelectedBorder else SakuCardBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SakuFoodTileBg)
                                    .padding(2.dp)
                            ) {
                                FoodArt(kind = food.kind)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = food.name,
                                    fontFamily = SakuHeadingFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = SakuPrimaryText
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${food.amount} · ${SakuUiCatalog.formatFloatClean(food.weight)} ${food.unit}",
                                    fontFamily = SakuBodyFontFamily,
                                    fontSize = 12.sp,
                                    color = SakuSecondaryText
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SakuCaloriePeachBg)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${food.kcal} kkal",
                                        fontFamily = SakuBodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = SakuCaloriePeachText
                                    )
                                }
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                SakuIcon(name = "arrow", tint = SakuActivePillText, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Hitung",
                                    fontFamily = SakuBodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = SakuActivePillText
                                )
                            }
                        }
                    }
                }
            }

            // S06 — Portion Adjuster Card
            chosenFood?.let { selected ->
                item {
                    val qtyVal = quantityText.toFloatOrNull() ?: 0f
                    val minVal = if (measure == "porsi") 0.5f else 1f
                    val step = if (measure == "porsi") 0.5f else 10f
                    val isQtyValid = qtyVal > 0f && qtyVal <= 10000f

                    Spacer(Modifier.height(4.dp))
                    SakuCard(contentPadding = PaddingValues(20.dp)) {
                        SakuSectionHeading(title = "Atur porsi ${selected.name}")
                        Spacer(Modifier.height(12.dp))
                        SakuFilterChipRow(
                            items = listOf("porsi", selected.unit),
                            selected = measure,
                            onSelect = { nextUnit ->
                                measure = nextUnit
                                quantityText = if (nextUnit == "porsi") {
                                    "1"
                                } else {
                                    SakuUiCatalog.formatFloatClean(selected.weight)
                                }
                            }
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SakuSecondaryButton(
                                text = "−",
                                enabled = qtyVal > minVal,
                                onClick = {
                                    val next = max(minVal, qtyVal - step)
                                    quantityText = SakuUiCatalog.formatFloatClean(next)
                                },
                                modifier = Modifier.widthIn(min = 48.dp)
                            )
                            SakuTextField(
                                value = quantityText,
                                onValueChange = { quantityText = it },
                                placeholder = "1",
                                textAlign = TextAlign.Center,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = measure,
                                fontFamily = SakuBodyFontFamily,
                                fontSize = 14.sp,
                                color = SakuSecondaryText
                            )
                            SakuSecondaryButton(
                                text = "+",
                                enabled = qtyVal < 10000f,
                                onClick = {
                                    val next = min(10000f, qtyVal + step)
                                    quantityText = SakuUiCatalog.formatFloatClean(next)
                                },
                                modifier = Modifier.widthIn(min = 48.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        SakuPrimaryButton(
                            text = "Lihat Nilai Gizi",
                            enabled = isQtyValid,
                            onClick = {
                                val targetWeight = if (measure == "porsi") qtyVal * selected.weight else qtyVal
                                onShowResult(SakuUiCatalog.scaleFood(selected, targetWeight))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            // S07 & S08 — Racik Bahan
            item {
                val filteredIngredients = SakuUiCatalog.ingredients.filter {
                    ingredientInput.isBlank() || it.name.contains(ingredientInput.trim(), ignoreCase = true)
                }

                SakuCard(contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = "Pilih bahan",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = SakuPrimaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded && filteredIngredients.isNotEmpty(),
                        onExpandedChange = { dropdownExpanded = it }
                    ) {
                        SakuTextField(
                            value = ingredientInput,
                            onValueChange = { input ->
                                ingredientInput = input
                                dropdownExpanded = true
                                val match = SakuUiCatalog.ingredients.find { it.name.equals(input.trim(), ignoreCase = true) }
                                if (match != null) unit = match.unit
                            },
                            placeholder = "Beras putih, Dada ayam, Susu UHT",
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true)
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded && filteredIngredients.isNotEmpty(),
                            onDismissRequest = { dropdownExpanded = false },
                            containerColor = SakuCardSurface
                        ) {
                            filteredIngredients.forEach { item ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${item.name} (${item.unit})",
                                            fontFamily = SakuBodyFontFamily,
                                            fontSize = 14.sp,
                                            color = SakuPrimaryText
                                        )
                                    },
                                    onClick = {
                                        ingredientInput = item.name
                                        unit = item.unit
                                        dropdownExpanded = false
                                        validationError = ""
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Takaran",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = SakuPrimaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SakuTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            placeholder = "150",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        SakuFilterChipRow(
                            items = listOf("g", "ml"),
                            selected = unit,
                            onSelect = { unit = it }
                        )
                    }

                    if (validationError.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = validationError,
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 13.sp,
                            color = SakuDestructiveText
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    SakuSecondaryButton(
                        text = "+ Tambah ke Daftar Bahan",
                        onClick = {
                            val matched = SakuUiCatalog.ingredients.find {
                                it.name.equals(ingredientInput.trim(), ignoreCase = true)
                            }
                            val parsedWeight = weightText.toFloatOrNull() ?: 0f
                            if (matched == null || parsedWeight <= 0f || parsedWeight > 10000f || unit != matched.unit) {
                                validationError = "Pilih bahan dari daftar dan gunakan satuan yang sesuai, ya."
                            } else {
                                basket = basket + SakuUiCatalog.scaleFood(matched, parsedWeight)
                                ingredientInput = ""
                                validationError = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                SakuSectionHeading(title = "Daftar Bahan Kamu — ${basket.size} item")
                if (basket.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Nama Racikan (opsional)",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 13.sp,
                        color = SakuSecondaryText
                    )
                    Spacer(Modifier.height(6.dp))
                    SakuTextField(
                        value = mixName,
                        onValueChange = { mixName = it },
                        placeholder = "cth: Omelet Keju"
                    )
                }
            }

            if (basket.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FoodArt(kind = "veg", large = true)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Racikan lezat dimulai dari satu bahan.",
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 14.sp,
                            color = SakuSecondaryText
                        )
                    }
                }
            } else {
                items(basket, key = { it.id }) { item ->
                    SakuCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FoodArt(kind = item.kind)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontFamily = SakuHeadingFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = SakuPrimaryText
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SakuSageWeightBg)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${SakuUiCatalog.formatFloatClean(item.weight)} ${item.unit}",
                                        fontFamily = SakuBodyFontFamily,
                                        fontSize = 12.sp,
                                        color = SakuSageWeightText
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        ingredientInput = item.name
                                        weightText = SakuUiCatalog.formatFloatClean(item.weight)
                                        unit = item.unit
                                        basket = basket.filterNot { it.id == item.id }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                SakuIcon(name = "edit", tint = Color(0xFF526D58), modifier = Modifier.size(18.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SakuDestructiveSoftBg)
                                    .clickable { basket = basket.filterNot { it.id == item.id } },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "×",
                                    fontSize = 20.sp,
                                    color = SakuDestructiveText
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                SakuPrimaryButton(
                    text = "Hitung Total Gizi",
                    enabled = basket.isNotEmpty(),
                    onClick = {
                        val totalKcal = basket.sumOf { it.kcal }
                        val totalCarbs = (basket.sumOf { it.carbs.toDouble() } * 10).roundToInt() / 10f
                        val totalProtein = (basket.sumOf { it.protein.toDouble() } * 10).roundToInt() / 10f
                        val totalFat = (basket.sumOf { it.fat.toDouble() } * 10).roundToInt() / 10f
                        val grams = basket.filter { it.unit == "g" }.sumOf { it.weight.toDouble() }.toFloat()
                        val ml = basket.filter { it.unit == "ml" }.sumOf { it.weight.toDouble() }.toFloat()
                        val amountStr = listOfNotNull(
                            if (grams > 0f) "${SakuUiCatalog.formatFloatClean(grams)} g" else null,
                            if (ml > 0f) "${SakuUiCatalog.formatFloatClean(ml)} ml" else null
                        ).joinToString(" + ")

                        onShowResult(
                            UiNutritionItem(
                                name = mixName.trim().ifEmpty { "Racikan Bahan (${basket.size} item)" },
                                amount = amountStr,
                                weight = if (grams > 0f) grams else ml,
                                unit = if (grams > 0f && ml > 0f) "campuran" else if (grams > 0f) "g" else "ml",
                                kcal = totalKcal,
                                carbs = totalCarbs,
                                protein = totalProtein,
                                fat = totalFat,
                                kind = "meal",
                                category = "Racikan"
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Footer disclaimer
        item {
            Text(
                text = "Data gizi contoh per takaran, bukan basis data lengkap.\nBahan ditimbang mentah, kecuali disebutkan lain.",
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

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S05 — Kalkulator Gizi")
@Composable
private fun CalculatorViewPreview() {
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            CalculatorView(
                loggedIn = false,
                onShowResult = {}
            )
        }
    }
}
