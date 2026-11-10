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
import com.ddsi.frontend.panel.Modelos.PosicionRanking;
import com.ddsi.frontend.service.AdminPanelService;
import com.ddsi.frontend.service.CatalogoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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

    /** Posición del podio (el diseño muestra 2º, 1º, 3º). */
    public static class Podio {
        public final int posicion;
        public final PosicionRanking entrada;

        Podio(int posicion, PosicionRanking entrada) {
            this.posicion = posicion;
            this.entrada = entrada;
        }
    }

    private static final String DONACIONES = "el servicio de donaciones";

    private final DatosPanel datos;
    private final LogisticaClient logistica;
    private final DonacionesClient donaciones;
    private final AdminPanelService servicio;
    private final CatalogoService catalogo;
    private final String nombreDeposito;

    public AdminPanelController(DatosPanel datos, LogisticaClient logistica, DonacionesClient donaciones,
                                AdminPanelService servicio, CatalogoService catalogo,
                                @Value("${frontend.deposito.nombre:Depósito Central}") String nombreDeposito) {
        this.datos = datos;
        this.logistica = logistica;
        this.donaciones = donaciones;
        this.servicio = servicio;
        this.catalogo = catalogo;
        this.nombreDeposito = nombreDeposito;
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
                                  @RequestParam(required = false) String altura, @RequestParam(required = false) Long ciudad,
                                  @RequestParam(required = false) String rubro, Model model) {
        try {
            Optional<String> aviso = servicio.registrarDonante(new AdminPanelService.AltaDonante(tipo, tipoDocumento, documento,
                    nombre, apellido, edad, genero, email, telefono, calle, altura, ciudad, rubro));
            model.addAttribute("mensaje", aviso.orElse("Donante registrado correctamente."));
            aviso.ifPresent(a -> model.addAttribute("mensajeError", true));
            model.addAttribute("registrado", true);
        } catch (RestClientResponseException e) {
            log.warn("El servicio de donaciones rechazó el donante: {}", e.getResponseBodyAsString());
            model.addAttribute("mensaje", "No pudimos registrar al donante: revisá los datos (puede que el email o el documento ya existan).");
            model.addAttribute("mensajeError", true);
            cargarProvincias(model);
        } catch (RestClientException e) {
            // Sin servicio: se guarda en los datos de ejemplo para seguir recorriendo el prototipo
            String nombreCompleto = "Persona humana".equals(tipo) ? nombre + " " + (apellido == null ? "" : apellido) : nombre;
            datos.donantes.add(new DonanteBusqueda(datos.siguienteId("D"), nombreCompleto.trim(), tipoDocumento + " " + documento, tipo));
            model.addAttribute("mensaje", "No pudimos conectarnos con el servicio de donaciones: el donante se guardó solo en los datos de ejemplo.");
            model.addAttribute("mensajeError", true);
            model.addAttribute("registrado", true);
        }
        return "admin/registrar-donante";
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
        if (donante == null || donante.isBlank()) {
            model.addAttribute("mensaje", "Seleccioná una persona donante antes de registrar el ingreso.");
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
        model.addAttribute("deposito", deposito);
        model.addAttribute("vencidas", deposito.stream().filter(DonacionDeposito::isVencida).count());
        // El servicio de donaciones todavía no expone un endpoint para cambiar el estado a "vencida".
        model.addAttribute("puedeMarcarVencida", esDemostracion(model));
        return "admin/deposito";
    }

    @PostMapping("/admin/deposito/{id}/vencida")
    public String marcarVencida(@PathVariable String id, RedirectAttributes redirect) {
        datos.deposito.stream().filter(d -> d.id.equals(id)).forEach(d -> d.estado = EstadoDonacionVista.VENCIDA);
        redirect.addFlashAttribute("mensaje", "La donación " + id + " quedó marcada como vencida.");
        return "redirect:/admin/deposito";
    }

    // ---------- Asignaciones pendientes (ranking de necesidades + asignación) ----------

    @GetMapping("/admin/asignaciones-pendientes")
    public String asignaciones(@RequestParam(required = false) String seleccionada, Model model) {
        List<AsignacionPendiente> asignaciones = conRespaldo(model, DONACIONES, servicio::asignacionesPendientes,
                () -> datos.asignaciones);
        model.addAttribute("asignaciones", asignaciones);
        model.addAttribute("seleccionada", seleccionada);
        return "admin/asignaciones-pendientes";
    }

    @PostMapping("/admin/asignaciones-pendientes/{id}")
    public String asignar(@PathVariable String id, @RequestParam String entidad,
                          @RequestParam(required = false) String campania, RedirectAttributes redirect) {
        if (campania != null && !campania.isBlank() && esUuid(id)) {
            try {
                servicio.asignar(UUID.fromString(campania), UUID.fromString(id));
                redirect.addFlashAttribute("mensaje", "Entidad asignada a la donación.");
            } catch (RestClientException e) {
                log.warn("No se pudo asignar la donación: {}", e.getMessage());
                redirect.addFlashAttribute("mensaje", "No pudimos asignar la entidad. Intentá de nuevo.");
                redirect.addFlashAttribute("mensajeError", true);
                redirect.addAttribute("seleccionada", id);
            }
            return "redirect:/admin/asignaciones-pendientes";
        }
        for (AsignacionPendiente a : datos.asignaciones) {
            if (a.id.equals(id)) a.entidadAsignada = entidad;
        }
        datos.deposito.stream().filter(d -> d.id.equals(id)).forEach(d -> d.estado = EstadoDonacionVista.ASIGNACION_REALIZADA);
        redirect.addFlashAttribute("mensaje", "Entidad asignada a la donación.");
        redirect.addAttribute("seleccionada", id);
        return "redirect:/admin/asignaciones-pendientes";
    }

    // ---------- Ubicaciones para los formularios (proxy de GET /paises, /provincias/{id}/ciudades) ----------

    @GetMapping("/admin/ubicaciones/provincias/{id}/ciudades")
    @ResponseBody
    public List<Map<String, Object>> ciudades(@PathVariable Long id) {
        try {
            return donaciones.ciudades(id).stream()
                    .map(c -> Map.<String, Object>of("id", c.id(), "nombre", c.nombre())).toList();
        } catch (RestClientException e) {
            return List.of();
        }
    }

    private void cargarProvincias(Model model) {
        try {
            List<DonacionesApiDTOs.Pais> paises = donaciones.paises();
            model.addAttribute("provincias", paises.isEmpty() ? List.of() : donaciones.provincias(paises.getFirst().id()));
        } catch (RestClientException e) {
            model.addAttribute("provincias", List.of());
        }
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
            camiones = datos.camionesDeEjemplo;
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

    // ---------- Ranking de donantes ----------

    @GetMapping("/admin/ranking-donantes")
    public String ranking(@RequestParam(required = false) String mes, Model model) {
        Map<String, List<PosicionRanking>> rankings = conRespaldo(model, DONACIONES, servicio::rankingMensual, () -> datos.rankings);
        if (rankings.isEmpty()) rankings = Map.of("Sin donaciones", List.of());
        String elegido = mes != null && rankings.containsKey(mes) ? mes : rankings.keySet().iterator().next();
        List<PosicionRanking> entradas = rankings.get(elegido);
        List<Podio> podio = new ArrayList<>();
        if (entradas.size() > 1) podio.add(new Podio(2, entradas.get(1)));
        if (!entradas.isEmpty()) podio.add(new Podio(1, entradas.get(0)));
        if (entradas.size() > 2) podio.add(new Podio(3, entradas.get(2)));
        model.addAttribute("meses", rankings.keySet());
        model.addAttribute("mes", elegido);
        model.addAttribute("entradas", entradas);
        model.addAttribute("podio", podio);
        return "admin/ranking-donantes";
    }

    // ---------- Importar CSV (servicio de donaciones) ----------

    @GetMapping("/admin/donantes/importar")
    public String importar() {
        return "admin/importar-donantes";
    }

    @PostMapping("/admin/donantes/importar")
    public String procesarImportacion(@RequestParam("archivo") MultipartFile archivo, Model model) {
        if (archivo.isEmpty()) {
            model.addAttribute("mensaje", "El archivo está vacío. Elegí un CSV con datos.");
            model.addAttribute("mensajeError", true);
            return "admin/importar-donantes";
        }
        try {
            DonacionesClient.ResultadoCargaCsv resultado = donaciones.cargarDonantesCsv(archivo.getOriginalFilename(), archivo.getBytes());
            model.addAttribute("resultado", resultado);
            model.addAttribute("mensaje", "Importación finalizada: " + resultado.nuevos + " creados, " + resultado.actualizados
                    + " actualizados, " + (resultado.errores == null ? 0 : resultado.errores.size()) + " con error.");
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
}
