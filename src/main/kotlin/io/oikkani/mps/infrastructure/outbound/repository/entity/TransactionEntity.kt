package io.oikkani.mps.infrastructure.outbound.repository.entity

import io.hypersistence.utils.hibernate.id.Tsid
import io.oikkani.mps.application.dto.EmployeePayroll
import io.oikkani.mps.application.dto.Transaction
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "transactions")
class TransactionEntity(
    @Id @Tsid
    val id: Long? = null,
    val createdAt: LocalDateTime,
    val name: String,
    val price: Long,
    val transactionType: Int,
){
    fun toEmployeePayroll() = EmployeePayroll(
        name = this.name,
        salary = this.price,
    )
}

fun Transaction.toEntity() = TransactionEntity(
    createdAt = this.createdAt,
    name = this.name,
    price = this.price,
    transactionType = this.transactionType,
)
