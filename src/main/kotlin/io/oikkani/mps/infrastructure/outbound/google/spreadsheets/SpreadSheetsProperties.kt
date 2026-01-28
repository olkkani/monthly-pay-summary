package io.oikkani.mps.infrastructure.outbound.google.spreadsheets

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("google.spreadsheets")
class SpreadSheetsProperties (
    val transactionSheetId: String,
    val salarySheetId: String
)