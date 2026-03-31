---
description: 
---

# Workflow: Implementazione Business Logic "Archiving Worker"
**Description**: Scrive il codice Java 21 per il modulo `archiving-worker` di LexKeep, implementando il consumer Kafka, la DLQ, la validazione eIDAS tramite DSS e il salvataggio WORM su MinIO.

## Regole Globali per l'Agente
- Usa **Java 21**. Usa esplicitamente `var` dove il tipo è ovvio.
- Usa **Lombok** (`@RequiredArgsConstructor`, `@Slf4j`, `@Data`) per ridurre il boilerplate.
- Tutte le classi devono risiedere nel package base: `it.tuadominio.lexkeep.worker`.
- Non sovrascrivere i file `build.gradle.kts` o `application.yml` esistenti.

## Step 1: Data Layer (PostgreSQL)
- Crea il package `entity` e `repository`.
- Crea l'enum `SipStatus.java` con i valori: `PENDING`, `VALIDATING`, `CONSERVED`, `FAILED`.
- Crea l'entità JPA `SipTask.java` mappata sulla tabella `conservazione_tasks`. Usa `UUID` come `@Id`. Includi i campi: `externalDocumentId` (String), `status` (SipStatus), `archiveUrn` (String), `errorDetails` (String).
- Crea l'interfaccia `SipTaskRepository.java` che estende `JpaRepository<SipTask, UUID>`.

## Step 2: Integrazione MinIO (WORM Storage)
- Crea il package `config` e `storage`.
- Crea `MinioConfig.java` leggendo le properties `minio.url`, `minio.access-key`, `minio.secret-key` e instanziando un `@Bean MinioClient`.
- Crea `MinioStorageService.java`. Scrivi un metodo per salvare uno stream di byte applicando una `Retention` di tipo `COMPLIANCE` per 10 anni (Object Lock).

## Step 3: Validazione eIDAS (Libreria DSS)
- Crea il package `validation`.
- Crea `LegalValidationService.java`.
- Integra la libreria `eu.europa.ec.joinup.sd-dss:dss-document`. Implementa un metodo che accetta un `File`, lo trasforma in `DSSDocument`, istanzia un `SignedDocumentValidator` e verifica che l'indicazione del SimpleReport sia `TOTAL_PASSED`.
- Se la firma non è valida o il file è corrotto, lancia una `ValidationException` (crea questa custom exception).

## Step 4: Core Service (L'Orchestratore)
- Crea il package `service`.
- Crea `ArchivingService.java`.
- Iniettaci il Repository, il MinioStorageService e il LegalValidationService.
- Scrivi il metodo `processAndArchive(UUID trackingId)`. Questo metodo deve:
  1. Recuperare il `SipTask` dal DB (se non esiste, lanciare errore).
  2. Aggiornare lo stato a `VALIDATING`.
  3. Recuperare il file temporaneo (mocka questo passaggio leggendo da `/tmp`).
  4. Passare il file al `LegalValidationService`.
  5. Se valido, inviare il file al `MinioStorageService`.
  6. Aggiornare il DB con lo stato `CONSERVED` e salvare l'URN di MinIO.

## Step 5: Kafka Consumers e Dead Letter Queue (DLQ)
- Crea il package `listener`.
- In `config`, crea `KafkaErrorHandlerConfig.java` che definisce un `DefaultErrorHandler` con un `DeadLetterPublishingRecoverer` (verso il suffisso `.DLT`) e un backoff di 3 tentativi.
- Crea `SipIngestionListener.java`. Usa `@KafkaListener` sul topic `sip-received`. Invoca `ArchivingService.processAndArchive()`.
- Crea `SipDlqListener.java`. Usa `@KafkaListener` sul topic `sip-received.DLT`. Questo metodo deve aggiornare il DB impostando il `SipTask` a `FAILED` e salvando l'header `KafkaHeaders.EXCEPTION_MESSAGE` nel campo `errorDetails`.

## Step 6: Conclusione
- Compila il modulo per verificare la correttezza formale del codice: `./gradlew :archiving-worker:clean compileJava`
- Avvisa l'utente quando hai completato la stesura di tutti i file.