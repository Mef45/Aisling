package io.github.mef45.aisling.ui.theme

import androidx.compose.ui.graphics.Color
import io.github.mef45.aisling.model.StoreColor

private val StoreGreen = Color(0xFF9ECE6A)
private val StoreOrange = Color(0xFFFF9E64)
private val StoreDarkBlue = Color(0xFF7AA2F7)
private val StoreMagenta = Color(0xFFBB9AF7)
private val StoreBlue = Color(0xFF7DCFFF)
private val StoreTeal = Color(0xFF73DACA)
private val StoreYellow = Color(0xFFE0AF68)
private val StoreRed = Color(0xFFF7768E)

fun StoreColor.toColor(): Color = when(this) {
    StoreColor.GREEN -> StoreGreen
    StoreColor.ORANGE -> StoreOrange
    StoreColor.DARK_BLUE -> StoreDarkBlue
    StoreColor.MAGENTA -> StoreMagenta
    StoreColor.BLUE -> StoreBlue
    StoreColor.TEAL -> StoreTeal
    StoreColor.YELLOW -> StoreYellow
    StoreColor.RED -> StoreRed
}
