#!/bin/bash

# run-test.sh
echo "Avvio k6 load test tramite Docker..."
docker run --rm -i --network="host" -v $(pwd):/test grafana/k6 run /test/stress-test.js
