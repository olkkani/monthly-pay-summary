package io.oikkani.mps.application.port.outbound

import io.oikkani.mps.application.dto.EmployeePayroll
import io.oikkani.mps.application.dto.Transaction
import java.time.LocalDate

interface TransactionRepositoryPort {
    fun save(transactions: List<Transaction>)
    fun findAllEmployeePayrollsByCreatedAtBetween(
        year: Int = LocalDate.now().year,
        month: Int = LocalDate.now().monthValue,
    ): List<EmployeePayroll>
}