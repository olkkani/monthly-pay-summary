package io.oikkani.mps.infrastructure.outbound.repository.jooq

import io.oikkani.mps.application.dto.TransactionSummary
import org.jooq.DSLContext
import org.jooq.generated.Tables
import org.jooq.generated.tables.Transactions
import org.jooq.impl.DSL.sum
import org.springframework.stereotype.Repository
import java.time.LocalDateTime


@Repository
class TransactionJooqRepository(
    private val dsl: DSLContext
) {
    val table: Transactions = Tables.TRANSACTIONS

    fun findAllExpenseSummaryByCreatedAtBetween(
        startOfMonth: LocalDateTime,
        endOfMonth: LocalDateTime,
    ): List<TransactionSummary> {
        return dsl.select(
            table.NAME,
            sum(table.PRICE).`as`("total_price")
        ).from(table)
            .where(
                table.CREATED_AT.between(startOfMonth, endOfMonth),
                table.TRANSACTION_TYPE.eq(-1)
            )
            .groupBy(table.NAME)
            .orderBy(table.PRICE.desc())
            .fetchInto(TransactionSummary::class.java)
    }

    fun findAllIncomeSummaryByCreatedAtBetween(
        startOfMonth: LocalDateTime,
        endOfMonth: LocalDateTime,
    ): List<TransactionSummary> {
        return dsl.select(
            table.NAME,
            sum(table.PRICE).`as`("total_price")
        ).from(table)
            .where(
                table.CREATED_AT.between(startOfMonth, endOfMonth),
                table.TRANSACTION_TYPE.eq(1)
            )
            .groupBy(table.NAME)
            .orderBy(table.PRICE.desc())
            .fetchInto(TransactionSummary::class.java)
    }



    fun findAllEmployeePayrollsByCreatedAtBetween(
        startOfMonth: LocalDateTime,
        endOfMonth: LocalDateTime
    ): List<TransactionSummary> {
        return dsl.select(
            table.NAME,
            sum(table.PRICE).`as`("salary")
        ).from(table)
            .where(
                table.CREATED_AT.between(startOfMonth, endOfMonth),
                table.NAME.endsWith("임금")
            )
            .groupBy(table.NAME)
            .fetchInto(TransactionSummary::class.java)
    }
}
