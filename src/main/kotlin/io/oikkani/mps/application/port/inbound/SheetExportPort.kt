package io.oikkani.mps.application.port.inbound

import io.oikkani.mps.application.dto.TransactionSummary
import java.time.YearMonth

interface SheetExportPort {
    fun getMonthlyPayrollByYearMonth(yearMonth: YearMonth): List<TransactionSummary>
    fun export()
}