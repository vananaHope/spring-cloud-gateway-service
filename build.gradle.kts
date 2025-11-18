group = "com.ecommerce"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

plugins {
    id("org.springframework.boot") version "3.2.5"
    id("io.spring.dependency-management") version "1.1.5"
    kotlin("jvm") version "1.9.24"
    kotlin("plugin.spring") version "1.9.24"
}

// 1. 스프링 클라우드 의존성 버전을 관리하기 위한 BOM(Bill of Materials) 설정
dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:2023.0.1")
    }
}

dependencies {
    // 2. Spring Cloud Gateway 핵심 스타터
    // (내부에 spring-boot-starter-webflux, netty 포함)
    implementation("org.springframework.cloud:spring-cloud-starter-gateway")
    // 3. 코루틴과 Reactor (WebFlux)를 함께 사용하기 위한 의존성 (향후 사용)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")

    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
    // (인증/인가를 위한 의존성은 04.03절에서 추가)
    testImplementation("org.springframework.boot:spring-boot-starter-test")

    implementation("io.jsonwebtoken:jjwt-api:0.12.5")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.5")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.5")
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(17)
}