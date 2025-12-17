package io.oikkani.mps.infrastructure.inbound.mail

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.annotation.JsonNaming
import tools.jackson.module.kotlin.jacksonObjectMapper
class JsonSnakeCaseMappingTest: DescribeSpec({


//    val objectMapper = jsonObject
val objectMapper = jacksonObjectMapper()

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
    data class TokenResponse(
        val accessToken: String,
        val expiresIn: Long,
        val tokenType: String,
        val scope: String? = null
    )


    describe("json snake case mapping"){
        val json = """
            {
                "access_token": "ya29.a0AfH6SM...",
                "expires_in": 3599,
                "token_type": "Bearer",
                "scope": "https://mail.google.com/"
            }
        """.trimIndent()
        context("when json to class"){
            val response = objectMapper.readValue(json, TokenResponse::class.java)
            it("mapping should be success"){
                response.accessToken shouldBe "ya29.a0AfH6SM..."
                response.expiresIn shouldBe 3599L
                response.tokenType shouldBe "Bearer"
                response.scope shouldBe "https://mail.google.com/"
            }
        }

    }
})
