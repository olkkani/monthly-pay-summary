package io.oikkani.mps.application.dto

import java.time.LocalDateTime

data class Transaction (
    val createdAt: LocalDateTime,
    val name: String,
    val price: Long,
    val transactionType: Int,
)
