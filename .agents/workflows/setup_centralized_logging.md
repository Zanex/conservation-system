---
description: Setup Log Centralizzati (PLG Stack & Tracing)
---

# Workflow: Setup Log Centralizzati (PLG Stack & Tracing)
**Description**: Configura l'osservabilità avanzata per il monorepo LexKeep. Introduce lo stack PLG (Promtail, Loki, Grafana) nel Docker Compose e abilita il Distributed Tracing in Spring Boot per correlare i log tra API e Worker tramite Trace ID.

## Regole Globali per l'Agente
- Non rimuovere o sovrascrivere i servizi esistenti nel `docker-compose.yml` (database, broker, storage), ma aggiungi in coda i nuovi blocchi.
- Crea le cartelle necessarie prima di scriverci i file.
- Rispetta scrupolosamente l'indentazione YAML.

## Step 1: Distributed Tracing in Spring Boot
- Apri `ingestion-api/build.gradle.kts` e `archiving-worker/build.gradle.kts`.
- Aggiungi in entrambi il blocco dependencies:
  `implementation("io.micrometer:micrometer-tracing-bridge-brave")`
- Apri `ingestion-api/src/main/resources/application.yml` e `archiving-worker/src/main/resources/application.yml`.
- Aggiungi in coda a entrambi questo blocco di configurazione per i log:
```yaml
logging:
  pattern:
    level: "%5p [${spring.application.name:},%X{traceId:-},%X{spanId:-}]"

## Step 2: Aggiornamento Infrastruttura (docker-compose.yml)
- Apri il file docker-compose.yml nella root del progetto.
- Aggiungi i seguenti due servizi sotto il blocco services:
YAML
  loki:
    image: grafana/loki:2.9.2
    container_name: lexkeep-loki
    command: -config.file=/etc/loki/local-config.yaml
    ports:
      - "3100:3100"
    networks:
      - lexkeep-net

  promtail:
    image: grafana/promtail:2.9.2
    container_name: lexkeep-promtail
    volumes:
      - /var/run/docker.sock:/var/run/docker.sock:ro
      - ./monitoring/promtail/config.yml:/etc/promtail/config.yml
    command: -config.file=/etc/promtail/config.yml
    networks:
      - lexkeep-net
    depends_on:
      - loki

## Step 3: Configurazione di Promtail
- Crea la cartella monitoring/promtail/ nella root.
- Crea il file config.yml al suo interno e incollaci questo:
YAML
server:
  http_listen_port: 9080
  grpc_listen_port: 0

positions:
  filename: /tmp/positions.yaml

clients:
  - url: http://loki:3100/loki/api/v1/push

scrape_configs:
  - job_name: system
    docker_sd_configs:
      - host: unix:///var/run/docker.sock
        refresh_interval: 5s
    relabel_configs:
      - source_labels: ['__meta_docker_container_name']
        regex: '/(.*)'
        target_label: 'container'

## Step 4: Provisioning Datasource per Grafana
- Assicurati che esista la cartella monitoring/grafana/provisioning/datasources/.
- Crea il file loki-datasource.yml al suo interno con questo contenuto:
YAML
apiVersion: 1
datasources:
  - name: Loki
    type: loki
    access: proxy
    url: http://loki:3100
    isDefault: false
    version: 1
    editable: false

## Step 5: Validazione e Riavvio
- Avvisa l'utente che la configurazione dei log centralizzati è stata completata.
- Istruisci l'utente a eseguire docker compose down e docker compose up -d per far partire i nuovi container Loki e Promtail.
- Spiega brevemente che in Grafana, sotto la sezione "Explore", potrà ora selezionare "Loki" come origine dati e filtrare i log per {container="lexkeep-ingestion-api"}.