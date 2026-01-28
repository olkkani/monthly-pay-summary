package io.oikkani.mps.infrastructure.outbound.google.spreadsheets.style

import com.google.api.services.sheets.v4.model.CellFormat
import com.google.api.services.sheets.v4.model.NumberFormat
import com.google.api.services.sheets.v4.model.TextFormat

data class CellStyle(
    val fontSize: Int,
    val bold: Boolean = false,
    val backgroundColor: CellColor? = null,
    val alignment: CellAlignment = CellAlignment.LEFT,
    val numberFormat: String? = null
) {
    fun toCellFormat(): CellFormat = CellFormat().apply {
        textFormat = TextFormat().apply {
            setFontSize(this@CellStyle.fontSize)
            setBold(this@CellStyle.bold)
        }

        horizontalAlignment = alignment.horizontal

        this@CellStyle.backgroundColor?.let {
            setBackgroundColor(it.toColor())
        }

        this@CellStyle.numberFormat?.let { pattern ->
            setNumberFormat(NumberFormat().apply {
                type = "CURRENCY"
                setPattern(pattern)
            })
        }
    }

    fun getFields(): String {
        val fields = mutableListOf(
            "userEnteredFormat.textFormat.fontSize",
            "userEnteredFormat.textFormat.bold",
            "userEnteredFormat.horizontalAlignment"
        )

        if (backgroundColor != null) {
            fields.add("userEnteredFormat.backgroundColor")
        }

        if (numberFormat != null) {
            fields.add("userEnteredFormat.numberFormat")
        }
        return fields.joinToString(",")
    }
}