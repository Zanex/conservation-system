---
description: 
---

# Workflow: Scaffold LexKeep Worker
**Description**: Crea un nuovo microservizio Spring Boot nel monorepo LexKeep, configurando Gradle (Kotlin DSL), Kafka e aggiornando il Docker Compose.

## Step 1: Analisi e Pianificazione
- Chiedi all'utente il nome del nuovo worker (es. `signature-worker` o `notification-worker`).
- Chiedi quale topic Kafka dovrà ascoltare questo worker.
- Chiedi se il worker avrà bisogno di accedere a PostgreSQL e/o a MinIO.
- **Attendi la risposta dell'utente prima di procedere.**

## Step 2: Setup del Modulo Gradle (Kotlin DSL)
- Crea la cartella principale con il nome del worker nella root del progetto.
- Aggiungi `include("<nome-worker>")` nel file `settings.gradle.kts` presente nella root.
- Crea il file `<nome-worker>/build.gradle.kts`. Includi il plugin `org.springframework.boot` e le dipendenze specifiche. Assicurati di aggiungere sempre `implementation(project(":common-dto"))` per ereditare i modelli condivisi.

## Step 3: Scaffolding del Codice Java 21
- Crea la struttura delle cartelle standard: `src/main/java/it/tuadominio/lexkeep/worker/<nome_sanitizzato>` e `src/main/resources`.
- Crea la classe principale `Application.java` annotata con `@SpringBootApplication`.
- Se l'utente ha richiesto Kafka, crea una classe `KafkaListenerConfig.java` in ascolto sul topic specificato, implementando un semplice log alla ricezione del messaggio.
- Crea un file `application.yml`. Configura una porta server libera (es. 8082, 8083), abilita i Virtual Threads (`spring.threads.virtual.enabled: true`) e copia le connessioni per Kafka/DB/MinIO dagli altri worker esistenti.

## Step 4: Containerizzazione (Regola Rigida)
- Crea un `Dockerfile` nella root del nuovo worker. 
- Devi usare tassativamente il pattern **Multi-stage Build con Layered JARs** di Spring Boot 3 (usa `maven:3.9-eclipse-temurin-21` come builder ed `eclipse-temurin:21-jre-jammy` per il runtime), copiando esattamente la struttura del Dockerfile di `ingestion-api`.

## Step 5: Aggiornamento Infrastruttura Locale
- Apri il file `docker-compose.yml` nella root del progetto.
- Aggiungi il nuovo worker sotto `services:`, mappando la porta corretta e collegandolo alla rete `lexkeep-net`.

## Step 6: Validazione Finale
- Apri il terminale integrato di Antigravity.
- Esegui autonomamente il comando: `./gradlew :<nome-worker>:clean build -x test`
- Se la build fallisce, analizza l'errore (es. problemi di Kotlin DSL), correggilo e riprova.
- Quando la build passa, mostra all'utente un riepilogo dei file creati e chiedi se vuole procedere con il commit.