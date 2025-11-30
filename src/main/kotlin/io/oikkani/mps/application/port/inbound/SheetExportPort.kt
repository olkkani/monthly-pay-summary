package io.oikkani.mps.application.port.inbound

import io.oikkani.mps.application.dto.EmployeePayroll
import java.time.YearMonth

interface SheetExportPort {
    fun getMonthlyPayrollByYearMonth(yearMonth: YearMonth): List<EmployeePayroll>
    fun export()
}