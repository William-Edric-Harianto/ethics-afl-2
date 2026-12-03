package com.edric.sakugizi.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.components.SakuBackLink
import com.edric.sakugizi.ui.components.SakuCard
import com.edric.sakugizi.ui.components.SakuFilterChipRow
import com.edric.sakugizi.ui.components.SakuPageTitle
import com.edric.sakugizi.ui.components.SakuPrimaryButton
import com.edric.sakugizi.ui.components.SakuTextField
import com.edric.sakugizi.ui.components.SakuUiCatalog
import com.edric.sakugizi.ui.components.UiStockItem
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuTealBg
import com.edric.sakugizi.ui.theme.SakuTealText
import java.util.UUID

/**
 * S19 — Isi Kulkas: Tambah ke Kulkas (Add Stock Form).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFridgeItemView(
    stock: List<UiStockItem>,
    onBack: () -> Unit,
    onSaved: (updatedStock: List<UiStockItem>, message: String) -> Unit
) {
    var categoryPill by remember { mutableStateOf("Bahan Makanan") }
    var nameInput by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var qtyText by remember { mutableStateOf("250") }
    var unit by remember { mutableStateOf("g") }

    val mappedCategory = if (categoryPill == "Bahan Makanan") "Bahan Mentah" else "Makanan Jadi"
    val catalogForCategory = remember(mappedCategory) {
        SakuUiCatalog.stockCatalog.filter { it.category == mappedCategory }
    }
    val filteredSuggestions = remember(catalogForCategory, nameInput) {
        catalogForCategory.filter {
            nameInput.isBlank() || it.name.contains(nameInput.trim(), ignoreCase = true)
        }
    }
    val matchedItem = catalogForCategory.find { it.name.equals(nameInput.trim(), ignoreCase = true) }
    val qtyVal = qtyText.toIntOrNull() ?: 0
    val isValid = matchedItem != null && qtyVal in 1..100000 && unit == matchedItem.unit

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuBackLink(onClick = onBack)
        Spacer(Modifier.height(6.dp))
        SakuPageTitle(
            title = "Tambah ke Kulkas",
            description = "Catat yang ada, masak dengan lebih tenang."
        )
        Spacer(Modifier.height(16.dp))

        SakuFilterChipRow(
            items = listOf("Bahan Makanan", "Menu Jadi"),
            selected = categoryPill,
            onSelect = { next ->
                categoryPill = next
                nameInput = ""
            }
        )

        Spacer(Modifier.height(18.dp))
        SakuCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "Nama Bahan / Makanan",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = dropdownExpanded && filteredSuggestions.isNotEmpty(),
                onExpandedChange = { dropdownExpanded = it }
            ) {
                SakuTextField(
                    value = nameInput,
                    onValueChange = { input ->
                        nameInput = input
                        dropdownExpanded = true
                        val found = catalogForCategory.find { it.name.equals(input.trim(), ignoreCase = true) }
                        if (found != null) unit = found.unit
                    },
                    placeholder = "cth: Telur ayam, Susu UHT",
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true)
                )
                ExposedDropdownMenu(
                    expanded = dropdownExpanded && filteredSuggestions.isNotEmpty(),
                    onDismissRequest = { dropdownExpanded = false },
                    containerColor = SakuCardSurface
                ) {
                    filteredSuggestions.forEach { item ->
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
                                nameInput = item.name
                                unit = item.unit
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Berat/Volume Bersih",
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
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    placeholder = "250",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                SakuFilterChipRow(
                    items = listOf("g", "ml"),
                    selected = unit,
                    onSelect = { unit = it }
                )
            }

            // Live Estimasi Harga Preview Box
            Spacer(Modifier.height(18.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SakuTealBg)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Estimasi Harga",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    color = SakuTealText
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isValid) {
                        SakuUiCatalog.formatRupiah(qtyVal.toLong() * (matchedItem?.ratePerUnit?.toLong() ?: 0L))
                    } else {
                        "—"
                    },
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    color = SakuTealText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (matchedItem != null) {
                        "${SakuUiCatalog.formatRupiah(matchedItem.ratePerUnit * 100)} per 100 ${matchedItem.unit} · Harga contoh"
                    } else {
                        "Pilih nama dari daftar untuk menghitung harga."
                    },
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    color = SakuTealText
                )
            }

            if (matchedItem != null && unit != matchedItem.unit) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Gunakan satuan ${matchedItem.unit} untuk bahan ini, ya.",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 13.sp,
                    color = SakuDestructiveText
                )
            }

            Spacer(Modifier.height(18.dp))
            SakuPrimaryButton(
                text = "Simpan ke Kulkas",
                enabled = isValid,
                onClick = {
                    val m = matchedItem ?: return@SakuPrimaryButton
                    val existing = stock.find { it.name == m.name && it.unit == unit }
                    val nextStock = if (existing != null) {
                        stock.map { if (it.id == existing.id) it.copy(qty = it.qty + qtyVal) else it }
                    } else {
                        stock + UiStockItem(
                            id = UUID.randomUUID().toString(),
                            name = m.name,
                            qty = qtyVal,
                            unit = m.unit,
                            ratePerUnit = m.ratePerUnit,
                            kind = m.kind,
                            category = m.category
                        )
                    }
                    onSaved(nextStock, "Bahan berhasil disimpan ke kulkas!")
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "Harga contoh lokal, bukan harga pasar langsung.\nHarga sebenarnya bisa berbeda di tempatmu.",
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = SakuSecondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S19 — Tambah ke Kulkas")
@Composable
private fun AddFridgeItemViewPreview() {
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            AddFridgeItemView(
                stock = SakuUiCatalog.initialStock,
                onBack = {},
                onSaved = { _, _ -> }
            )
        }
    }
}
