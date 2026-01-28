package io.oikkani.mps.application.service

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.extensions.spring.SpringExtension
import io.oikkani.mps.infrastructure.config.repository.PostgresqlTestContainersConfig
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(PostgresqlTestContainersConfig::class)
class ExportSheetTransactionServiceTest : DescribeSpec(){
    override val extensions = listOf(SpringExtension())

    @Autowired
    private lateinit var service: ExportSheetTransactionService

    init {
        describe("ExportSheetTransactionServiceTest") {
            context("when export transactions") {
                it("should export transactions") {
                    service.export()
                }
            }
        }
    }
}