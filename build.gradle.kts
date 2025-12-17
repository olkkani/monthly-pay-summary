plugins {
    kotlin("jvm") version "2.2.21"
    kotlin("plugin.spring") version "2.2.21"
    id("org.springframework.boot") version "4.0.0"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("plugin.jpa") version "2.2.21"
    alias(libs.plugins.jooq.monosoul)
    alias(libs.plugins.kapt)
}

group = "io.oikkani"
description = "monthly-pay-summary"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // common
    implementation(libs.bundles.kotlin)
    implementation(libs.bundles.common)
    // server
    implementation(libs.spring.web) {
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-tomcat")
    }
    implementation(libs.bundles.server)
    // monitoring and logging
    implementation(libs.kotlin.logging)
    // persistence and db
    implementation(libs.bundles.persistence)
    runtimeOnly(libs.postgresql)
    jooqCodegen(libs.postgresql)
    // development only
    developmentOnly(libs.bundles.develop)
    testAndDevelopmentOnly(libs.h2)
    kapt(libs.spring.configuration.processor)
    // imap
//    implementation(libs.spring.integration)
    implementation(libs.spring.mail)
    implementation(libs.bundles.google)
    // excel and sheet
    implementation(libs.apache.poi.ooxml)
    //test
    testImplementation(libs.bundles.test) {
        exclude(group = "org.junit.vintage", module = "junit-vintage-engine")
        exclude(group = "org.hamcrest", module = "hamcrest")
    }
    testImplementation(libs.bundles.test.container)
}
// jooq and flyway config
val jooqGeneratedOutput = project.layout.buildDirectory.dir("generated-jooq") // 경로 변수화
sourceSets {
    main {
        kotlin.srcDirs(jooqGeneratedOutput)
    }
}
tasks {
    clean {
        doLast {
            jooqGeneratedOutput.get().asFile.deleteRecursively()
        }
    }
    test {
        useJUnitPlatform()
        jvmArgs(
            "-Xshare:off",
            "-XX:+EnableDynamicAgentLoading" // JDK 21+ Mock config. hide warning message

        )
    }
    generateJooqClasses {
        schemas.set(listOf("public"))
        basePackageName.set("org.jooq.generated")
        migrationLocations.setFromFilesystem("src/main/resources/db/migration")
        outputDirectory.set(project.layout.buildDirectory.dir("generated-jooq"))
        flywayProperties.put("flyway.placeholderReplacement", "false")
        includeFlywayTable.set(true)
        outputSchemaToDefault.add("public")
        schemaToPackageMapping.put("public", "model")

        usingJavaConfig {
            /* "this" here is the org.jooq.meta.jaxb.Generator configure it as you please */
        }
    }
}


kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
    }
}

allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}