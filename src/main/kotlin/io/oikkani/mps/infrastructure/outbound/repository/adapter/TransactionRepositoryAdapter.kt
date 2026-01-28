package io.oikkani.mps.infrastructure.outbound.repository.adapter

import io.oikkani.mps.application.dto.Transaction
import io.oikkani.mps.application.dto.TransactionSummary
import io.oikkani.mps.application.port.outbound.TransactionRepositoryPort
import io.oikkani.mps.infrastructure.outbound.repository.entity.toEntity
import io.oikkani.mps.infrastructure.outbound.repository.jooq.TransactionJooqRepository
import io.oikkani.mps.infrastructure.outbound.repository.jpa.TransactionJpaRepository
import org.springframework.stereotype.Component
import java.time.YearMonth

@Component
class TransactionRepositoryAdapter(
    private val jpaRepo: TransactionJpaRepository,
    private val jooqRepo: TransactionJooqRepository,
) : TransactionRepositoryPort {
    override fun save(transactions: List<Transaction>) {
        jpaRepo.saveAll(transactions.map { it.toEntity() })
    }

    override fun findAllEmployeePayrollsByCreatedAtBetween(
        year: Int,
        month: Int
    ): List<TransactionSummary> {
        val yearMonth = YearMonth.of(year, month)
        val startOfMonth = yearMonth.atDay(1).atStartOfDay()  // 2025-11-01 00:00:00
        val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59, 999_999_999)  // 2025-11-30 23:59:59.999999999

        return jooqRepo.findAllEmployeePayrollsByCreatedAtBetween(startOfMonth = startOfMonth, endOfMonth = endOfMonth)
    }

    override fun findAllExpenseSummaryByCreatedAtBetween(year: Int, month: Int
    ): List<TransactionSummary> {
        val yearMonth = YearMonth.of(year, month)
        val startOfMonth = yearMonth.atDay(1).atStartOfDay()  // 2025-11-01 00:00:00
        val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59, 999_999_999)  // 2025-11-30 23:59:59.999999999
        return jooqRepo.findAllExpenseSummaryByCreatedAtBetween(startOfMonth = startOfMonth, endOfMonth = endOfMonth)
    }

    override fun finAllIncomeSummaryByCreatedAtBetween(
        year: Int,
        month: Int
    ): List<TransactionSummary> {
        val yearMonth = YearMonth.of(year, month)
        val startOfMonth = yearMonth.atDay(1).atStartOfDay()  // 2025-11-01 00:00:00
        val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59, 999_999_999)
        return jooqRepo.findAllIncomeSummaryByCreatedAtBetween(startOfMonth = startOfMonth, endOfMonth = endOfMonth)
    }
}