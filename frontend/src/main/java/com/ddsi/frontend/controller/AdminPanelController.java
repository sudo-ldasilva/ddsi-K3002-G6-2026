package com.ddsi.frontend.controller;

import com.ddsi.frontend.client.DonacionesApiDTOs;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.AsignacionPendiente;
import com.ddsi.frontend.panel.Modelos.CamionVista;
import com.ddsi.frontend.panel.Modelos.DonacionDeposito;
import com.ddsi.frontend.panel.Modelos.DonanteBusqueda;
import com.ddsi.frontend.panel.Modelos.Opcion;
import com.ddsi.frontend.service.AdminPanelService;
import com.ddsi.frontend.service.CatalogoService;
import com.ddsi.frontend.service.ChoferService;
import com.ddsi.frontend.service.UbicacionesArgentina;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.ddsi.frontend.controller.Respaldo.conRespaldo;
import static com.ddsi.frontend.controller.Respaldo.esDemostracion;

/**
 * Panel de administración.
 * - Registrar donante, ingreso al depósito, depósito, asignaciones, ranking e importar CSV: servicio de donaciones.
 * - Registrar donante también crea el usuario en el servicio de autenticación (rol DONANTE).
 * - Camiones: servicio de logística.
 * Si un servicio no responde se muestran (y modifican en memoria) los datos de ejemplo de {@link DatosPanel}.
 */
@Controller
public class AdminPanelController {

    private static final Logger log = LoggerFactory.getLogger(AdminPanelController.class);

    private static final String DONACIONES = "el servicio de donaciones";

    private final DatosPanel datos;
    private final LogisticaClient logistica;
    private final DonacionesClient donaciones;
    private final AdminPanelService servicio;
    private final CatalogoService catalogo;
    private final ChoferService choferes;
    private final String nombreDeposito;

    public AdminPanelController(DatosPanel datos, LogisticaClient logistica, DonacionesClient donaciones,
                                AdminPanelService servicio, CatalogoService catalogo, ChoferService choferes,
                                @Value("${frontend.deposito.nombre:Depósito Central}") String nombreDeposito) {
        this.datos = datos;
        this.logistica = logistica;
        this.donaciones = donaciones;
        this.servicio = servicio;
        this.catalogo = catalogo;
        this.choferes = choferes;
        this.nombreDeposito = nombreDeposito;
    }

    /** La página principal de la administración es el depósito. */
    @GetMapping({"/admin", "/admin/"})
    public String inicio() {
        return "redirect:/admin/deposito";
    }

    // ---------- Registrar donante (servicio de donaciones + autenticación) ----------

    @GetMapping("/admin/donantes/nuevo")
    public String registrarDonante(Model model) {
        cargarProvincias(model);
        return "admin/registrar-donante";
    }

