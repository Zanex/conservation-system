#!/bin/bash
mkdir -p monitoring/grafana/provisioning/dashboards
curl -L -o monitoring/grafana/provisioning/dashboards/springboot.json https://grafana.com/api/dashboards/4701/revisions/1/download
