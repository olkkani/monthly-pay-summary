package io.oikkani.mps.application.service

import io.oikkani.mps.application.dto.TransactionSummary
import io.oikkani.mps.application.port.outbound.TransactionRepositoryPort
import io.oikkani.mps.infrastructure.outbound.google.spreadsheets.GoogleSheetsCreator
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class SheetExporterService(
    private val sheetsCreator: GoogleSheetsCreator,
    private val transactionRepo: TransactionRepositoryPort,
    @param:Value("\${google.spreadsheets.salary-sheet-id}")
    private val spreadSheetsId: String,
) {
    fun exportTransactions(){
        val dateFormatter = DateTimeFormatter.ofPattern("yy년MM월")
        val sheetTitle = LocalDate.now().format(dateFormatter)

        val employeePayrolls = getEmployeePayrolls()

        createSheet(spreadSheetsId,sheetTitle)
        createHeader(spreadSheetsId,sheetTitle)
        writeValues(spreadSheetsId, sheetTitle, employeePayrolls)
    }

    private fun getEmployeePayrolls(): List<TransactionSummary>{
        return transactionRepo.findAllEmployeePayrollsByCreatedAtBetween()
    }
    private fun createSheet(spreadSheetsId: String, sheetTitle: String){
        sheetsCreator.ensureSheetExists(spreadSheetsId = spreadSheetsId, sheetTitle = sheetTitle)
    }

    private fun createHeader(spreadSheetsId: String, sheetTitle: String){
        sheetsCreator.writeValues(spreadsheetId = spreadSheetsId, range = "$sheetTitle!A2:C2", values = listOf(listOf("이름","금액", "신고 여부")))
    }
    private fun writeValues(spreadSheetsId: String, sheetTitle: String, values: List<TransactionSummary>){
        val size = values.size
        sheetsCreator.writeValues(
            spreadsheetId = spreadSheetsId,
            range = "$sheetTitle!A$2:C${size+1}",
            values = values.map { payroll -> listOf(payroll.name, payroll.totalPrice, "O") }
        )
    }

}