    @PostMapping("/admin/donantes/nuevo")
    public String procesarDonante(@RequestParam String tipo, @RequestParam(defaultValue = "DNI") String tipoDocumento,
                                  @RequestParam String documento, @RequestParam String nombre,
                                  @RequestParam(required = false) String apellido, @RequestParam(required = false) Integer edad,
                                  @RequestParam(required = false) String genero, @RequestParam String email,
                                  @RequestParam(required = false) String telefono, @RequestParam(required = false) String calle,
                                  @RequestParam(required = false) String altura, @RequestParam(required = false) String provincia,
                                  @RequestParam(required = false) String ciudad,
                                  @RequestParam(required = false) String tipoJuridica,
                                  @RequestParam(required = false) String rubro, Model model) {
        boolean humana = AdminPanelService.HUMANA.equals(tipo);
        if (!humana && !AdminPanelService.JURIDICA.equals(tipo)) {
            return rechazarDonante(model, "El tipo de donante tiene que ser persona humana o persona jurídica.");
        }
        if (humana && (vacio(provincia) || vacio(ciudad))) {
            return rechazarDonante(model, "Elegí la provincia y la ciudad de la persona donante.");
        }
        Long ciudadId = ciudad != null && ciudad.matches("\\d+") ? Long.valueOf(ciudad) : null;
        // POST /donantes/humanos necesita el id de una ciudad cargada en el servicio de donaciones.
        // Sin id, la ciudad salió de la lista de respaldo (servicio caído): se guarda solo en los datos de ejemplo.
        if (humana && ciudadId == null) {
            if (provincia.matches("\\d+")) {
                return rechazarDonante(model, "Elegí una ciudad de la lista.");
            }
            datos.donantes.add(new DonanteBusqueda(datos.siguienteId("D"),
                    (nombre + " " + (apellido == null ? "" : apellido)).trim(), tipoDocumento + " " + documento, tipo));
            model.addAttribute("mensaje", "No pudimos conectarnos con el servicio de donaciones: el donante se guardó solo en los datos de ejemplo.");
            model.addAttribute("mensajeError", true);
            model.addAttribute("registrado", true);
            return "admin/registrar-donante";
        }
        try {
            Optional<String> aviso = servicio.registrarDonante(new AdminPanelService.AltaDonante(tipo, tipoDocumento, documento,
                    nombre, apellido, edad, genero, email, telefono, calle, altura, ciudadId, tipoJuridica, rubro));
            model.addAttribute("mensaje", aviso.orElse("Donante registrado correctamente."));
            aviso.ifPresent(a -> model.addAttribute("mensajeError", true));
            model.addAttribute("registrado", true);
        } catch (RestClientResponseException e) {
            log.warn("El servicio de donaciones rechazó el donante ({}): {}", e.getStatusCode(), e.getResponseBodyAsString());
            model.addAttribute("mensaje", "No pudimos registrar al donante: " + motivoRechazoDonante(e));
            model.addAttribute("mensajeError", true);
            cargarProvincias(model);
        } catch (RestClientException e) {
            // Sin servicio: se guarda en los datos de ejemplo para seguir recorriendo el prototipo
            String nombreCompleto = humana ? nombre + " " + (apellido == null ? "" : apellido) : nombre;
            datos.donantes.add(new DonanteBusqueda(datos.siguienteId("D"), nombreCompleto.trim(), tipoDocumento + " " + documento, tipo));
            model.addAttribute("mensaje", "No pudimos conectarnos con el servicio de donaciones: el donante se guardó solo en los datos de ejemplo.");
            model.addAttribute("mensajeError", true);
            model.addAttribute("registrado", true);
        }
        return "admin/registrar-donante";
    }

    /**
     * Traduce el error de POST /donantes/humanos|juridicos. El ErrorHandler del servicio de donaciones devuelve
     * {"status", "message", "date"} con el nombre de la excepción en "message".
     */
    private static String motivoRechazoDonante(RestClientResponseException e) {
        String cuerpo = e.getResponseBodyAsString();
        if (cuerpo.contains("DonanteYaExistente")) return "ya hay un donante activo con ese email.";
        if (cuerpo.contains("DireccionNoUbicada")) return "no encontramos la dirección en el mapa. Revisá la calle y la altura.";
        if (cuerpo.contains("GeolocalizadorCaido")) return "el servicio de mapas no respondió. Probá de nuevo en unos minutos.";
        if (cuerpo.contains("CiudadNotFound")) return "la ciudad elegida no está cargada en el servicio de donaciones.";
        if (cuerpo.contains("ErrorConexionConIncentivos")) return "el servicio de incentivos no respondió, así que no se guardó el donante. Probá de nuevo cuando esté disponible.";
        if (cuerpo.contains("Unprocessable") || e.getStatusCode().value() == 422) return "faltan datos obligatorios o tienen un formato inválido.";
        if (e.getStatusCode().value() == 409) return "el email o el documento ya están registrados.";
        return "revisá los datos (puede que el email o el documento ya existan).";
    }

