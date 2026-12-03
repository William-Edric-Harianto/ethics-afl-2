package com.edric.sakugizi.ui.components

import androidx.compose.ui.graphics.Color
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCarbsBadgeBg
import com.edric.sakugizi.ui.theme.SakuCarbsBg
import com.edric.sakugizi.ui.theme.SakuCarbsBorder
import com.edric.sakugizi.ui.theme.SakuCarbsText
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPillNeutralBg
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuSelectedBorder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * UI-layer preview/prototype state types & static seed datasets extracted from
 * SakuGizi_UI_Documentation.pdf (Part 1.3 & Appendix A) and figma-practice-1/src/App.tsx.
 *
 * Domain models, ViewModels, Repositories, and Data layer files are intentionally kept empty
 * first and will replace these UI-local holders once wired up.
 */

enum class MainTab(val label: String) {
    Beranda("Beranda"),
    Hitung("Hitung"),
    Rencana("Rencana"),
    Kulkas("Kulkas"),
    Profil("Profil")
}

enum class AuthMode {
    Masuk,
    Daftar
}

enum class ProfileConfirmType {
    Exit,
    Body,
    Budget
}

data class UiBodyData(
    val sex: String = "",
    val age: Int = 0,
    val weightKg: Float = 0f,
    val heightCm: Float = 0f
)

data class UiExpense(
    val date: String,
    val amount: Long
)

data class UiUserProfile(
    val name: String = "Nadia",
    val goalKcal: Int = 1800,
    val dailyBudget: Double = 50000.0,
    val username: String? = null,
    val budgetPeriod: String = "Harian",
    val body: UiBodyData? = null,
    val activityFactor: Double? = null,
    val tdeeCalibration: Int = 0,
    val targetGoal: String? = null,
    val expenses: List<UiExpense> = emptyList()
)

data class UiFoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val amount: String,
    val kcal: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val kind: String,
    val date: String? = null,
    val slot: String? = null
)

data class UiNutritionItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val amount: String,
    val weight: Float,
    val unit: String,
    val kcal: Int,
    val carbs: Float,
    val protein: Float,
    val fat: Float,
    val kind: String,
    val category: String
)

data class UiStockCatalogItem(
    val name: String,
    val unit: String,
    val ratePerUnit: Int,
    val kind: String,
    val category: String
)

data class UiStockItem(
    val id: String,
    val name: String,
    val qty: Int,
    val unit: String,
    val ratePerUnit: Int,
    val kind: String,
    val category: String
)

data class UiRecipeNeed(
    val name: String,
    val qty: Int
)

data class UiRecipe(
    val name: String,
    val kind: String,
    val needs: List<UiRecipeNeed>
)

data class UiPlannedMeal(
    val id: String,
    val date: String,
    val slot: String,
    val recipeIndex: Int,
    val factor: Double,
    val logged: Boolean,
    val horizon: String,
    val useBudget: Boolean = true
)

data class UiRecipeComputed(
    val needs: List<UiRecipeNeed>,
    val price: Int,
    val food: UiFoodEntry
)

data class UiActivityOption(
    val name: String,
    val factor: Double,
    val desc: String,
    val iconKey: String,
    val bgColor: Color,
    val iconTint: Color
)

data class UiGoalOption(
    val name: String,
    val desc: String,
    val delta: Int,
    val deltaLabel: String,
    val iconKey: String,
    val bgColor: Color,
    val borderColor: Color,
    val badgeBgColor: Color,
    val accentTextColor: Color
)

sealed interface UiPendingAction {
    data class OpenTab(val tab: MainTab, val profileRoute: String? = null) : UiPendingAction
    data class SaveMeal(val food: UiFoodEntry, val slot: String) : UiPendingAction
}

object SakuUiCatalog {
    val localeId: Locale = Locale.forLanguageTag("id-ID")

