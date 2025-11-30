package io.oikkani.mps.application.port.inbound

interface ExcelImporterPort {
    fun import()
    fun saveTransactions()
}