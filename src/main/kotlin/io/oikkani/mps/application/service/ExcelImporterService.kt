package io.oikkani.mps.application.service

import io.oikkani.mps.application.dto.Transaction
import io.oikkani.mps.application.port.outbound.TransactionRepositoryPort
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.springframework.stereotype.Service
import java.io.ByteArrayInputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class ExcelImporterService (
    private val transactionRepo: TransactionRepositoryPort
){
    fun import(excelBytes: ByteArray): List<Transaction>{

        val dateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")


        ByteArrayInputStream(excelBytes).use { input->
            WorkbookFactory.create(input).use { workbook ->
                val sheet = workbook.getSheetAt(0)

                return sheet.drop(1) // skip header
                    .map { row ->
                        Transaction(
                            createdAt = LocalDateTime.parse(row.getCell(0).stringCellValue, dateFormatter),
                            name = row.getCell(2).stringCellValue,
                            price = row.getCell(5).numericCellValue.toLong(),
                            transactionType = when(row.getCell(6).stringCellValue){
                                "수입" -> 1
                                "지출" -> -1
                                else -> throw IllegalArgumentException("알 수 없는 거래 타입")
                            }
                        )
                    }.also { workbook.close() }
            }
        }
    }

    fun save(transactions: List<Transaction>){
        transactionRepo.save(transactions)
    }
}