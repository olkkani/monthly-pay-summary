package io.oikkani.mps.infrastructure.outbound.sheet

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.extensions.spring.SpringExtension
import io.oikkani.mps.application.dto.TransactionSummary
import io.oikkani.mps.infrastructure.outbound.google.gmail.GmailProperties
import io.oikkani.mps.infrastructure.outbound.google.spreadsheets.GoogleSheetsCreator
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@SpringBootTest
@ActiveProfiles("test")
class GoogleSheetsCreatorTest(
    @param:Value("\${google.spreadsheets.transaction-sheet-id}")
    private val spreadsheetsId: String
) : DescribeSpec() {
    override val extensions = listOf(SpringExtension())

    @Autowired
    private lateinit var sheetsCreator: GoogleSheetsCreator

    @Autowired
    private lateinit var properties: GmailProperties

    init {
        describe("GoogleSheetsCreatorTest") {
            context("when create sheet") {
                val dateFormatter = DateTimeFormatter.ofPattern("yy년MM월")
                val sheetName = LocalDate.now().format(dateFormatter)
                it("create sheet should be success") {

                    sheetsCreator.ensureSheetExists(spreadsheetsId, sheetName)
                }
                it("create header") {
                    sheetsCreator.writeValues(
                        spreadsheetId = spreadsheetsId,
                        "$sheetName!A1:E1",
                        listOf(listOf("이름","금액", "신고 여부"))
                    )
                }
                it("create value"){
                    val transactionSummaries = mutableListOf<TransactionSummary>()
                    transactionSummaries.add(TransactionSummary(name = "정우", totalPrice = 10000L))
                    transactionSummaries.add(TransactionSummary(name = "진강", totalPrice = 10000L))


                    sheetsCreator.writeValues(
                        spreadsheetId = spreadsheetsId,
                        range = "$sheetName!A2:C3",
                        values = transactionSummaries.map { payroll -> listOf(payroll.name, payroll.totalPrice, false) }
                    )
                }
            }
        }
    }
}