---
description: Refactoring Ingestion API (Claim Check Pattern su MinIO)
---

# Workflow: Refactoring Ingestion API (Claim Check Pattern su MinIO)
**Description**: Modifica il microservizio `ingestion-api` per eliminare il salvataggio su file system locale (`/tmp`) e implementare il caricamento diretto (Staging) su MinIO prima della pubblicazione dell'evento su Kafka.

## Regole Globali per l'Agente
- Lavora esclusivamente sul modulo `ingestion-api`.
- Non rimuovere le dipendenze esistenti, aggiungi solo quelle necessarie.
- Usa le classi del pacchetto `io.minio.*`.

## Step 1: Aggiornamento Dipendenze e Configurazione
- Apri `ingestion-api/build.gradle.kts` e aggiungi la dipendenza: `implementation("io.minio:minio:8.5.9")`.
- Apri `ingestion-api/src/main/resources/application.yml` e aggiungi il blocco di configurazione per MinIO:
  ```yaml
  minio:
    url: http://localhost:9000
    access-key: admin
    secret-key: SuperSecretWorm2026
    staging-bucket: lexkeep-staging

## Step 2: Configurazione Client MinIO
- Crea il package it.tuadominio.lexkeep.api.config.
- Crea la classe MinioConfig.java annotata con @Configuration.
- Leggi le properties (@Value) per url, access-key e secret-key.
- Definisci un @Bean MinioClient utilizzando il builder di MinIO.

## Step 3: Creazione del Servizio di Staging
- Crea il package it.tuadominio.lexkeep.api.storage.
- Crea la classe MinioStagingService.java annotata con @Service.
- Inietta il MinioClient e leggi il valore minio.staging-bucket.
- All'avvio (tramite @PostConstruct o controllo inline), verifica se il bucket lexkeep-staging esiste tramite bucketExists(). Se non esiste, crealo con makeBucket(). (Nota: questo bucket non avrà la retention WORM, serve solo da area di transito).
- Crea il metodo public String uploadToStaging(UUID trackingId, MultipartFile file).
- Questo metodo deve usare minioClient.putObject(...) per salvare lo stream del file nel bucket.
- Usa come nome dell'oggetto (objectName) una stringa formattata: "staging/" + trackingId.toString() + ".pdf".
- Gestisci le eccezioni specifiche di MinIO e lancia una RuntimeException (o custom exception) in caso di fallimento.
- Ritorna l'objectName generato.

## Step 4: Refactoring del Core Service
- Apri la classe IngestionService.java.
- Inietta il nuovo MinioStagingService.
- Elimina la riga che salva il file in System.getProperty("java.io.tmpdir").
- Al suo posto, invoca minioStagingService.uploadToStaging(trackingId, document).
- Se il salvataggio su MinIO fallisce, l'eccezione farà scattare il rollback del @Transactional e il database non verrà sporcato.

## Step 5: Validazione
- Apri il terminale integrato.
- Esegui ./gradlew :ingestion-api:clean compileJava per assicurarti che non ci siano errori di compilazione o importazioni mancanti.
- Avvisa l'utente del completamento dell'operazione.