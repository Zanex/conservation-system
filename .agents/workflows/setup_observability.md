---
description: Setup Observability as Code (Prometheus & Grafana)
---

# Workflow: Setup Observability as Code (Prometheus & Grafana)
**Description**: Crea le configurazioni per Prometheus e il provisioning automatico di Grafana per LexKeep, aggiornando il Docker Compose per caricare automaticamente le dashboard di Spring Boot.

## Regole Globali per l'Agente
- Crea i file di configurazione nella root del progetto o in una nuova cartella `monitoring/`.
- Non eliminare servizi esistenti nel `docker-compose.yml`, ma limitati ad aggiornare i blocchi `prometheus` e `grafana`.

## Step 1: Configurazione di Prometheus
- Crea il file `prometheus.yml` nella root del progetto.
- Imposta `scrape_interval: 15s`.
- Configura 3 `scrape_configs` (job):
  1. `prometheus` (target: `localhost:9090`)
  2. `ingestion-api` (target: `host.docker.internal:8080`, metrics_path: `/actuator/prometheus`)
  3. `archiving-worker` (target: `host.docker.internal:8081`, metrics_path: `/actuator/prometheus`)

## Step 2: Provisioning Data Source (Grafana)
- Crea l'alberatura: `monitoring/grafana/provisioning/datasources/`.
- Crea il file `prometheus-datasource.yml` all'interno.
- Configura un `apiVersion: 1` con una lista `datasources` contenente Prometheus (URL: `http://prometheus:9090`, access: `proxy`, isDefault: true).

## Step 3: Provisioning Dashboard (Grafana)
- Crea l'alberatura: `monitoring/grafana/provisioning/dashboards/`.
- Crea il file `dashboards.yml` all'interno.
- Configura un `apiVersion: 1` con un provider che legga i file JSON dalla cartella `/var/lib/grafana/dashboards` (imposta `options.path: /var/lib/grafana/dashboards`).
- Poiché l'Agente non può scaricare file JSON enormi da internet in modo affidabile, crea uno script bash chiamato `download-dashboard.sh` nella cartella `monitoring/`. Questo script deve eseguire un comando `curl` per scaricare la revisione più recente della dashboard ID 4701 (JVM Micrometer) salvandola in `monitoring/grafana/provisioning/dashboards/springboot.json`.
  *(URL da usare nel curl: https://grafana.com/api/dashboards/4701/revisions/1/download)*

## Step 4: Aggiornamento Docker Compose
- Apri il file `docker-compose.yml` nella root.
- Cerca il servizio `prometheus` e assicurati che abbia il volume: `- ./prometheus.yml:/etc/prometheus/prometheus.yml`.
- Cerca il servizio `grafana` e aggiungi questi volumi:
  - `- ./monitoring/grafana/provisioning/datasources:/etc/grafana/provisioning/datasources`
  - `- ./monitoring/grafana/provisioning/dashboards:/etc/grafana/provisioning/dashboards`
  - `- ./monitoring/grafana/provisioning/dashboards:/var/lib/grafana/dashboards`

## Step 5: Esecuzione e Messaggio Finale
- Apri il terminale integrato ed esegui autonomamente lo script `bash monitoring/download-dashboard.sh` per scaricare il file JSON della dashboard.
- Avvisa l'utente che l'osservabilità è configurata. Suggerisci di riavviare i container con `docker compose down` e `docker compose up -d` per caricare i nuovi volumi.