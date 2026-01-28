package io.oikkani.mps.infrastructure.outbound.google.spreadsheets.style

import com.google.api.services.sheets.v4.model.CellData
import com.google.api.services.sheets.v4.model.GridRange
import com.google.api.services.sheets.v4.model.RepeatCellRequest
import com.google.api.services.sheets.v4.model.Request

fun createRequest(sheetId: Int, style: CellStyle, rowStart: Int, rowEnd: Int, colStart: Int, colEnd: Int): Request {
    return Request().apply {
        repeatCell = RepeatCellRequest().apply {
            range = GridRange().apply {
                this.sheetId = sheetId
                startRowIndex = rowStart
                endRowIndex = rowEnd
                startColumnIndex = colStart
                endColumnIndex = colEnd
            }
            cell = CellData().apply {
                userEnteredFormat = style.toCellFormat()
            }
            fields = style.getFields()
        }
    }
}