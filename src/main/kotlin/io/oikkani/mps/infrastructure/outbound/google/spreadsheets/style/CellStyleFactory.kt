package io.oikkani.mps.infrastructure.outbound.google.spreadsheets.style


object CellStyleFactory {
    val HEADER = CellStyle(
        fontSize = 12,
        bold = true,
        alignment = CellAlignment.CENTER
    )

    val EXPENSE_NAME = CellStyle(
        fontSize = 10,
        backgroundColor = CellColor.LIGHT_BLUE
    )

    val INCOME_NAME = CellStyle(
        fontSize = 10,
        backgroundColor = CellColor.LIGHT_ORANGE
    )

    val CURRENCY_VALUE = CellStyle(
        fontSize = 10,
        numberFormat = "₩#,##0"
    )
}