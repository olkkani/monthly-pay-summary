package io.oikkani.mps.application.service

import io.oikkani.mps.application.dto.Transaction
import io.oikkani.mps.application.port.outbound.TransactionRepositoryPort
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.springframework.stereotype.Service
import java.io.FileInputStream

@Service
class ExcelImporterService (
    private val transactionRepo: TransactionRepositoryPort
){
    fun import(): List<Transaction>{
        val excelFile = FileInputStream("sample.xlsx")
        val workbook = WorkbookFactory.create(excelFile)
        val sheet = workbook.getSheetAt(0)

        return sheet.drop(1) // skip header
            .map { row ->
                Transaction(
                    createdAt = row.getCell(0).localDateTimeCellValue,
                    name = row.getCell(2).stringCellValue,
                    price = row.getCell(5).numericCellValue.toLong(),
                    transactionType = row.getCell(6).numericCellValue.toInt(),
                )
            }.also { workbook.close() }
    }

    fun save(transactions: List<Transaction>){
        transactionRepo.save(transactions)
    }
}