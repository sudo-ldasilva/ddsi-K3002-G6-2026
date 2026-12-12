#!/usr/bin/env bash
# Levanta el front apuntando a los servicios falsos de Cypress, SIN modificar application.properties.
# Uso (desde la raíz del proyecto del front):  ./run-frontend-e2e.sh
export SPRING_PROFILES_ACTIVE=dev            # habilita /dev/ingresar (login por rol para los tests)

# Servicios falsos (los levanta Cypress en estos puertos)
export SERVICIOS_DONACIONES_DIRECCION=http://localhost:8080
export SERVICIOS_INCENTIVOS_DIRECCION=http://localhost:8082
export SERVICIOS_LOGISTICA_DIRECCION=http://localhost:8083
export AUTH_URL=http://localhost:8085
export AUTH_URL_BROWSER=http://localhost:8085
export CATBOX_URL=http://localhost:8090/user/api.php

# Depósito (el valor de la ciudad coincide con la ciudad falsa id 10)
export FRONTEND_DEPOSITO_NOMBRE="Depósito Central"
export FRONTEND_DEPOSITO_CALLE="Depósito Central"
export FRONTEND_DEPOSITO_ALTURA=100
export FRONTEND_DEPOSITO_CIUDAD_ID=10

# Que el rate limiter no moleste a los tests
export RATE_LIMIT_CAPACITY=100000
export RATE_LIMIT_REFILL_TOKENS=100000
export RATE_LIMIT_REFILL_PERIOD_SECONDS=1

# Observabilidad apagada / dummy (tu properties las exige sin default)
export OTLP_METRICS_ENABLED=false
export TRACING_SAMPLING=0.0
export APP_ENV=e2e
export OTLP_BASE_URL=http://localhost:4318
export OTLP_AUTH_HEADER=none
export MANAGEMENT_LOGGING_EXPORT_OTLP_ENABLED=false   # sin colector OTLP en local: evita los errores en consola

./mvnw spring-boot:run
