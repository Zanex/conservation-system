# Sistema di Conservazione Documentale PA Italiana (LexKeep)

[![Java Version](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-Open%20Source-blue.svg)](#)
[![Compliance](https://img.shields.io/badge/Compliance-AgID%20%7C%20CAD%20%7C%20GDPR-red.svg)](#conformit%C3%A0-normativa)

## 📌 Descrizione del Progetto

**LexKeep** è un Proof of Concept (POC) di un sistema di conservazione a norma per la Pubblica Amministrazione Italiana. Il sistema implementa un'architettura a microservizi robusta, scalabile e sicura, progettata per garantire l'integrità, l'autenticità e la reperibilità dei documenti informatici nel lungo periodo, in piena conformità con le Linee Guida AgID e il Modello OAIS (ISO 14721).

---

## ⚖️ Conformità Normativa

Il sistema è progettato per rispettare i seguenti pilastri normativi italiani ed europei:

*   **CAD (Codice dell'Amministrazione Digitale)**: D.Lgs. 82/2005 (Art. 40-44).
*   **Linee Guida AgID 2020**: Standard tecnici per la formazione, gestione e conservazione dei documenti informatici.
*   **DPCM 3/12/2013**: Regole tecniche sul sistema di conservazione.
*   **GDPR (UE 2016/679)**: Protezione dei dati personali, oscuramento PII e audit log.
*   **eIDAS (UE 910/2014)**: Firme elettroniche qualificate (PAdES-LTA, CAdES) e marche temporali.
*   **UNI 11386:2020 (SInCRO)**: Schema dei metadati per lo scambio dei dati tra sistemi di conservazione.
*   **ISO 14721 (OAIS)**: Modello funzionale SIP ➔ AIP ➔ DIP.

---

## 🏗️ Architettura del Sistema

Il sistema adotta un'architettura a microservizi orchestrata tramite **Spring Cloud Gateway** e **Keycloak** per l'Identity & Access Management.

### Componenti Principali:

| Servizio | Porta | Descrizione |
| :--- | :--- | :--- |
| **API Gateway** | 8080 | Gateway centrale con Rate Limiting (Redis) e Circuit Breaker. |
| **Core Service** | 8081 | Gestione pacchetti AIP, hash-chain immutabile SHA-256 e Audit. |
| **Versamento** | 8082 | Intake SIP, validazione e trasformazione in AIP via Flowable. |
| **Firma Digital** | 8084 | Integrazione EU DSS per PAdES-LTA e marcatura temporale. |
| **Notifiche** | 8083 | Dispatcher mail/PEC tramite code RabbitMQ. |
| **Fascicolo** | 8088 | Gestione fascicoli elettronici a norma UNI 11386 (SInCRO). |
| **FOIA** | 8089 | Portale Accesso Civico con PII Redaction automatica. |
| **Assistente AI** | 8090 | RAG con Claude 3.5 per supporto al Responsabile della Conservazione. |
| **Manuale** | 8091 | Generazione automatica del Manuale di Conservazione (Art. 11 DPCM). |

---

## 🛠️ Stack Tecnologico

*   **Linguaggio**: Java 21 (Virtual Threads abilitati).
*   **Framework**: Spring Boot 3.3, Spring Cloud Gateway.
*   **Database**: PostgreSQL 16 (Multi-tenancy schema-per-tenant).
*   **Storage**: MinIO (WORM Compliance via Object Lock).
*   **Messaging**: RabbitMQ.
*   **Search & Analytics**: OpenSearch (k-NN per ricerca ibrida/vettoriale).
*   **Security**: Keycloak (OIDC/JWT), OpenBao/Vault (Secrets management).
*   **Workflow Engine**: Flowable BPMN.
*   **Tools**: EU DSS, iText 7, Prometheus, Grafana.

---

## 🚀 Come Iniziare

### Prerequisiti

*   Docker & Docker Compose
*   JDK 21
*   Gradle 8.x

### Avvio rapido tramite Docker Compose

Il progetto include una configurazione Docker completa per l'infrastruttura e i servizi.

```bash
# Avvio di tutta l'infrastruttura (DB, Kafka/Rabbit, MinIO, Keycloak)
docker-compose up -d
```

### Configurazione Iniziale

Eseguire lo script di inizializzazione per configurare bucket MinIO, realm Keycloak e indici OpenSearch:

```bash
./init-lexkeep.sh
```

---

## 📊 Monitoraggio e Compliance

Il sistema espone metriche dettagliate tramite **Micrometer** visualizzabili su **Grafana** (porta 3000):

*   **SLA Compliance**: Monitoraggio % PDF/A e firme valide.
*   **Integrity Check**: Rilevamento violazioni della catena hash in tempo reale.
*   **Health Checks**: Stato dei microservizi e delle dipendenze esterne.

---

## 📂 Struttura del Repository

```text
.
├── lexkeep/                   # Sorgenti Microservizi
│   ├── api-gateway/           # Gateway Spring Cloud
│   ├── core-service/          # Gestione AIP e Audit
│   ├── versamento-service/    # Intake SIP
│   ├── archiving-worker/      # Processamento asincrono WORM
│   └── common-dto/            # Modelli dati condivisi
├── performance-tests/         # Script per Load Testing
├── init-lexkeep.sh            # Script di setup
└── docker-compose.yml         # Orchestrazione locale
```

---

## 📝 Note per lo Sviluppo

*   **Multi-tenancy**: Il sistema supporta l'isolamento totale degli Enti PA tramite schemi database separati iniettati tramite il claim `ente_ipa` nel JWT.
*   **Audit Trail**: Ogni operazione significativa è registrata in una catena hash immutabile per garantire la non-ripudiabilità a fini legali.

---

© 2026 - Progetto LexKeep - Sviluppato per la Pubblica Amministrazione Italiana.
