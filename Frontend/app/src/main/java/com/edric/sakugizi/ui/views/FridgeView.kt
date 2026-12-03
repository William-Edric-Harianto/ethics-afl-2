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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.components.FoodArt
import com.edric.sakugizi.ui.components.IntroArt
import com.edric.sakugizi.ui.components.SakuCard
import com.edric.sakugizi.ui.components.SakuConfirmBottomSheet
import com.edric.sakugizi.ui.components.SakuFilterChipRow
import com.edric.sakugizi.ui.components.SakuIcon
import com.edric.sakugizi.ui.components.SakuModalBottomSheet
import com.edric.sakugizi.ui.components.SakuNoticeBanner
import com.edric.sakugizi.ui.components.SakuPrimaryButton
import com.edric.sakugizi.ui.components.SakuSearchBar
import com.edric.sakugizi.ui.components.SakuSecondaryButton
import com.edric.sakugizi.ui.components.SakuTextField
import com.edric.sakugizi.ui.components.SakuUiCatalog
import com.edric.sakugizi.ui.components.UiStockItem
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveOutlineBorder
import com.edric.sakugizi.ui.theme.SakuDestructiveOutlineText
import com.edric.sakugizi.ui.theme.SakuDestructiveSoftAltBg
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuDivider
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryGreen
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuPrimaryTextOnGreen
import com.edric.sakugizi.ui.theme.SakuSageWeightBg
import com.edric.sakugizi.ui.theme.SakuSageWeightText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuTealBg
import com.edric.sakugizi.ui.theme.SakuTealDarkText
import com.edric.sakugizi.ui.theme.SakuTealHeroBorder
import com.edric.sakugizi.ui.theme.SakuTealHeroEnd
import com.edric.sakugizi.ui.theme.SakuTealHeroStart
import com.edric.sakugizi.ui.theme.SakuTealSubText
import com.edric.sakugizi.ui.theme.SakuTealText
import kotlin.math.max
import kotlin.math.min

/**
 * S18 (Inventory List & Valuation), S20 (Subtract Stock Sheet), S21 (Clear Fridge Sheet) — Tab Kulkas.
 */
