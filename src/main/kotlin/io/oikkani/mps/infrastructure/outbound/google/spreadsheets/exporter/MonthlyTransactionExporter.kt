package io.oikkani.mps.infrastructure.outbound.google.spreadsheets.exporter

import io.oikkani.mps.application.dto.TransactionSummary
import io.oikkani.mps.application.port.inbound.TransactionSheetPort
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class MonthlyTransactionExporter(
    @param:Value("\${google.spreadsheets.transactionSheetId}")
    private val sheetsId: String,
): TransactionSheetPort {
    override fun export(transactions: List<TransactionSummary>) {

    }


    private fun createSheet(): Int {
        val test = 0
        return test
    }
    private fun applyStyels(dataLength: Int){

    }
    private fun writeValues(data: List<TransactionSummary>){

    }
}