    private String rechazarDonante(Model model, String mensaje) {
        model.addAttribute("mensaje", mensaje);
        model.addAttribute("mensajeError", true);
        cargarProvincias(model);
        return "admin/registrar-donante";
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    // ---------- Ingreso al depósito (POST /donaciones) ----------

    @GetMapping("/admin/deposito/registrar-donacion")
    public String registrarDonacion(Model model) {
        List<DonanteBusqueda> donantes = conRespaldo(model, DONACIONES, servicio::donantes, () -> datos.donantes);
        boolean demo = esDemostracion(model);
        if (demo) {
            model.addAttribute("categorias", CatalogoService.opcionesDeEjemplo());
            model.addAttribute("bienes", List.of());
        } else {
            CatalogoService.Catalogo cat = catalogo.cargar();
            model.addAttribute("categorias", cat.opcionesSubcategorias());
            model.addAttribute("bienes", cat.opcionesBienes());
        }
        model.addAttribute("donantes", donantes);
        model.addAttribute("nombreDeposito", nombreDeposito);
        return "admin/registrar-donacion";
    }

    @PostMapping("/admin/deposito/registrar-donacion")
    public String procesarDonacion(@RequestParam(required = false) String donante,
                                   @RequestParam(required = false) String bien, @RequestParam(required = false) String bienTexto,
                                   @RequestParam String categoria, @RequestParam String subcategoria,
                                   @RequestParam int cantidad, @RequestParam(required = false) String unidad,
                                   @RequestParam LocalDate ingreso, @RequestParam(required = false) LocalDate vencimiento,
                                   @RequestParam(defaultValue = "false") boolean usado,
                                   @RequestParam(required = false) String descripcion, Model model) {
        // Todo es obligatorio salvo el vencimiento y "usado" (si no se marca, se asume nuevo); la unidad solo puede ser kg o l.
        String error = vacio(donante) ? "Seleccioná una persona donante antes de registrar el ingreso."
                : unidad == null || !EntidadPanelController.UNIDADES.contains(unidad) ? "La unidad tiene que ser kg. o l."
                  : cantidad < 1 ? "La cantidad tiene que ser mayor a cero."
                    : vacio(descripcion) ? "Completá la descripción del bien."
                      : null;
        if (error != null) {
            model.addAttribute("mensaje", error);
            model.addAttribute("mensajeError", true);
            return registrarDonacion(model);
        }
        if (esUuid(donante) && bien != null && bien.matches("\\d+")) {
            try {
                servicio.registrarIngreso(UUID.fromString(donante), Long.valueOf(bien), cantidad, vencimiento, usado, descripcion);
                model.addAttribute("mensaje", "Ingreso registrado correctamente.");
                model.addAttribute("registrado", true);
            } catch (RestClientException e) {
                log.warn("No se pudo registrar el ingreso: {}", e.getMessage());
                model.addAttribute("mensaje", "No pudimos registrar el ingreso. Revisá los datos e intentá de nuevo.");
                model.addAttribute("mensajeError", true);
                return registrarDonacion(model);
            }
            return "admin/registrar-donacion";
        }
        // Datos de ejemplo
        DonanteBusqueda elegido = datos.donantes.stream().filter(d -> d.id.equals(donante)).findFirst().orElse(null);
        datos.deposito.addFirst(new DonacionDeposito(datos.siguienteId("DEP"), bienTexto == null ? subcategoria : bienTexto,
                categoria + " · " + subcategoria, cantidad + " " + (unidad == null ? "" : unidad),
                elegido == null ? "Donante" : elegido.nombre, DatosPanel.formatear(ingreso), DatosPanel.formatear(vencimiento),
                EstadoDonacionVista.EN_DEPOSITO));
        model.addAttribute("mensaje", "Ingreso registrado correctamente (datos de ejemplo).");
        model.addAttribute("registrado", true);
        return "admin/registrar-donacion";
    }

    // ---------- Depósito ----------

    @GetMapping("/admin/deposito")
    public String deposito(Model model) {
        List<DonacionDeposito> deposito = conRespaldo(model, DONACIONES, servicio::deposito, () -> datos.deposito);
        // El vencimiento lo marca el back automáticamente: acá solo se separan las vencidas en su propio listado.
        model.addAttribute("deposito", deposito.stream().filter(d -> !d.isVencida()).toList());
        model.addAttribute("vencidas", deposito.stream()
                .filter(d -> d.isVencida() && !datos.vencidasEliminadas.contains(d.id)).toList());
        return "admin/deposito";
    }

    /** "Elimina" una donación vencida: deja de mostrarse en la interfaz de administración (no se borra en el back). */
    @PostMapping("/admin/deposito/{id}/eliminar")
    public String eliminarVencida(@PathVariable String id, RedirectAttributes redirect) {
        datos.vencidasEliminadas.add(id);
        redirect.addFlashAttribute("mensaje", "La donación vencida " + id + " se quitó del listado.");
        return "redirect:/admin/deposito";
    }

    // ---------- Asignaciones pendientes (ranking de necesidades + asignación) ----------

    /** Donaciones que están en el depósito sin asignar, con las entidades que propone el algoritmo elegido. */
    @GetMapping("/admin/asignaciones-pendientes")
    public String asignaciones(@RequestParam(required = false) String seleccionada,
                               @RequestParam(required = false) String algoritmo, Model model) {
        List<AsignacionPendiente> asignaciones = conRespaldo(model, DONACIONES, servicio::asignacionesPendientes,
                () -> datos.asignaciones);
        model.addAttribute("asignaciones", asignaciones);
        model.addAttribute("seleccionada", seleccionada);
        model.addAttribute("algoritmos", AsignacionPendiente.ALGORITMOS);
        model.addAttribute("algoritmo", algoritmo != null && AsignacionPendiente.ALGORITMOS.contains(algoritmo)
                ? algoritmo : AsignacionPendiente.ALGORITMOS.getFirst());
        return "admin/asignaciones-pendientes";
    }

    @PostMapping("/admin/asignaciones-pendientes/{id}")
    public String asignar(@PathVariable String id, @RequestParam String entidad,
                          @RequestParam(required = false) String campania,
                          @RequestParam(required = false) String algoritmo, RedirectAttributes redirect) {
        if (algoritmo != null) redirect.addAttribute("algoritmo", algoritmo);
        if (campania != null && !campania.isBlank() && esUuid(id)) {
            try {
                servicio.asignar(UUID.fromString(campania), UUID.fromString(id));
                redirect.addFlashAttribute("mensaje", "Donación asignada a " + entidad + ".");
            } catch (RestClientException e) {
                log.warn("No se pudo asignar la donación: {}", e.getMessage());
                redirect.addFlashAttribute("mensaje", "No pudimos asignar la entidad. Intentá de nuevo.");
                redirect.addFlashAttribute("mensajeError", true);
                redirect.addAttribute("seleccionada", id);
            }
            return "redirect:/admin/asignaciones-pendientes";
        }
        // Datos de ejemplo: la donación deja de estar pendiente (ya no está solo "en depósito").
        datos.asignaciones.removeIf(a -> a.id.equals(id));
        datos.deposito.stream().filter(d -> d.id.equals(id)).forEach(d -> d.estado = EstadoDonacionVista.ASIGNACION_REALIZADA);
        redirect.addFlashAttribute("mensaje", "Donación asignada a " + entidad + " (datos de ejemplo).");
        return "redirect:/admin/asignaciones-pendientes";
    }

    // ---------- Ubicaciones para los formularios (proxy de GET /paises, /provincias/{id}/ciudades) ----------

    /**
     * Ciudades de una provincia para el select dependiente. Si la provincia viene del servicio (id numérico)
     * se devuelven sus ciudades con GET /provincias/{id}/ciudades (con id numérico, que es lo que exige
     * POST /donantes/humanos). Solo si la provincia es de la lista de respaldo (servicio caído) se usan las
     * ciudades de {@link UbicacionesArgentina}, que sirven únicamente para los datos de ejemplo.
     */
    @GetMapping("/admin/ubicaciones/ciudades")
    @ResponseBody
    public List<Map<String, Object>> ciudades(@RequestParam String provincia, @RequestParam(required = false) String nombre) {
        if (provincia.matches("\\d+")) {
            try {
                return donaciones.ciudades(Long.valueOf(provincia)).stream()
                        .map(c -> Map.<String, Object>of("id", String.valueOf(c.id()), "nombre", c.nombre())).toList();
            } catch (RestClientException e) {
                log.warn("No se pudieron consultar las ciudades: {}", e.getMessage());
            }
        }
        return UbicacionesArgentina.ciudades(nombre != null ? nombre : provincia).stream()
                .map(c -> Map.<String, Object>of("id", c, "nombre", c)).toList();
    }

    /**
     * Provincias argentinas del servicio de donaciones (con su id). La lista fija de {@link UbicacionesArgentina}
     * solo se usa si el servicio no responde o no tiene provincias cargadas: sus valores son nombres, no ids,
     * y el servicio de donaciones no los acepta al registrar un donante.
     */
    private void cargarProvincias(Model model) {
        List<Opcion> provincias = List.of();
        try {
            List<DonacionesApiDTOs.Pais> paises = donaciones.paises();
            DonacionesApiDTOs.Pais argentina = paises.stream()
                    .filter(p -> p.nombre() != null && p.nombre().toLowerCase().startsWith("argentin"))
                    .findFirst().orElse(paises.isEmpty() ? null : paises.getFirst());
            if (argentina != null) {
                provincias = donaciones.provincias(argentina.id()).stream()
                        .map(p -> new Opcion(String.valueOf(p.id()), p.nombre(), null)).toList();
            }
        } catch (RestClientException e) {
            log.warn("No se pudieron consultar las provincias: {}", e.getMessage());
        }
        if (provincias.isEmpty()) {
            provincias = UbicacionesArgentina.CIUDADES_POR_PROVINCIA.keySet().stream()
                    .map(p -> new Opcion(p, p, null)).toList();
        }
        model.addAttribute("provincias", provincias);
    }

    private static boolean esUuid(String valor) {
        try {
            UUID.fromString(valor);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    // ---------- Camiones (servicio de logística) ----------

    @GetMapping("/admin/camiones")
    public String camiones(Model model) {
        List<CamionVista> camiones;
        boolean demo = false;
        try {
            camiones = logistica.camiones().stream()
                    .map(c -> new CamionVista(c.patente, c.capacidadCarga, c.capacidadVolumen, c.altura, c.disponible))
                    .toList();
        } catch (RestClientException e) {
            log.warn("No se pudo consultar el servicio de logística: {}", e.getMessage());
            // El camión del chofer está "No disponible" mientras tenga una ruta asignada sin completar.
            String patenteChofer = datos.chofer.patente();
            camiones = datos.camionesDeEjemplo.stream()
                    .map(c -> c.patente.equalsIgnoreCase(patenteChofer)
                            ? new CamionVista(c.patente, c.capacidadCarga, c.capacidadVolumen, c.altura, !choferes.camionOcupado(c.patente))
                            : c)
                    .toList();
            demo = true;
            model.addAttribute("avisoDemostracion", "No pudimos conectarnos con el servicio de logística. Se muestran datos de ejemplo y los cambios no se guardan.");
        }
        List<CamionVista> conNuevo = new ArrayList<>();
        conNuevo.add(null); // formulario de alta
        conNuevo.addAll(camiones);
        model.addAttribute("camiones", camiones);
        model.addAttribute("camionesConNuevo", conNuevo);
        model.addAttribute("disponibles", camiones.stream().filter(c -> c.disponible).count());
        model.addAttribute("datosDeDemostracion", demo);
        return "admin/camiones";
    }

    @PostMapping("/admin/camiones")
    public String agregarCamion(@RequestParam String patente, @RequestParam double capacidadCarga,
                                @RequestParam double capacidadVolumen, @RequestParam double altura,
                                @RequestParam boolean disponible, RedirectAttributes redirect) {
        String normalizada = patente.replace(" ", "").toUpperCase();
        return operarCamion(redirect, "Camión " + normalizada + " agregado correctamente.",
                () -> logistica.agregar(camion(normalizada, capacidadCarga, capacidadVolumen, altura, disponible)));
    }

    @PostMapping("/admin/camiones/{patente}")
    public String editarCamion(@PathVariable String patente, @RequestParam double capacidadCarga,
                               @RequestParam double capacidadVolumen, @RequestParam double altura,
                               @RequestParam boolean disponible, RedirectAttributes redirect) {
        return operarCamion(redirect, "Cambios del camión " + patente + " guardados.",
                () -> logistica.actualizar(patente, camion(patente, capacidadCarga, capacidadVolumen, altura, disponible)));
    }

    @PostMapping("/admin/camiones/{patente}/baja")
    public String bajaCamion(@PathVariable String patente, RedirectAttributes redirect) {
        return operarCamion(redirect, "El camión " + patente + " quedó dado de baja.", () -> logistica.darDeBaja(patente));
    }

    private String operarCamion(RedirectAttributes redirect, String exito, Runnable operacion) {
        try {
            operacion.run();
            redirect.addFlashAttribute("mensaje", exito);
        } catch (RestClientResponseException e) {
            redirect.addFlashAttribute("mensaje", "No pudimos guardar los cambios del camión (error " + e.getStatusCode().value() + "). Intentá de nuevo.");
            redirect.addFlashAttribute("mensajeError", true);
        } catch (RestClientException e) {
            redirect.addFlashAttribute("mensaje", "No pudimos conectarnos con el servicio de logística. Intentá de nuevo en unos minutos.");
            redirect.addFlashAttribute("mensajeError", true);
        }
        return "redirect:/admin/camiones";
    }

    private static Map<String, Object> camion(String patente, double carga, double volumen, double altura, boolean disponible) {
        Map<String, Object> camion = new LinkedHashMap<>();
        camion.put("patente", patente);
        camion.put("capacidadCarga", carga);
        camion.put("capacidadVolumen", volumen);
        camion.put("altura", altura);
        camion.put("disponible", disponible);
        camion.put("activo", true);
        return camion;
    }

    // ---------- Importar CSV (servicio de donaciones) ----------

    @GetMapping("/admin/donantes/importar")
    public String importar() {
        return "admin/importar-donantes";
    }

    @PostMapping("/admin/donantes/importar")
    public String procesarImportacion(@RequestParam("archivo") MultipartFile archivo,
                                      @RequestParam(value = "importId", required = false) UUID importId,
                                      Model model) {
        if (archivo.isEmpty()) {
            model.addAttribute("mensaje", "El archivo está vacío. Elegí un CSV con datos.");
            model.addAttribute("mensajeError", true);
            return "admin/importar-donantes";
        }
        try {
            DonacionesClient.ResultadoCargaCsv resultado = donaciones.cargarDonantesCsv(archivo.getOriginalFilename(), archivo.getBytes(), importId);
            servicio.crearUsuariosDeDonantes(resultado); // usuario en Keycloak por cada donante, como en el alta individual
            model.addAttribute("resultado", resultado);
            model.addAttribute("mensaje", "Importación finalizada: " + resultado.nuevos + " creados, " + resultado.actualizados
                    + " actualizados, " + (resultado.errores == null ? 0 : resultado.errores.size()) + " con error. Usuarios nuevos: "
                    + resultado.usuariosCreados + (resultado.usuariosConError.isEmpty() ? "." : " (" + resultado.usuariosConError.size() + " sin poder crearse)."));
            model.addAttribute("archivo", archivo.getOriginalFilename());
        } catch (RestClientResponseException e) {
            model.addAttribute("mensaje", "No pudimos importar el archivo: " + e.getResponseBodyAsString());
            model.addAttribute("mensajeError", true);
        } catch (RestClientException | IOException e) {
            log.warn("No se pudo importar el CSV: {}", e.getMessage());
            model.addAttribute("mensaje", "No pudimos importar el archivo. Intentá de nuevo en unos minutos.");
            model.addAttribute("mensajeError", true);
        }
        return "admin/importar-donantes";
    }

    /** Avance real de la importación de CSV en curso (lo consulta el frontend mientras sube el archivo). */
    @GetMapping("/admin/donantes/importar/progreso/{importId}")
    @ResponseBody
    public ResponseEntity<DonacionesClient.ProgresoCargaCsv> progresoImportacion(@PathVariable UUID importId) {
        try {
            DonacionesClient.ProgresoCargaCsv avance = donaciones.progresoCargaCsv(importId);
            return avance == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(avance);
        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }
}
