# Levanta el front apuntando a los servicios falsos de Cypress, SIN modificar application.properties.
# Uso (PowerShell, desde la raiz del proyecto del front):  .\cypress-e2e\run-frontend-e2e.ps1
# Si PowerShell bloquea la ejecucion:  powershell -ExecutionPolicy Bypass -File .\cypress-e2e\run-frontend-e2e.ps1

$env:SPRING_PROFILES_ACTIVE = "dev"   # habilita /dev/ingresar (login por rol para los tests)

# Servicios falsos (los levanta Cypress en estos puertos)
$env:SERVICIOS_DONACIONES_DIRECCION = "http://localhost:8080"
$env:SERVICIOS_INCENTIVOS_DIRECCION = "http://localhost:8082"
$env:SERVICIOS_LOGISTICA_DIRECCION  = "http://localhost:8083"
$env:AUTH_URL         = "http://localhost:8085"
$env:AUTH_URL_BROWSER = "http://localhost:8085"
$env:CATBOX_URL       = "http://localhost:8090/user/api.php"

# Deposito (la ciudad coincide con la ciudad falsa id 10)
$env:FRONTEND_DEPOSITO_NOMBRE    = "Deposito Central"
$env:FRONTEND_DEPOSITO_CALLE     = "Deposito Central"
$env:FRONTEND_DEPOSITO_ALTURA    = "100"
$env:FRONTEND_DEPOSITO_CIUDAD_ID = "10"

# Que el rate limiter no moleste a los tests
$env:RATE_LIMIT_CAPACITY = "100000"
$env:RATE_LIMIT_REFILL_TOKENS = "100000"
$env:RATE_LIMIT_REFILL_PERIOD_SECONDS = "1"

# Observabilidad apagada / dummy (tu properties las exige sin default)
$env:OTLP_METRICS_ENABLED = "false"
$env:TRACING_SAMPLING = "0.0"
$env:APP_ENV = "e2e"
$env:OTLP_BASE_URL = "http://localhost:4318"
$env:OTLP_AUTH_HEADER = "none"
$env:MANAGEMENT_LOGGING_EXPORT_OTLP_ENABLED = "false"   # sin colector OTLP en local: evita los errores en consola

# Siempre se ejecuta desde la raiz del proyecto (donde esta mvnw.cmd), este donde este el script
Set-Location (Split-Path -Parent $PSScriptRoot)
.\mvnw.cmd spring-boot:run
