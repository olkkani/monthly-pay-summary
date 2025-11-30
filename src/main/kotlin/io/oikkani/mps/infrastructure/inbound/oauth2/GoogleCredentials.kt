package io.oikkani.mps.infrastructure.inbound.oauth2

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "google")
data class GoogleCredentials (
    val clientId: String,
    val clientSecret: String,
    val redirectUris: String,
)