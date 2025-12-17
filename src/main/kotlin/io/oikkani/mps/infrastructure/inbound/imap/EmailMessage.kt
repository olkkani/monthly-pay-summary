package io.oikkani.mps.infrastructure.inbound.imap

data class EmailMessage(
    val subject: String?,
    val from: String?,
    val sentDate: java.util.Date?,
    val attachments: List<EmailAttachment>
)
