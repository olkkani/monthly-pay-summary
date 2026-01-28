package io.oikkani.mps.infrastructure.outbound.google.gmail

import io.github.oshai.kotlinlogging.KotlinLogging
import io.oikkani.mps.infrastructure.outbound.google.oauth2.GmailOauth2TokenClient
import jakarta.mail.Folder
import jakarta.mail.Session
import jakarta.mail.Store
import org.springframework.stereotype.Component
import java.util.*

private val logger = KotlinLogging.logger {  }

@Component
class GmailImapConnection(
    private val tokenService: GmailOauth2TokenClient,
    private val properties: GmailProperties
    ) {

        fun <T> useStore(block: (Store) -> T): T {
            val store = connect()
            return try {
                block(store)
            } finally {
                closeQuietly(store)
            }
        }

        fun <T> useFolder(folderName: String, readOnly: Boolean = true, block: (Folder) -> T): T {
            return useStore { store ->
                val folder = store.getFolder(folderName)
                val mode = if (readOnly) Folder.READ_ONLY else Folder.READ_WRITE
                folder.open(mode)
                try {
                    block(folder)
                } finally {
                    closeQuietly(folder)
                }
            }
        }

        private fun connect(): Store {
            val accessToken = tokenService.getAccessToken()
            val session = createSession()

            logger.debug { "Connecting to Gmail IMAP server" }

            val store = session.getStore("imap")
            store.connect(
                properties.imap.host,
                properties.oauth2.userEmail,
                accessToken
            )

            logger.info { "Successfully connected to Gmail IMAP" }
            return store
        }

        private fun createSession(): Session {
            val props = Properties().apply {
                put("mail.store.protocol", "imap")
                put("mail.imap.host", properties.imap.host)
                put("mail.imap.port", properties.imap.port.toString())
                put("mail.imap.ssl.enable", "true")
                put("mail.imap.ssl.trust", properties.imap.host)
                put("mail.imap.auth.mechanisms", "XOAUTH2")
                put("mail.imap.connectiontimeout", properties.imap.connectionTimeout.toString())
                put("mail.imap.timeout", properties.imap.timeout.toString())
            }

            return Session.getInstance(props)
        }

        private fun closeQuietly(store: Store?) {
            try {
                store?.close()
            } catch (e: Exception) {
                logger.warn(e) { "Error closing IMAP store" }
            }
        }

        private fun closeQuietly(folder: Folder?) {
            try {
                if (folder?.isOpen == true) {
                    folder.close(false)
                }
            } catch (e: Exception) {
                logger.warn(e) { "Error closing IMAP folder" }
            }
        }
    }