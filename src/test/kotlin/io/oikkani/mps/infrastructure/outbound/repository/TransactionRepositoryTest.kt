package io.oikkani.mps.infrastructure.outbound.repository

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.oikkani.mps.application.port.outbound.TransactionRepositoryPort
import io.oikkani.mps.infrastructure.config.repository.PostgresqlTestContainersConfig
import io.oikkani.mps.infrastructure.outbound.repository.entity.TransactionEntity
import io.oikkani.mps.infrastructure.outbound.repository.jpa.TransactionJpaRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import java.time.LocalDate
import java.time.LocalDateTime

@SpringBootTest
@ActiveProfiles("test")
@Import(PostgresqlTestContainersConfig::class)
class TransactionRepositoryTest : DescribeSpec() {

    @Autowired
    private lateinit var transactionRepo: TransactionRepositoryPort

    @Autowired
    private lateinit var jpaRepo: TransactionJpaRepository

    fun createTransaction(transactionType: TransactionType, monthType: MonthType): List<TransactionEntity> {
        val employeeNames = arrayOf("춘식이", "고산", "유동", "탕개", "정우", "엘시")
        val otherTransactionName = arrayOf("오리", "요금", "소주", "마트", "보험료", "노란우산")

        val date: LocalDateTime = if (monthType == MonthType.thisMonth) {
            LocalDate.of(2025, 11, 1).atStartOfDay()
        } else { // lastMonth
            LocalDate.of(2025, 10, 1).atStartOfDay()
        }

        if (transactionType == TransactionType.salary) {
            val transactions = mutableListOf<TransactionEntity>()
            for (i in 0 until 5) {
                transactions.add(
                    TransactionEntity(
                        createdAt = date.plusMinutes(i.toLong()),
                        transactionType = 1,
                        name = employeeNames[i] + "임금",
                        price = 10_000L
                    )
                )
                transactions.add(
                    TransactionEntity(
                        createdAt = date.plusMinutes(i.toLong()),
                        transactionType = 1,
                        name = employeeNames[i] + "임금",
                        price = 10_000L * (i + 1)
                    )
                )
            }
            return transactions
        } else {
            val transactions = mutableListOf<TransactionEntity>()
            for (i in 0 until 5) {
                transactions.add(
                    TransactionEntity(
                        createdAt = date.plusMinutes(i.toLong()),
                        transactionType = 1,
                        name = otherTransactionName[i],
                        price = 10_000L
                    )
                )
                transactions.add(
                    TransactionEntity(
                        createdAt = date.plusMinutes(i.toLong()),
                        transactionType = 1,
                        name = otherTransactionName[i],
                        price = 10_000L * (i + 1)
                    )
                )
            }
            return transactions
        }
    }

    init {
        describe("TransactionRepositoryTest") {
            beforeContainer {
                jpaRepo.deleteAll()
            }
            // create sample data
            val salaryTransactions = createTransaction(TransactionType.salary, MonthType.thisMonth)
            val otherTransactions = createTransaction(TransactionType.other, MonthType.thisMonth)
            val previousMonthSalaryTransactions = createTransaction(TransactionType.salary, MonthType.lastMonth)
            val previousMonthOtherTransactions = createTransaction(TransactionType.other, MonthType.lastMonth)

            jpaRepo.saveAll(salaryTransactions + otherTransactions + previousMonthSalaryTransactions + previousMonthOtherTransactions)

            context("find all EmployeePayrolls by createdAt between") {
                val result = transactionRepo.findAllEmployeePayrollsByCreatedAtBetween(2025, 11)
                it("size should be 3") {
                    result.size shouldBe 3
                }
                it("춘식 summary pay should be 20,000") {
                    val employee = result.find { it.name == "춘식이임금" }
                    employee.shouldNotBeNull()
                    employee.salary shouldBe 20_000L
                }
            }
        }
    }

    enum class MonthType {
        thisMonth, lastMonth
    }
    enum class TransactionType {
        salary, other
    }
}

