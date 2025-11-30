package io.oikkani.mps.infrastructure.outbound.repository.jpa

import io.oikkani.mps.infrastructure.outbound.repository.entity.TransactionEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TransactionJpaRepository: JpaRepository<TransactionEntity, Long> {
    fun saveAll(transactions: List<TransactionEntity>)
}