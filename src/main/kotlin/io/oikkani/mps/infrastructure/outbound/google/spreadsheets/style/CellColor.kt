package io.oikkani.mps.infrastructure.outbound.google.spreadsheets.style

import com.google.api.services.sheets.v4.model.Color

enum class CellColor(
    private val r: Float,
    private val g: Float,
    private val b: Float,
) {
    WHITE(1f, 1f, 1f),
    LIGHT_BLUE(0.79f, 0.85f, 0.97f),    // #c9daf8
    LIGHT_ORANGE(0.99f, 0.90f, 0.80f);  // #fce5cd

    fun toColor(): Color = Color().apply {
        red = r
        green = g
        blue = b
    }
}