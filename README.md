# DDSi 2026 Grupo 6

## Integrantes
| Nombre                          | Usuario                  | Mail                               |
|---------------------------------|--------------------------|------------------------------------|
| **Burcheri Voet, Andrés Iván**  | @Andresx2005             | <aburcherivoet@frba.utn.edu.ar>    |
| **Bonifati, Antonella Justine** | @annkizz                 | <abonifati@frba.utn.edu.ar>        |
| **Da Silva, Leonardo Ezequiel** | @sudo-ldasilva           | <ldasilva@frba.utn.edu.ar>         |
| **Gitman, Bryan Emiliano**      | @BryanGitman             | <bgitman@frba.utn.edu.ar>          |
| **Gonzalez Caceres, Catalina**  | @catalina-gc             | <cgonzalezcaceres@frba.utn.edu.ar> |
| **Ricciardi, Belén**            | @BelRicci                | <bricciardi@frba.utn.edu.ar>       |
| **Tavella Sassali, Valentina**  | @ValentinaTavellaSassali | <vtavellasassali@frba.utn.edu.ar>  |
| **Tieti Rey, Milagros**         | @miluuy                  | <mtietirey@frba.utn.edu.ar>        |
| **Vitasse, Ayelen Nahir**       | @ayevitasse              | <avitasse@frba.utn.edu.ar>         |

## TP

### Puertos
- SWAGGER de los servicios: `http://localhost:[PUERTO]/swagger-ui/index.html`
- Puertos:
    - Donaciones: 8080
    - Notificaciones: 8081
    - Incentivos: 8082
    - Logística: 8083
    - Frontend: 8084
    - Autenticación: 8085
    - Keycloak: 8180
    - n8n: 5678
    - Grafana: 3000
    - Adminer: 8090

### Stack tecnológico
- Java con Spring, Thymeleaf, Bucket4J, GraphQL (para logística) y JUnit
- OpenTelemetry
- Grafana
- Keycloak
- MongoDB
- Postgres
- n8n
- RabbitMQ
- Docker
- Servicios externos: Nominatim, Valhalla, Catbox, Twilio, Texbee

### Variable de entorno
- donaciones/.env-docker-local
```env
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-donaciones:5432/ddsi-donaciones
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=Clave123*
SERVICIOS_NOTIFICACIONES_DIRECCION=http://notificaciones:8081
SERVICIOS_INCENTIVOS_DIRECCION=http://incentivos:8082
RABBITMQ_HOST=rabbitmq
RABBITMQ_PORT=5672
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest
RABBITMQ_VHOST=/
RABBITMQ_SSL=false

# Rate limiter
RATE_LIMIT_CAPACITY=100000
RATE_LIMIT_REFILL_TOKENS=100000
RATE_LIMIT_REFILL_PERIOD_SECONDS=60

# HIBERNATE_DDL=create-drop
# HIBERNATE_LOAD_DATA_SQL=always

HIBERNATE_DDL=update
HIBERNATE_LOAD_DATA_SQL=never

# Grafana
TRACING_SAMPLING=1.0
APP_ENV=docker
OTLP_BASE_URL=http://otel-lgtm:4318
OTLP_AUTH_HEADER=
OTLP_METRICS_ENABLED=true

BROKER_ARCHIVO=./data/afinidad-logistica.txt
```

- incentivos/.env-docker-local
```env
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-incentivos:5432/ddsi-incentivos
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=Clave123*
SERVICIOS_NOTIFICACIONES_DIRECCION=http://notificaciones:8081
SERVICIOS_DONACIONES_DIRECCION=http://donaciones:8080/
SERVICIOS_N8N_DIRECCION=http://n8n:5678/webhook/10973e82-bed5-4563-9f2f-b2b37f836b00

# Rate limiter
RATE_LIMIT_CAPACITY=100000
RATE_LIMIT_REFILL_TOKENS=100000
RATE_LIMIT_REFILL_PERIOD_SECONDS=60

# Grafana
TRACING_SAMPLING=1.0
APP_ENV=docker
OTLP_BASE_URL=http://otel-lgtm:4318
OTLP_AUTH_HEADER=
OTLP_METRICS_ENABLED=true

# HIBERNATE_DDL=create-drop
# HIBERNATE_LOAD_DATA_SQL=always

HIBERNATE_DDL=update
HIBERNATE_LOAD_DATA_SQL=never
```

