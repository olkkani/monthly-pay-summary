package io.oikkani.mps.application.service

import io.oikkani.mps.infrastructure.outbound.google.spreadsheets.SpreadSheetsProperties
import org.springframework.stereotype.Service

@Service
class SheetExportService(
    private val sheetsProperties: SpreadSheetsProperties,
){

}