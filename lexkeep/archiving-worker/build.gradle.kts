plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":common-dto"))
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("org.postgresql:postgresql")
    implementation("io.minio:minio:8.5.9")
    implementation("eu.europa.ec.joinup.sd-dss:dss-document:5.11.1")
    implementation("eu.europa.ec.joinup.sd-dss:dss-tsl-validation:5.11.1")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("io.micrometer:micrometer-registry-prometheus")
    implementation("io.micrometer:micrometer-tracing-bridge-brave")
    implementation("com.github.loki4j:loki-logback-appender:1.5.1")
}
