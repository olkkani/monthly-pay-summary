package io.oikkani.mps.infrastructure.outbound.repository.jooq

import io.oikkani.mps.infrastructure.outbound.repository.entity.TransactionEntity
import org.jooq.DSLContext
import org.jooq.generated.tables.Transactions
import org.jooq.generated.tables.Transactions.TRANSACTIONS
import org.springframework.stereotype.Repository
import java.time.LocalDateTime


@Repository
class TransactionJooqRepository(
    private val dsl: DSLContext
) {
    val table: Transactions = TRANSACTIONS

    fun findAllEmployeePayrollsByCreatedAtBetween(
        startOfMonth: LocalDateTime,
        endOfMonth: LocalDateTime
    ): List<TransactionEntity> {
        return dsl.selectFrom(table)
            .where(table.CREATED_AT.between(startOfMonth, endOfMonth))
            .groupBy(table.NAME)
            .fetchInto(TransactionEntity::class.java)
    }
}
