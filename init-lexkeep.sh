#!/bin/bash

echo "🚀 Inizializzazione del monorepo LexKeep in corso..."

# 1. Creazione della cartella radice
mkdir -p lexkeep
cd lexkeep

# 2. Creazione dell'alberatura delle cartelle
mkdir -p common-dto/src/main/java/it/tuadominio/lexkeep/dto
mkdir -p ingestion-api/src/main/java/it/tuadominio/lexkeep/api
mkdir -p ingestion-api/src/main/resources
mkdir -p archiving-worker/src/main/java/it/tuadominio/lexkeep/worker
mkdir -p archiving-worker/src/main/resources

# 3. File di Root: settings.gradle.kts
cat << 'EOF' > settings.gradle.kts
rootProject.name = "lexkeep"
include("common-dto")
include("ingestion-api")
include("archiving-worker")
EOF

# 4. File di Root: build.gradle.kts
cat << 'EOF' > build.gradle.kts
plugins {
    id("org.springframework.boot") version "3.2.4" apply false
}

subprojects {
    apply(plugin = "java")

    group = "it.tuadominio.lexkeep"
    version = "1.0.0-SNAPSHOT"

    configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    repositories {
        mavenCentral()
    }

    dependencies {
        val springBom = platform("org.springframework.boot:spring-boot-dependencies:3.2.4")
        "implementation"(springBom)
        "annotationProcessor"(springBom)
        "testImplementation"(springBom)

        "compileOnly"("org.projectlombok:lombok")
        "annotationProcessor"("org.projectlombok:lombok")
        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}
EOF

# 5. Modulo Common: build.gradle.kts
cat << 'EOF' > common-dto/build.gradle.kts
dependencies {
    implementation("com.fasterxml.jackson.core:jackson-annotations")
    implementation("jakarta.validation:jakarta.validation-api")
}
EOF

# 6. Modulo Ingestion API: build.gradle.kts
cat << 'EOF' > ingestion-api/build.gradle.kts
plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":common-dto"))
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("org.postgresql:postgresql")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("io.micrometer:micrometer-registry-prometheus")
}
EOF

# 7. Modulo Worker: build.gradle.kts
cat << 'EOF' > archiving-worker/build.gradle.kts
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
}
EOF

# 8. Docker Compose e Prometheus Config
cat << 'EOF' > docker-compose.yml
version: '3.8'
services:
  postgres:
    image: postgres:16-alpine
    container_name: lexkeep-postgres
    environment:
      POSTGRES_USER: lexkeep_user
      POSTGRES_PASSWORD: LexKeepPassword2026!
      POSTGRES_DB: lexkeep_db
    ports: ["5432:5432"]
    networks: [lexkeep-net]

  kafka:
    image: bitnami/kafka:3.7
    container_name: lexkeep-kafka
    environment:
      - KAFKA_CFG_NODE_ID=1
      - KAFKA_CFG_PROCESS_ROLES=controller,broker
      - KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=1@kafka:9093
      - KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093,EXTERNAL://:9094
      - KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://kafka:9092,EXTERNAL://localhost:9094
      - KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,EXTERNAL:PLAINTEXT,PLAINTEXT:PLAINTEXT
      - KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER
    ports: ["9094:9094"]
    networks: [lexkeep-net]

  minio:
    image: minio/minio:latest
    container_name: lexkeep-minio
    command: server /data --console-address ":9001"
    environment:
      MINIO_ROOT_USER: admin
      MINIO_ROOT_PASSWORD: SuperSecretWorm2026
    ports: ["9000:9000", "9001:9001"]
    networks: [lexkeep-net]

  minio-setup:
    image: minio/mc:latest
    container_name: lexkeep-minio-setup
    depends_on: [minio]
    entrypoint: >
      /bin/sh -c "sleep 5; mc alias set myminio http://minio:9000 admin SuperSecretWorm2026; mc mb myminio/lexkeep-vault --with-lock; exit 0;"
    networks: [lexkeep-net]

  keycloak:
    image: quay.io/keycloak/keycloak:24.0
    container_name: lexkeep-keycloak
    environment:
      KEYCLOAK_ADMIN: admin
      KEYCLOAK_ADMIN_PASSWORD: admin
    command: start-dev
    ports: ["8082:8080"]
    networks: [lexkeep-net]

networks:
  lexkeep-net:
    driver: bridge
EOF

# 9. Application YML (API e Worker)
cat << 'EOF' > ingestion-api/src/main/resources/application.yml
server:
  port: 8080
spring:
  application:
    name: lexkeep-ingestion-api
  threads:
    virtual:
      enabled: true
  datasource:
    url: jdbc:postgresql://localhost:5432/lexkeep_db
    username: lexkeep_user
    password: LexKeepPassword2026!
  jpa:
    hibernate:
      ddl-auto: update
  kafka:
    bootstrap-servers: localhost:9094
EOF

cat << 'EOF' > archiving-worker/src/main/resources/application.yml
server:
  port: 8081
spring:
  application:
    name: lexkeep-archiving-worker
  threads:
    virtual:
      enabled: true
  datasource:
    url: jdbc:postgresql://localhost:5432/lexkeep_db
    username: lexkeep_user
    password: LexKeepPassword2026!
  jpa:
    hibernate:
      ddl-auto: update
  kafka:
    bootstrap-servers: localhost:9094
    consumer:
      group-id: lexkeep-archivers
      auto-offset-reset: earliest
minio:
  url: http://localhost:9000
  access-key: admin
  secret-key: SuperSecretWorm2026
  bucket: lexkeep-vault
EOF

# 10. Classi Main per far avviare Spring Boot
cat << 'EOF' > ingestion-api/src/main/java/it/tuadominio/lexkeep/api/IngestionApplication.java
package it.tuadominio.lexkeep.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class IngestionApplication {
    public static void main(String[] args) {
        SpringApplication.run(IngestionApplication.class, args);
    }
}
EOF

cat << 'EOF' > archiving-worker/src/main/java/it/tuadominio/lexkeep/worker/WorkerApplication.java
package it.tuadominio.lexkeep.worker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WorkerApplication {
    public static void main(String[] args) {
        SpringApplication.run(WorkerApplication.class, args);
    }
}
EOF

# Generazione del Wrapper di Gradle
echo "⚙️  Generazione del Gradle Wrapper..."
gradle wrapper --gradle-version 8.7

echo "✅ Setup completato! Il progetto LexKeep è pronto nella cartella ./lexkeep"
