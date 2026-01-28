package io.oikkani.mps.application.port.inbound

import io.oikkani.mps.application.dto.TransactionSummary

interface TransactionSheetPort {
    fun export(transactions: List<TransactionSummary>)
}