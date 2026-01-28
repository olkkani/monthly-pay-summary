package io.oikkani.mps.infrastructure.outbound.google.gmail

import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.mail.*
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeBodyPart
import jakarta.mail.internet.MimeMultipart
import jakarta.mail.search.FlagTerm
import org.springframework.stereotype.Component

private val logger = KotlinLogging.logger {}

@Component
class GmailFetcher(
    private val connectionService: GmailImapConnection
) {

    fun fetchEmails(options: FetchOptions = FetchOptions()): List<EmailMessage> {
        logger.info { "Fetching emails with options: $options" }

        return connectionService.useFolder(options.folderName) { folder ->
            val messages = if (options.unreadOnly) {
                folder.search(FlagTerm(Flags(Flags.Flag.SEEN), false))
            } else {
                folder.messages
            }

            val totalCount = messages.size
            val startIndex = maxOf(0, totalCount - options.offset - options.limit)
            val endIndex = maxOf(0, totalCount - options.offset)

            logger.debug { "Total messages: $totalCount, fetching range: $startIndex to $endIndex" }

            messages.slice(startIndex until endIndex)
                .reversed() // 최신순 정렬
                .mapNotNull { message ->
                    try {
                        parseMessage(message, folder, options.includeAttachments)
                    } catch (e: Exception) {
                        logger.error(e) { "Error parsing message: ${message.subject}" }
                        null
                    }
                }
        }
    }

    fun fetchEmailByUid(uid: Long, folderName: String = "INBOX"): EmailMessage? {
        return connectionService.useFolder(folderName) { folder ->
            val uidFolder = folder as? UIDFolder
                ?: throw IllegalStateException("Folder does not support UID")

            val message = uidFolder.getMessageByUID(uid)
            message?.let { parseMessage(it, folder, includeAttachments = true) }
        }
    }

    fun getAttachment(uid: Long, fileName: String, folderName: String = "INBOX"): EmailAttachment? {
        return connectionService.useFolder(folderName) { folder ->
            val uidFolder = folder as? UIDFolder
                ?: throw IllegalStateException("Folder does not support UID")

            val message = uidFolder.getMessageByUID(uid) ?: return@useFolder null
            extractAttachments(message.content).find { it.fileName == fileName }
        }
    }

    private fun parseMessage(
        message: Message,
        folder: Folder,
        includeAttachments: Boolean
    ): EmailMessage {
        val uidFolder = folder as? UIDFolder
        val uid = uidFolder?.getUID(message) ?: -1L

        val (textContent, htmlContent, attachments) = parseContent(
            message.content,
            includeAttachments
        )

        return EmailMessage(
            messageId = message.getHeader("Message-ID")?.firstOrNull() ?: "",
            uid = uid,
            subject = message.subject ?: "(No Subject)",
            from = (message.from?.firstOrNull() as? InternetAddress)?.address ?: "",
            to = message.getRecipients(Message.RecipientType.TO)
                ?.filterIsInstance<InternetAddress>()
                ?.map { it.address }
                ?: emptyList(),
            sentDate = message.sentDate?.toInstant(),
            receivedDate = message.receivedDate?.toInstant(),
            textContent = textContent,
            htmlContent = htmlContent,
            attachments = attachments,
            isRead = message.flags.contains(Flags.Flag.SEEN),
            labels = extractGmailLabels(message)
        )
    }

    private data class ParsedContent(
        val textContent: String?,
        val htmlContent: String?,
        val attachments: List<EmailAttachment>
    )

    private fun parseContent(content: Any?, includeAttachments: Boolean): ParsedContent {
        var textContent: String? = null
        var htmlContent: String? = null
        val attachments = mutableListOf<EmailAttachment>()

        when (content) {
            is String -> textContent = content
            is MimeMultipart -> {
                for (i in 0 until content.count) {
                    val bodyPart = content.getBodyPart(i) as MimeBodyPart

                    when {
                        bodyPart.isMimeType("text/plain") && textContent == null -> {
                            textContent = bodyPart.content as? String
                        }

                        bodyPart.isMimeType("text/html") && htmlContent == null -> {
                            htmlContent = bodyPart.content as? String
                        }

                        bodyPart.isMimeType("multipart/*") -> {
                            val nested = parseContent(bodyPart.content, includeAttachments)
                            if (textContent == null) textContent = nested.textContent
                            if (htmlContent == null) htmlContent = nested.htmlContent
                            attachments.addAll(nested.attachments)
                        }

                        includeAttachments && isAttachment(bodyPart) -> {
                            attachments.add(extractAttachment(bodyPart))
                        }
                    }
                }
            }
        }

        return ParsedContent(textContent, htmlContent, attachments)
    }

    private fun isAttachment(bodyPart: MimeBodyPart): Boolean {
        return Part.ATTACHMENT.equals(bodyPart.disposition, ignoreCase = true) ||
                Part.INLINE.equals(bodyPart.disposition, ignoreCase = true) ||
                bodyPart.fileName != null
    }

    private fun extractAttachment(bodyPart: MimeBodyPart): EmailAttachment {
        val content = bodyPart.inputStream.readBytes()
        return EmailAttachment(
            fileName = bodyPart.fileName ?: "unknown",
            contentType = bodyPart.contentType.substringBefore(";"),
            size = content.size.toLong(),
            content = content
        )
    }

    private fun extractAttachments(content: Any?): List<EmailAttachment> {
        return parseContent(content, includeAttachments = true).attachments
    }

    private fun extractGmailLabels(message: Message): List<String> {
        // Gmail X-GM-LABELS 헤더에서 라벨 추출
        return message.getHeader("X-GM-LABELS")
            ?.flatMap { it.split(",").map(String::trim) }
            ?: emptyList()
    }
}