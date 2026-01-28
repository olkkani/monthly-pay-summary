package io.oikkani.mps.infrastructure.inbound.mail

import io.github.oshai.kotlinlogging.KotlinLogging
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.extensions.spring.SpringExtension
import io.oikkani.mps.application.service.ExcelImporterService
import io.oikkani.mps.infrastructure.outbound.google.gmail.FetchOptions
import io.oikkani.mps.infrastructure.outbound.google.gmail.GmailFetcher
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

@SpringBootTest
@ActiveProfiles("test")
class MailReaderServiceTest : DescribeSpec() {
    override val extensions = listOf(SpringExtension())

    @Autowired
    private lateinit var fetcher: GmailFetcher

    @Autowired
    private lateinit var excelImporterService: ExcelImporterService

    private val logger = KotlinLogging.logger {}

    init {
    val logger = KotlinLogging.logger {}
        xdescribe("config test"){
            context("get config value"){
                it("should return list of email") {
                    val request = FetchOptions(
                        folderName = "INBOX",
                        limit = 5,
                        offset = 0,
                        includeAttachments = true,
                        unreadOnly = false
                    )
                    val emails = fetcher.fetchEmails()
                    for (email in emails) {

                        val attachment =  email.attachments
                        if(attachment.isNotEmpty()){
                            logger.info {  excelImporterService.import(email.attachments.first().content).toString()}
                        }
                    }
                }
            }
        }
    }
}