    val menuData: List<UiNutritionItem> = listOf(
        UiNutritionItem(name = "Ayam Bakar Madu", amount = "1 porsi", weight = 150f, unit = "g", kcal = 285, carbs = 15f, protein = 27f, fat = 13f, kind = "chicken", category = "Lauk Rumahan"),
        UiNutritionItem(name = "Nasi Goreng Sayur", amount = "1 porsi", weight = 250f, unit = "g", kcal = 380, carbs = 54f, protein = 14f, fat = 12f, kind = "meal", category = "Sarapan"),
        UiNutritionItem(name = "Soto Ayam", amount = "1 mangkuk", weight = 300f, unit = "g", kcal = 240, carbs = 17f, protein = 25f, fat = 8f, kind = "meal", category = "Lauk Rumahan"),
        UiNutritionItem(name = "Telur Dadar", amount = "1 porsi", weight = 80f, unit = "g", kcal = 150, carbs = 2f, protein = 13f, fat = 10f, kind = "egg", category = "Sarapan"),
        UiNutritionItem(name = "Tumis Bayam", amount = "1 mangkuk", weight = 100f, unit = "g", kcal = 65, carbs = 7f, protein = 3f, fat = 3f, kind = "veg", category = "Lauk Rumahan"),
        UiNutritionItem(name = "Susu Rendah Lemak", amount = "1 gelas", weight = 200f, unit = "ml", kcal = 100, carbs = 10f, protein = 8f, fat = 3f, kind = "rice", category = "Minuman")
    )

    val ingredients: List<UiNutritionItem> = listOf(
        UiNutritionItem(name = "Beras putih", amount = "100 g", weight = 100f, unit = "g", kcal = 360, carbs = 79f, protein = 7f, fat = 1f, kind = "rice", category = "Bahan"),
        UiNutritionItem(name = "Dada ayam", amount = "100 g", weight = 100f, unit = "g", kcal = 165, carbs = 0f, protein = 31f, fat = 4f, kind = "chicken", category = "Bahan"),
        UiNutritionItem(name = "Telur ayam", amount = "100 g", weight = 100f, unit = "g", kcal = 143, carbs = 1f, protein = 13f, fat = 10f, kind = "egg", category = "Bahan"),
        UiNutritionItem(name = "Bayam", amount = "100 g", weight = 100f, unit = "g", kcal = 23, carbs = 4f, protein = 3f, fat = 0.4f, kind = "veg", category = "Bahan"),
        UiNutritionItem(name = "Susu UHT", amount = "100 ml", weight = 100f, unit = "ml", kcal = 61, carbs = 5f, protein = 3f, fat = 3f, kind = "rice", category = "Bahan"),
        UiNutritionItem(name = "Keju cheddar", amount = "100 g", weight = 100f, unit = "g", kcal = 403, carbs = 1f, protein = 25f, fat = 33f, kind = "egg", category = "Bahan")
    )

    val stockCatalog: List<UiStockCatalogItem> = listOf(
        UiStockCatalogItem("Beras putih", "g", 16, "rice", "Bahan Mentah"),
        UiStockCatalogItem("Dada ayam", "g", 55, "chicken", "Bahan Mentah"),
        UiStockCatalogItem("Telur ayam", "g", 30, "egg", "Bahan Mentah"),
        UiStockCatalogItem("Bayam", "g", 15, "veg", "Bahan Mentah"),
        UiStockCatalogItem("Susu UHT", "ml", 22, "rice", "Bahan Mentah"),
        UiStockCatalogItem("Keju cheddar", "g", 100, "egg", "Bahan Mentah"),
        UiStockCatalogItem("Ayam Bakar Madu", "g", 120, "chicken", "Makanan Jadi"),
        UiStockCatalogItem("Nasi Goreng Sayur", "g", 60, "meal", "Makanan Jadi"),
        UiStockCatalogItem("Soto Ayam", "g", 45, "meal", "Makanan Jadi"),
        UiStockCatalogItem("Telur Dadar", "g", 65, "egg", "Makanan Jadi")
    )

    val mealRecipes: List<UiRecipe> = listOf(
        UiRecipe(
            name = "Nasi, bayam & telur lembut",
            kind = "egg",
            needs = listOf(UiRecipeNeed("Beras putih", 90), UiRecipeNeed("Telur ayam", 100), UiRecipeNeed("Bayam", 80))
        ),
        UiRecipe(
            name = "Nasi ayam pelangi",
            kind = "meal",
            needs = listOf(UiRecipeNeed("Beras putih", 100), UiRecipeNeed("Dada ayam", 120), UiRecipeNeed("Bayam", 100))
        ),
        UiRecipe(
            name = "Nasi tim ayam & keju",
            kind = "chicken",
            needs = listOf(UiRecipeNeed("Beras putih", 90), UiRecipeNeed("Dada ayam", 100), UiRecipeNeed("Keju cheddar", 20))
        ),
        UiRecipe(
            name = "Nasi telur keju",
            kind = "egg",
            needs = listOf(UiRecipeNeed("Beras putih", 85), UiRecipeNeed("Telur ayam", 100), UiRecipeNeed("Keju cheddar", 15))
        )
    )