- notificaciones/.env-docker-local
```env
# Mongo
SPRING_MONGODB_URI=mongodb://mongo-notificaciones:27017/ddsi-notificaciones

# Grafana
TRACING_SAMPLING=1.0
APP_ENV=docker
OTLP_BASE_URL=http://otel-lgtm:4318
OTLP_AUTH_HEADER=
OTLP_METRICS_ENABLED=true

# Rate limiter
RATE_LIMIT_CAPACITY=100000
RATE_LIMIT_REFILL_TOKENS=100000
RATE_LIMIT_REFILL_PERIOD_SECONDS=60

# Servicios
MAIL_USER=[COMPLETAR]
MAIL_PASSWORD=[COMPLETAR]

TWILIO_SID=[COMPLETAR]
TWILIO_TOKEN=[COMPLETAR]
TWILIO_WHATSAPP_FROM=[COMPLETAR]
TWILIO_CONTENT_SID=[COMPLETAR]
TWILIO_CONTENT_VARIABLES_COUNT=0

# INFOBIP_API_KEY=[COMPLETAR]
# INFOBIP_BASE_URL=[COMPLETAR]
# INFOBIP_SMS_FROM=DonaTrack

TEXTBEE_API_KEY=[COMPLETAR]
TEXTBEE_DEVICE_ID=[COMPLETAR]
TEXTBEE_BASE_URL=https://api.textbee.dev/api/v1/gateway
```

- logistica/.env-docker-local
```env
LOGISTICA_INSTANCIA_ID=logistica-1

SPRING_MONGODB_URI=mongodb://mongo-logistica:27017/ddsi-logistica
HIBERNATE_DDL=create-drop
RABBITMQ_HOST=rabbitmq
RABBITMQ_PORT=5672
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest
RABBITMQ_VHOST=/
RABBITMQ_SSL=false

# Rate limiter
RATE_LIMIT_CAPACITY=100000
RATE_LIMIT_REFILL_TOKENS=100000
RATE_LIMIT_REFILL_PERIOD_SECONDS=60

# Grafana
TRACING_SAMPLING=1.0
APP_ENV=docker
OTLP_BASE_URL=http://otel-lgtm:4318
OTLP_AUTH_HEADER=
OTLP_METRICS_ENABLED=true
```

- autenticacion/.env-docker-local
```env
FRONTEND_URL=http://localhost:8084
AUTH_URL=http://localhost:8085

KEYCLOAK_CLIENT_ID=donatrack-auth
KEYCLOAK_CLIENT_SECRET=[COMPLETAR]
KEYCLOAK_IDP_HINT=google
KEYCLOAK_PROVEEDORES_PERMITIDOS=
KEYCLOAK_REALM=donatrack
KEYCLOAK_URL_INTERNA=http://keycloak:8080
KEYCLOAK_URL_PUBLICA=http://localhost:8180

# Rate limiter
RATE_LIMIT_CAPACITY=100000
RATE_LIMIT_REFILL_TOKENS=100000
RATE_LIMIT_REFILL_PERIOD_SECONDS=60

# Grafana
TRACING_SAMPLING=1.0
APP_ENV=docker
OTLP_BASE_URL=http://otel-lgtm:4318
OTLP_AUTH_HEADER=
OTLP_METRICS_ENABLED=true
```

- frontend/.env-docker-local
```env
SERVICIOS_DONACIONES_DIRECCION=http://donaciones:8080
SERVICIOS_LOGISTICA_DIRECCION=http://logistica:8083
SERVICIOS_INCENTIVOS_DIRECCION=http://incentivos:8082
AUTH_URL=http://autenticacion:8085
AUTH_URL_BROWSER=http://localhost:8085

# Rate limiter
RATE_LIMIT_CAPACITY=100000
RATE_LIMIT_REFILL_TOKENS=100000
RATE_LIMIT_REFILL_PERIOD_SECONDS=60

# Grafana
TRACING_SAMPLING=1.0
APP_ENV=docker
OTLP_BASE_URL=http://otel-lgtm:4318
OTLP_AUTH_HEADER=
OTLP_METRICS_ENABLED=true
```

### Levantar el TP

1. Ejecutar `docker compose -f docker-compose-local.yml`
2. Ejecutar `./script/cargar_bd.sh`
3. Importar flujo de n8n
4. Importar realm de Keycloak (hay que reconfigurar los secrets de keycloak y el client secret de Google)
5. Crear los usuario en Keycloak de administrador y los de prueba
