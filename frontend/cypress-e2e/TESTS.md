# Cypress E2E – DonaTrack frontend

## Setup
1. Start the frontend with `./run-frontend-e2e.sh` (Linux/Mac) or `powershell -ExecutionPolicy Bypass -File .\cypress-e2e\run-frontend-e2e.ps1` (Windows). It only sets environment variables (the ones your
   `application.properties` already reads) and the `dev` profile, so `application.properties` is NOT modified.
   Ports 8080, 8082, 8083, 8085 and 8090 must be free (the real services must NOT be running).
2. `npm install` and then `npm run cy:open` (or `npm run cy:run` for headless).

**How it works.** The frontend calls its services from the server, so `cy.intercept` cannot stub them.
`cypress.config.js` starts fake donaciones / incentivos / logistica / autenticacion / Catbox services
(`cypress/mock/servers.js`) when Cypress starts, and the specs control them with `cy.task`
(`mock:reset`, `mock:flag`, `mock:award`, ...). Login uses the dev-only `/dev/ingresar?rol=...` endpoint.
Each test checks both the screen and the requests the frontend sent (`cy.mockRequests()`).

## Test cases

### 1. Admin registers a donor — `01-admin-registrar-donante.cy.js`
| | |
|---|---|
| **What it does** | Logs in as ADMIN, opens *Registrar donante*, fills a human donor (DNI, name, email, phone, address, province, city) and submits. |
| **Expected output** | Message "Donante registrado correctamente.". Requests sent: `POST /donantes/humanos` (name "Ana Pérez", city id 10), `POST /donantes/{uuid}/contactos` (TELEFONO) and `POST /api/admin/usuarios` with role `DONANTE`. |
| **Wrong output** | Donor already exists (409): "No pudimos registrar al donante: ya hay un donante activo con ese email." and no user is created. Missing province/city: the form is not submitted / "Elegí la provincia y la ciudad de la persona donante." and `POST /donantes/humanos` is never sent. |

### 2. Chofer updates a delivery — `02-chofer-actualizar-entrega.cy.js`
| | |
|---|---|
| **What it does** | Logs in as CHOFER (plate AF318QL), starts the route, then for each delivery in order selects "Entregada", attaches a photo and submits. |
| **Expected output** | "Recorrido iniciado. Logística ya fue notificada."; after the 1st delivery "Entrega entregada. Seguí con la próxima."; after the 2nd "Ruta completada.". The photo goes to Catbox, logistics receives its link (`PUT /entregas/{id}/foto`) and then `POST /entregas/{id}/estado/entregada`. |
| **Wrong output** | Logistics fails: "No pudimos actualizar la entrega. Intentá de nuevo." and the route is not completed. Catbox fails: same message and the delivery is never marked as delivered. |

### 3. Donor earns a badge — `03-donante-gana-insignia.cy.js`
| | |
|---|---|
| **What it does** | Logs in as DONANTE, opens *Incentivos* (mission "Donaciones Exitosas" in progress), the incentives service awards the badge, reloads, and opens *Mi perfil*. |
| **Expected output** | Before: mission "En curso", no completed mission. After: mission "Completada", the next mission "Completitud" becomes current, and the badge "Donaciones Exitosas" appears on the profile. |
| **Wrong output** | Donor hides badges: the badge must NOT appear on the profile. Incentives service down: "No pudimos cargar tus incentivos en este momento." |

### 4. Beneficiary entity creates an extraordinary campaign — `04-entidad-campania-extraordinaria.cy.js`
| | |
|---|---|
| **What it does** | Logs in as ENTIDAD_BENEFICIARIA, opens *Mis necesidades*, picks category/subcategory/good, quantity 20, description and situation, type EXTRAORDINARIA, and submits. |
| **Expected output** | "Necesidad registrada correctamente."; the table lists "No perecederos", "20 kg", "Abierta", "Extraordinaria". Request: `POST .../necesidadesExtraordinarias` with `{subcategoria: 5, cantidadNecesaria: 20}`, description "Fideos secos: Familias afectadas por la inundación" and the situation text; no recurrent campaign is created. |
| **Wrong output** | Donations service fails: "No pudimos registrar la necesidad. Intentá de nuevo." and nothing is listed. |

## Assumptions to check
The Thymeleaf templates were not in the files I received, so selectors are based on the controllers:
fields by `name` (the `@RequestParam` names), forms by `action` (`/admin/donantes/nuevo`,
`/chofer/entregas/{id}`, `/entidad/mis-necesidades`, ...) and messages copied from the controllers.
If a template differs (other field name, text, or the "Completada"/"En curso" labels), adjust that one line.
