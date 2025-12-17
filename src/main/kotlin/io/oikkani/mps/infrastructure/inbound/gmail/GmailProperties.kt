package io.oikkani.mps.infrastructure.inbound.gmail

import org.springframework.boot.context.properties.ConfigurationProperties
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.annotation.JsonNaming

@ConfigurationProperties(prefix = "google")
data class GmailProperties(
    val oauth2: OAuth2Properties,
    val imap: ImapProperties,
    val sheetId: String,
) {
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
    data class OAuth2Properties(
        val clientId: String,
        val clientSecret: String,
        val refreshToken: String,
        val grantType: String = "refresh_token",
        val userEmail: String,
    )

    data class ImapProperties(
        val host: String = "imap.gmail.com",
        val port: Int = 993,
        val connectionTimeout: Int = 10000,
        val timeout: Int = 30000
    )
}