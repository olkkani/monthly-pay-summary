package io.oikkani.mps.infrastructure.outbound.google.gmail

import java.time.Instant

data class EmailMessage(
    val messageId: String,
    val uid: Long?,
    val subject: String,
    val from: String,
    val to: List<String>,
    val sentDate: Instant?,
    val receivedDate: Instant?,
    val textContent: String?,
    val htmlContent: String?,
    val attachments: List<EmailAttachment>,
    val isRead: Boolean,
    val labels: List<String>
)

data class EmailAttachment(
    val fileName: String,
    val contentType: String,
    val size: Long?,
    val content: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as EmailAttachment
        return fileName == other.fileName && contentType == other.contentType
    }

    override fun hashCode(): Int {
        return 31 * fileName.hashCode() + contentType.hashCode()
    }
}

data class FetchOptions(
    val folderName: String = "INBOX",
    val limit: Int = 10,
    val offset: Int = 0,
    val includeAttachments: Boolean = true,
    val unreadOnly: Boolean = false
)