---
description: Implementazione Business Logic "Ingestion API"
---

# Workflow: Implementazione Business Logic "Ingestion API"
**Description**: Scrive il codice Java 21 per il modulo `ingestion-api` di LexKeep. Implementa il controller REST per il caricamento dei file (multipart), la validazione del token JWT (Keycloak), il salvataggio su PostgreSQL e la pubblicazione dell'evento su Kafka.

## Regole Globali per l'Agente
- Usa **Java 21**. Privilegia `var` per la leggibilità.
- Usa **Lombok** (`@RequiredArgsConstructor`, `@Slf4j`) per la dependency injection e il logging.
- Il package base per tutte le classi è: `it.tuadominio.lexkeep.api`.
- Ricorda che questo modulo dipende da `common-dto` (dove risiedono `SincroMetadata` e `AsyncResponse`). Non ricreare i DTO.

## Step 1: Configurazione Sicurezza (Keycloak OAuth2)
- Crea il package `config`.
- Crea la classe `SecurityConfig.java` annotata con `@Configuration` e `@EnableWebSecurity`.
- Definisci un `@Bean SecurityFilterChain`.
- Regole di autorizzazione:
  - Consenti l'accesso pubblico agli endpoint di monitoraggio: `.requestMatchers("/actuator/**").permitAll()`.
  - Richiedi esplicitamente l'autority `SCOPE_versamento` per le chiamate API: `.requestMatchers("/api/v1/sip").hasAuthority("SCOPE_versamento")`.
  - Richiedi l'autenticazione per tutto il resto.
- Configura il resource server per JWT: `.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))`.

## Step 2: Data Layer (PostgreSQL)
- Crea i package `entity` e `repository`.
- Crea l'enum `SipStatus.java` (PENDING, VALIDATING, CONSERVED, FAILED).
- Crea l'entità JPA `SipTask.java` (`@Entity`, `@Table(name = "conservazione_tasks")`). Usa `UUID trackingId` come `@Id` e aggiungi i campi `externalDocumentId` e `status`.
- Crea l'interfaccia `SipTaskRepository.java` che estende `JpaRepository<SipTask, UUID>`.

## Step 3: Core Service (Kafka Producer & Staging)
- Crea il package `service`.
- Crea `IngestionService.java` annotato con `@Service`.
- Inietta `SipTaskRepository` e `KafkaTemplate<String, String>`.
- Crea il metodo `@Transactional public AsyncResponse processIncomingSip(MultipartFile document, SincroMetadata metadata)`.
- Logica del metodo:
  1. Genera un nuovo `UUID trackingId`.
  2. Salva il file `document` nella cartella temporanea di sistema (`System.getProperty("java.io.tmpdir")`) prefissandolo con il `trackingId`.
  3. Crea un nuovo `SipTask` con stato `PENDING` e salvalo nel DB.
  4. Invia un messaggio Kafka al topic `sip-received`. Usa `trackingId.toString()` sia come chiave che come valore del messaggio.
  5. Ritorna un nuovo oggetto `AsyncResponse` (dal modulo common-dto) con il trackingId, lo stato "PENDING" e un messaggio di successo.

## Step 4: REST Controller (Il Gateway)
- Crea il package `controller`.
- Crea `SipController.java` annotato con `@RestController` e `@RequestMapping("/api/v1/sip")`.
- Inietta `IngestionService`.
- Crea un metodo `POST` gestito da `@PostMapping`, che consuma `MediaType.MULTIPART_FORM_DATA_VALUE`.
- Usa `@RequestPart("document") MultipartFile document` per il file PDF.
- Usa `@RequestPart("metadata") String metadataJson` per i metadati.
- Inietta `ObjectMapper` e deserializza `metadataJson` in un oggetto `SincroMetadata` (cattura e gestisci eventuali eccezioni di parsing lanciando una `ResponseStatusException` 400 Bad Request).
- Invoca il service e restituisci la risposta incapsulata in un `ResponseEntity.accepted().body(...)`.

## Step 5: Validazione e Compilazione
- Apri il terminale integrato dell'IDE.
- Lancia il comando: `./gradlew :ingestion-api:clean compileJava`
- Analizza eventuali errori di compilazione (es. dipendenze mancanti, nomi di package errati) e correggili in autonomia.
- Avvisa l'utente quando il modulo API è pronto e compilato correttamente.