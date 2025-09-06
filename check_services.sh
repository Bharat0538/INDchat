#!/bin/bash

# Define service endpoints to check
declare -A services=(
  ["API Gateway"]="http://localhost:8080/actuator/health"
  ["Auth Service"]="http://localhost:8081/actuator/health"
  ["User Service"]="http://localhost:8082/actuator/health"
  ["Message Service"]="http://localhost:8083/actuator/health"
  ["Group Service"]="http://localhost:8084/actuator/health"
  ["Media Service"]="http://localhost:8085/actuator/health"
  ["Presence Service"]="http://localhost:8086/actuator/health"
  ["Notification Service"]="http://localhost:8087/actuator/health"
)

# Create results directory
mkdir -p test_results

echo "Checking all services..."
echo "======================="

# Wait a bit for services to fully start
echo "Waiting 60 seconds for all services to start up..."
sleep 60

# Check each service
for service_name in "${!services[@]}"; do
  endpoint=${services[$service_name]}
  echo "Testing $service_name at $endpoint"

  # Make a curl request and save both status code and response body
  status_code=$(curl -s -o "test_results/${service_name// /_}.json" -w "%{http_code}" "$endpoint")

  if [[ $status_code == 2* ]]; then
    echo "✅ $service_name: OK (Status: $status_code)"
  else
    echo "❌ $service_name: FAILED (Status: $status_code)"
  fi
done

echo "======================="
echo "All service checks completed. Detailed responses saved to test_results directory."