@Composable
fun FridgeView(
    stock: List<UiStockItem>,
    onUpdateStock: (List<UiStockItem>) -> Unit,
    onOpenAdd: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Semua") }
    var subtractItem by remember { mutableStateOf<UiStockItem?>(null) }
    var usedText by remember { mutableStateOf("50") }
    var showClearConfirm by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val shown = remember(stock, filter, query) {
        stock.filter { item ->
            (filter == "Semua" || item.category == filter) &&
                item.name.contains(query.trim(), ignoreCase = true)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 92.dp),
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
                        text = "Isi Kulkas",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SakuPrimaryText
                    )
                    Surface(
                        onClick = { if (stock.isNotEmpty()) showClearConfirm = true },
                        enabled = stock.isNotEmpty(),
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, SakuDestructiveOutlineBorder),
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Kosongkan",
                                fontFamily = SakuBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = if (stock.isNotEmpty()) SakuDestructiveOutlineText else Color(0xFF68716D)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Stok terjaga, nggak ada yang terbuang.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SakuSecondaryText
                )
            }

            // Valuation Hero Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(SakuTealHeroStart, SakuTealHeroEnd)))
                        .border(1.dp, SakuTealHeroBorder, RoundedCornerShape(22.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SakuIcon(name = "wallet", tint = Color(0xFF386E59), modifier = Modifier.size(18.dp))
                        Text(
                            text = "Estimasi Total Nilai Kulkas",
                            fontFamily = SakuBodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color(0xFF386E59)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = SakuUiCatalog.formatRupiah(SakuUiCatalog.totalStockValue(stock)),
                        fontFamily = SakuHeadingFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp,
                        letterSpacing = (-0.5).sp,
                        color = SakuTealDarkText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${stock.size} bahan tersimpan · Dihitung otomatis",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        color = SakuTealSubText
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SakuCardSurface)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Berdasarkan harga contoh lokal",
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 12.sp,
                            color = SakuTealSubText
                        )
                    }
                }
            }

            if (message.isNotEmpty()) {
                item { SakuNoticeBanner(message = message) }
            }

            // Search & Filter Pills
            item {
                SakuSearchBar(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Cari bahan di kulkas..."
                )
                Spacer(Modifier.height(12.dp))
                SakuFilterChipRow(
                    items = listOf("Semua", "Bahan Mentah", "Makanan Jadi"),
                    selected = filter,
                    onSelect = { filter = it }
                )
            }

            if (shown.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (stock.isEmpty()) {
                            IntroArt(slide = 1)
                        } else {
                            FoodArt(kind = "veg", large = true)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (stock.isEmpty()) {
                                "Kulkasmu masih kosong nih. Yuk, catat stok bahanmu!"
                            } else {
                                "Bahan belum ketemu. Coba pencarian atau filter lainnya, ya."
                            },
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = SakuSecondaryText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                items(shown, key = { it.id }) { item ->
                    SakuCard(contentPadding = PaddingValues(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFF2F4E9))
                                    .padding(2.dp)
                            ) {
                                FoodArt(kind = item.kind)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontFamily = SakuHeadingFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = SakuPrimaryText
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SakuSageWeightBg)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${SakuUiCatalog.formatNumber(item.qty)} ${item.unit}",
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
                                    .background(SakuDestructiveSoftAltBg)
                                    .clickable {
                                        onUpdateStock(stock.filterNot { it.id == item.id })
                                        message = "${item.name} dihapus dari kulkas."
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                SakuIcon(name = "trash", tint = SakuDestructiveText, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = SakuDivider)
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "± ${SakuUiCatalog.formatRupiah(item.qty.toLong() * item.ratePerUnit.toLong())}",
                                fontFamily = SakuHeadingFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Color(0xFF34795F)
                            )
                            SakuSecondaryButton(
                                text = "− Kurangi",
                                containerColor = SakuCardSurface,
                                onClick = {
                                    subtractItem = item
                                    usedText = min(50, item.qty).toString()
                                }
                            )
                        }
                    }
                }
            }
        }

        // Floating "+ Tambah Bahan" CTA
        ExtendedFloatingActionButton(
            onClick = onOpenAdd,
            shape = CircleShape,
            containerColor = SakuPrimaryGreen,
            contentColor = SakuPrimaryTextOnGreen,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 16.dp)
        ) {
            SakuIcon(name = "plus", tint = SakuPrimaryTextOnGreen, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(
                text = "Tambah Bahan",
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
        }
    }

    // S21 — Kosongkan Kulkas Confirmation Sheet
    if (showClearConfirm) {
        SakuConfirmBottomSheet(
            title = "Kosongkan kulkas?",
            message = "Yakin ingin mengosongkan semua isi kulkas? Semua stok akan dihapus dari perangkat ini.",
            confirmLabel = "Ya, kosongkan kulkas",
            cancelLabel = "Batal, simpan dulu",
            onConfirm = {
                onUpdateStock(emptyList())
                showClearConfirm = false
                message = "Kulkas sudah dikosongkan. Siap untuk stok baru!"
            },
            onDismiss = { showClearConfirm = false }
        )
    }

    // S20 — Kurangi Stok Bottom Sheet
    subtractItem?.let { item ->
        val usedVal = usedText.toIntOrNull() ?: 0
        val isValid = usedVal in 1..item.qty
        val remainingQty = max(0, item.qty - usedVal)

        SakuModalBottomSheet(
            title = "Kurangi Stok",
            onDismiss = { subtractItem = null }
        ) {
            Text(
                text = item.name,
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tersedia: ${SakuUiCatalog.formatNumber(item.qty)} ${item.unit}",
                fontFamily = SakuBodyFontFamily,
                fontSize = 14.sp,
                color = SakuSecondaryText
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Jumlah dipakai (${item.unit})",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = usedText,
                onValueChange = { usedText = it },
                placeholder = "50",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(Modifier.height(12.dp))
            SakuFilterChipRow(
                items = listOf("−50 ${item.unit}", "−100 ${item.unit}", "Habis Semua"),
                selected = "",
                onSelect = { preset ->
                    usedText = when {
                        preset == "Habis Semua" -> item.qty.toString()
                        preset.contains("100") -> min(item.qty, 100).toString()
                        else -> min(item.qty, 50).toString()
                    }
                }
            )
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SakuTealBg)
                    .padding(16.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("Sisa stok: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("${SakuUiCatalog.formatNumber(remainingQty)} ${item.unit}")
                        }
                        append("\nEstimasi nilai: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(SakuUiCatalog.formatRupiah(remainingQty.toLong() * item.ratePerUnit.toLong()))
                        }
                    },
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = SakuTealText
                )
            }
            Spacer(Modifier.height(18.dp))
            SakuPrimaryButton(
                text = "Perbarui Stok",
                enabled = isValid,
                onClick = {
                    val updated = stock
                        .map { if (it.id == item.id) it.copy(qty = it.qty - usedVal) else it }
                        .filter { it.qty > 0 }
                    onUpdateStock(updated)
                    subtractItem = null
                    message = "Stok berhasil diperbarui!"
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, showSystemUi = true, name = "S18 — Isi Kulkas")
@Composable
private fun FridgeViewPreview() {
    SakuGiziTheme {
        Surface(color = SakuCanvasBg) {
            FridgeView(
                stock = SakuUiCatalog.initialStock,
                onUpdateStock = {},
                onOpenAdd = {}
            )
        }
    }
}
