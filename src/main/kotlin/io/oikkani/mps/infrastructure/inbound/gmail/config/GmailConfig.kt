package io.oikkani.mps.infrastructure.inbound.gmail.config

import io.oikkani.mps.infrastructure.inbound.gmail.GmailProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

@Configuration
@EnableConfigurationProperties(GmailProperties::class)
class GmailConfig {

    @Bean
    fun webClient(): WebClient = WebClient.builder().build()
}