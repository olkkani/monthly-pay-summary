package io.oikkani.mps

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class MonthlyPaySummaryApplication

fun main(args: Array<String>) {
    runApplication<MonthlyPaySummaryApplication>(*args)
}