    val activityOptions: List<UiActivityOption> = listOf(
        UiActivityOption("Sangat Jarang", 1.2, "Banyak duduk, hampir tidak olahraga", "clock", SakuPillNeutralBg, SakuSecondaryText),
        UiActivityOption("Ringan", 1.375, "Olahraga ringan 1–3 hari/minggu", "leaf", SakuMintTint, SakuBrandGreen),
        UiActivityOption("Sedang", 1.55, "Olahraga sedang 3–5 hari/minggu", "heart", SakuCarbsBg, Color(0xFF9C7322)),
        UiActivityOption("Aktif", 1.725, "Olahraga rutin 6–7 hari/minggu", "fire", SakuCaloriePeachBg, Color(0xFFB55B3C)),
        UiActivityOption("Sangat Aktif", 1.9, "Aktivitas fisik berat / latihan 2x sehari", "bolt", SakuFatBg, Color(0xFF78529E))
    )

    val goalOptions: List<UiGoalOption> = listOf(
        UiGoalOption(
            name = "Turun Berat Badan",
            desc = "Defisit kalori sehat secara bertahap",
            delta = -500,
            deltaLabel = "-500 kkal",
            iconKey = "trendDown",
            bgColor = SakuMintTint,
            borderColor = SakuSelectedBorder,
            badgeBgColor = Color(0xFFD8F0E2),
            accentTextColor = Color(0xFF2F6E4B)
        ),
        UiGoalOption(
            name = "Pertahankan Berat Badan",
            desc = "Jaga berat badan dan pola makan seimbang",
            delta = 0,
            deltaLabel = "Sesuai TDEE",
            iconKey = "balance",
            bgColor = SakuCarbsBg,
            borderColor = SakuCarbsBorder,
            badgeBgColor = SakuCarbsBadgeBg,
            accentTextColor = SakuCarbsText
        ),
        UiGoalOption(
            name = "Naik Berat Badan",
            desc = "Surplus kalori bertahap untuk menambah massa",
            delta = 300,
            deltaLabel = "+300 kkal",
            iconKey = "trendUp",
            bgColor = SakuCaloriePeachBg,
            borderColor = Color(0xFFF0A68B),
            badgeBgColor = Color(0xFFFDE0D6),
            accentTextColor = Color(0xFF9C4F33)
        )
    )

    val initialMeals: List<UiFoodEntry> = listOf(
        UiFoodEntry(
            id = "seed-1",
            name = "Nasi, telur & tumis bayam",
            amount = "1 porsi · 07.30",
            kcal = 380,
            protein = 18f,
            carbs = 48f,
            fat = 13f,
            kind = "meal",
            slot = "Sarapan"
        ),
        UiFoodEntry(
            id = "seed-2",
            name = "Pisang & susu rendah lemak",
            amount = "1 porsi · 10.00",
            kcal = 180,
            protein = 7f,
            carbs = 29f,
            fat = 4f,
            kind = "banana",
            slot = "Camilan"
        )
    )

    val initialStock: List<UiStockItem> = listOf(
        UiStockItem("ayam", "Dada ayam", 500, "g", 55, "chicken", "Bahan Mentah"),
        UiStockItem("telur", "Telur ayam", 300, "g", 30, "egg", "Bahan Mentah"),
        UiStockItem("bayam", "Bayam", 200, "g", 15, "veg", "Bahan Mentah"),
        UiStockItem("beras", "Beras putih", 1000, "g", 16, "rice", "Bahan Mentah")
    )

    val periodDays: Map<String, Int> = mapOf(
        "Harian" to 1,
        "Mingguan" to 7,
        "Bulanan" to 30
    )

    fun formatNumber(value: Long): String = NumberFormat.getNumberInstance(localeId).format(value)
    fun formatNumber(value: Int): String = formatNumber(value.toLong())
    fun formatRupiah(value: Long): String = "Rp${formatNumber(value)}"
    fun formatRupiah(value: Int): String = "Rp${formatNumber(value.toLong())}"

    fun formatFloatClean(value: Float): String {
        val rounded = (value * 10f).roundToInt() / 10f
        return if (rounded == rounded.toInt().toFloat()) {
            rounded.toInt().toString()
        } else {
            rounded.toString()
        }
    }

    fun todayDateKey(): String = dateKeyOffset(0)

    fun dateKeyOffset(offsetDays: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(cal.time)
    }

