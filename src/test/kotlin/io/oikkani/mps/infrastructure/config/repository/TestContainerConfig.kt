package io.oikkani.mps.infrastructure.config.repository

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

@TestConfiguration(proxyBeanMethods = false)
class PostgresqlTestContainersConfig {

    companion object {
        val imageNameAndTag: DockerImageName = DockerImageName.parse("postgres:18.0-alpine3.22")
        val postgresContainer: PostgreSQLContainer<*> = PostgreSQLContainer(imageNameAndTag)
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test")
            .withReuse(true)

        init {
            postgresContainer.start()

            // 환경 변수로 설정하여 Flyway가 이 DB를 사용하도록 함
            System.setProperty("spring.datasource.url", postgresContainer.jdbcUrl)
            System.setProperty("spring.datasource.username", postgresContainer.username)
            System.setProperty("spring.datasource.password", postgresContainer.password)
            System.setProperty("spring.flyway.enabled", "true")
        }
    }

    @Bean
    @ServiceConnection
    fun postgresContainer(): PostgreSQLContainer<*> = postgresContainer
}