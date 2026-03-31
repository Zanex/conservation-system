---
description: Refactoring Archiving Worker (Claim Check Pattern & WORM)
---

# Workflow: Refactoring Archiving Worker (Claim Check Pattern & WORM)
**Description**: Modifica il microservizio `archiving-worker` per leggere i file dal bucket temporaneo di staging, validarli tramite DSS e spostarli definitivamente nel bucket WORM (vault) applicando la Object Lock Compliance.

## Regole Globali per l'Agente
- Lavora esclusivamente sul modulo `archiving-worker`.
- Assicurati che il modulo abbia la dipendenza `implementation("io.minio:minio:8.5.9")`.

## Step 1: Configurazione MinIO
- Apri `archiving-worker/src/main/resources/application.yml`.
- Assicurati che le properties di MinIO siano complete:
  ```yaml
  minio:
    url: http://localhost:9000
    access-key: admin
    secret-key: SuperSecretWorm2026
    staging-bucket: lexkeep-staging
    vault-bucket: lexkeep-vault
- Crea o aggiorna it.tuadominio.lexkeep.worker.config.MinioConfig.java per esporre il @Bean MinioClient.

## Step 2: Aggiornamento dello Storage Service
- Apri it.tuadominio.lexkeep.worker.storage.MinioStorageService.java (o crealo se non esiste).
- Inietta il MinioClient e leggi i nomi dei due bucket dalle properties.
- Implementa tre metodi principali:
  - public InputStream downloadFromStaging(String trackingId): Usa minioClient.getObject() puntando al bucket di staging per scaricare il file (ricorda che l'object name è "staging/" + trackingId + ".pdf").
  - public String moveToVault(String trackingId, InputStream fileStream): Usa minioClient.putObject() puntando al bucket vault. Applica una Retention di tipo COMPLIANCE valida per 10 anni (3650 giorni). Usa come object name l'URN di conservazione (es. "urn:lexkeep:sip:" + trackingId + ".pdf").
  - public void deleteFromStaging(String trackingId): Usa minioClient.removeObject() per pulire il file dal bucket di staging dopo il salvataggio con successo.

## Step 3: Refactoring del Core Service
- Apri it.tuadominio.lexkeep.worker.service.ArchivingService.java.
- Modifica il metodo processAndArchive(UUID trackingId):
  - Recupera il SipTask da DB e imposta lo stato su VALIDATING.
  - Ottieni lo stream del file invocando minioStorageService.downloadFromStaging(trackingId.toString()).
  - Salva temporaneamente lo stream in un File locale (la libreria DSS LegalValidationService richiede un file fisico per la validazione eIDAS).
  - Passa il file a legalValidationService.validate(file).
  - Se la validazione passa, riapri un FileInputStream e passalo a minioStorageService.moveToVault(...).
  - Aggiorna il DB con lo stato CONSERVED e l'URN generato.
  - Invoca minioStorageService.deleteFromStaging(...) e infine elimina il file temporaneo locale usato per il DSS.

## Step 4: Validazione
- Apri il terminale integrato.
- Esegui ./gradlew :archiving-worker:clean compileJava per validare il codice.
- Avvisa l'utente che il worker è ora integrato end-to-end con MinIO.