    fun formatShortDateFromOffset(offsetDays: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        val sdf = SimpleDateFormat("d MMM", localeId)
        return sdf.format(cal.time)
    }

    fun formatShortDateFromKey(dateKey: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(dateKey) ?: return dateKey
            SimpleDateFormat("d MMM", localeId).format(date)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun currentTimeHHmm(): String {
        return SimpleDateFormat("HH.mm", localeId).format(Date())
    }

    fun calculateBmr(body: UiBodyData?): Int {
        if (body == null ||
            body.sex.isBlank() ||
            body.age < 18 || body.age > 100 ||
            body.weightKg < 25f || body.weightKg > 350f ||
            body.heightCm < 100f || body.heightCm > 240f
        ) {
            return 0
        }
        val sexOffset = if (body.sex == "Perempuan") -161.0 else 5.0
        return (10.0 * body.weightKg + 6.25 * body.heightCm - 5.0 * body.age + sexOffset).roundToInt()
    }

    fun calculateTdee(body: UiBodyData?, activityFactor: Double?, calibration: Int = 0): Int {
        val bmr = calculateBmr(body)
        if (bmr <= 0 || activityFactor == null) return 0
        return max(800, (bmr * activityFactor).roundToInt() + calibration)
    }

    fun scaleFood(item: UiNutritionItem, targetWeight: Float): UiNutritionItem {
        val factor = targetWeight / item.weight
        val cleanWeight = formatFloatClean(targetWeight)
        return item.copy(
            id = UUID.randomUUID().toString(),
            weight = targetWeight,
            amount = "$cleanWeight ${item.unit}",
            kcal = (item.kcal * factor).roundToInt(),
            carbs = ((item.carbs * factor) * 10f).roundToInt() / 10f,
            protein = ((item.protein * factor) * 10f).roundToInt() / 10f,
            fat = ((item.fat * factor) * 10f).roundToInt() / 10f
        )
    }

    fun recipeInfo(index: Int, factor: Double = 1.0): UiRecipeComputed {
        val recipe = mealRecipes[index.coerceIn(0, mealRecipes.lastIndex)]
        val needs = recipe.needs.map { n ->
            n.copy(qty = max(1, (n.qty * factor).roundToInt()))
        }
        val scaledFoods = needs.mapNotNull { need ->
            ingredients.find { it.name == need.name }?.let { scaleFood(it, need.qty.toFloat()) }
        }
        val totalKcal = scaledFoods.sumOf { it.kcal }
        val totalCarbs = scaledFoods.sumOf { it.carbs.toDouble() }.roundToInt().toFloat()
        val totalProtein = scaledFoods.sumOf { it.protein.toDouble() }.roundToInt().toFloat()
        val totalFat = scaledFoods.sumOf { it.fat.toDouble() }.roundToInt().toFloat()
        val price = needs.sumOf { need ->
            val rate = stockCatalog.find { it.name == need.name }?.ratePerUnit ?: 0
            need.qty * rate
        }
        val totalGrams = needs.sumOf { it.qty }
        val food = UiFoodEntry(
            name = recipe.name,
            amount = "1 porsi / $totalGrams g bahan",
            kcal = totalKcal,
            protein = totalProtein,
            carbs = totalCarbs,
            fat = totalFat,
            kind = recipe.kind
        )
        return UiRecipeComputed(needs = needs, price = price, food = food)
    }

    fun computeRecipeFactor(recipeIndex: Int, goalKcal: Int, dailyBudget: Double, useBudget: Boolean): Double {
        val base = recipeInfo(recipeIndex, 1.0)
        val safeGoal = if (goalKcal > 0) goalKcal.toDouble() else 1800.0
        val safeBudget = if (dailyBudget > 0) dailyBudget else 40000.0
        val kcalLimit = (safeGoal / 3.0) / max(1, base.food.kcal)
        val budgetLimit = if (useBudget) (safeBudget / 3.0) / max(1, base.price) else 10.0
        return max(0.15, min(kcalLimit, budgetLimit))
    }

    fun missingIngredients(stock: List<UiStockItem>, needs: List<UiRecipeNeed>): List<UiRecipeNeed> {
        return needs.filter { need ->
            val available = stock.filter { it.name == need.name && it.unit == "g" }.sumOf { it.qty }
            available < need.qty
        }
    }

    fun totalStockValue(stock: List<UiStockItem>): Long {
        return stock.sumOf { it.qty.toLong() * it.ratePerUnit.toLong() }
    }
}
