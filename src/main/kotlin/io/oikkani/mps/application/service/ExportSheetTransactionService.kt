package io.oikkani.mps.application.service

import com.google.api.services.sheets.v4.model.Request
import com.google.api.services.sheets.v4.model.ValueRange
import io.oikkani.mps.application.dto.Transaction
import io.oikkani.mps.application.port.inbound.ExportSheetTransactionPort
import io.oikkani.mps.application.port.outbound.TransactionRepositoryPort
import io.oikkani.mps.infrastructure.outbound.google.spreadsheets.GoogleSheetsCreator
import io.oikkani.mps.infrastructure.outbound.google.spreadsheets.style.CellStyleFactory
import io.oikkani.mps.infrastructure.outbound.google.spreadsheets.style.createRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class ExportSheetTransactionService(
    private val sheetsCreator: GoogleSheetsCreator,
    private val transactionRepo: TransactionRepositoryPort,
    @param:Value("\${google.spreadsheets.transaction-sheet-id}")
    private val spreadSheetsId: String,
) : ExportSheetTransactionPort {

    override fun export() {
        val transactions = getTransactions()
        val expenseOther = transactions.filter { it.transactionType == -1 && !it.name.endsWith("일당") }
        val expenseSalary = transactions.filter { it.transactionType == -1 && it.name.endsWith("일당") }
        val incomeTransactions = transactions.filter { it.transactionType == 1 }

        val sheetTitle = LocalDate.now().format(DateTimeFormatter.ofPattern("yy년MM월"))
        val sheetId = createSheet(spreadSheetsId, sheetTitle)

        val requests = listOf(
            createRequest(
                sheetId = sheetId,
                style = CellStyleFactory.HEADER,
                rowStart = 0,
                rowEnd = 1,
                colStart = 0,
                colEnd = 5
            ),
            createRequest(
                sheetId = sheetId,
                style = CellStyleFactory.EXPENSE_NAME,
                rowStart = 1,
                rowEnd = expenseOther.size,
                colStart = 0,
                colEnd = 0
            ),
            createRequest(
                sheetId = sheetId,
                style = CellStyleFactory.CURRENCY_VALUE,
                rowStart = 1,
                rowEnd = expenseOther.size,
                colStart = 1,
                colEnd = 1
            ),
            createRequest(
                sheetId = sheetId,
                style = CellStyleFactory.EXPENSE_NAME,
                rowStart = 1,
                rowEnd = expenseSalary.size,
                colStart = 2,
                colEnd = 2
            ),
            createRequest(
                sheetId = sheetId,
                style = CellStyleFactory.CURRENCY_VALUE,
                rowStart = 1,
                rowEnd = expenseSalary.size,
                colStart = 3,
                colEnd = 3
            ),
            createRequest(
                sheetId = sheetId,
                style = CellStyleFactory.INCOME_NAME,
                rowStart = 1,
                rowEnd = incomeTransactions.size,
                colStart = 4,
                colEnd = 4
            ),
            createRequest(
                sheetId = sheetId,
                style = CellStyleFactory.CURRENCY_VALUE,
                rowStart = 1,
                rowEnd = incomeTransactions.size,
                colStart = 5,
                colEnd = 5
            )
        )

    applyStyles(spreadSheetsId, requests)

    // add header
    addHeader(spreadSheetsId, sheetTitle)
    // add data
    addRow(expenseOther, "$sheetTitle!A3:B${expenseOther.size + 2}")
    addRow(expenseSalary, "$sheetTitle!C3:D${expenseOther.size + 2}")
    addRow(incomeTransactions, "$sheetTitle!E3:F${expenseOther.size + 2}")
}

private fun getTransactions(): List<Transaction> {
    return transactionRepo.findAllByCreatedAtBetween()
}

fun createSheet(spreadSheetsId:String, sheetTitle: String): Int {
    return sheetsCreator.ensureSheetExists(spreadSheetsId = spreadSheetsId, sheetTitle = sheetTitle)
}


fun addHeader(spreadSheetId: String, sheetTitle: String) {
    sheetsCreator.writeValues(
        spreadsheetId = spreadSheetId,
        range = "$sheetTitle!A2:F2",
        values = listOf(listOf("일당 외 지출", "금액", "일당", "금액", "수입", "수입 금액", "신고 여부"))
    )
}

fun addRow(rowData: List<Transaction>, range: String) {
    ValueRange().setValues(rowData.map { transaction -> listOf(transaction.name) })
}

fun applyStyles(spreadsheetsId: String, requests: List<Request>) =
    sheetsCreator.executeBatchUpdate(spreadsheetsId, requests)
}