package io.oikkani.mps.infrastructure.outbound.google.oauth2

import io.github.oshai.kotlinlogging.KotlinLogging
import io.oikkani.mps.infrastructure.outbound.google.gmail.GmailProperties
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.annotation.JsonNaming
import java.time.Instant
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

private val logger = KotlinLogging.logger {}

@Component
class GmailOauth2TokenClient (
    private val webClient: WebClient,
    private val properties: GmailProperties,
){
    private var cachedAccessToken: String? = null
    private var tokenExpiresAt: Instant = Instant.MIN
    private val lock = ReentrantLock()

    companion object {
        private const val TOKEN_URL = "https://oauth2.googleapis.com/token"
        private const val EXPIRY_BUFFER_SECONDS = 60L // 만료 1분 전 갱신
    }

    fun getAccessToken(): String {
        lock.withLock {
            if (isTokenValid()) {
                logger.debug { "Using cached access token" }
                return cachedAccessToken!!
            }
            return refreshAccessToken()
        }
    }

    private fun isTokenValid(): Boolean {
        return cachedAccessToken != null &&
                Instant.now().plusSeconds(EXPIRY_BUFFER_SECONDS).isBefore(tokenExpiresAt)
    }

    private fun refreshAccessToken(): String {
        logger.info { "Refreshing Gmail OAuth2 access token" }
        val response = webClient.post()
            .uri(TOKEN_URL)
            .bodyValue(properties.oauth2)
            .retrieve()
            .bodyToMono<TokenResponse>()
            .block() ?: throw GmailAuthException("Failed to refresh access token")

        cachedAccessToken = response.accessToken
        tokenExpiresAt = Instant.now().plusSeconds(response.expiresIn)

        logger.info { "Access token refreshed, expires at: $tokenExpiresAt" }
        return cachedAccessToken!!
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
    private data class TokenResponse(
        val accessToken: String,
        val expiresIn: Long,
        val tokenType: String,
        val scope: String? = null
    )
}

class GmailAuthException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)