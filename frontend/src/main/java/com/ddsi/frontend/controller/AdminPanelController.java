package com.ddsi.frontend.controller;

import com.ddsi.frontend.client.DonacionesApiDTOs.BienDonadoPedido;
import com.ddsi.frontend.client.DonacionesApiDTOs.DireccionPedido;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.AsignacionPendiente;
import com.ddsi.frontend.panel.Modelos.CamionVista;
import com.ddsi.frontend.panel.Modelos.DonacionDeposito;
import com.ddsi.frontend.panel.Modelos.DonacionSinSegmentar;
import com.ddsi.frontend.panel.Modelos.DonanteBusqueda;
import com.ddsi.frontend.service.AdminPanelService;
import com.ddsi.frontend.service.AlmacenFotos;
import com.ddsi.frontend.service.CatalogoService;
import com.ddsi.frontend.service.ChoferService;
import com.ddsi.frontend.service.DepositosService;
import com.ddsi.frontend.service.RegistroUsuariosService;
import com.ddsi.frontend.service.UbicacionesService;
import com.ddsi.frontend.service.UbicacionesService.Ubicacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import java.util.function.Function;

import static com.ddsi.frontend.controller.Respaldo.conRespaldo;
import static com.ddsi.frontend.controller.Respaldo.esDemostracion;

/**
 * Panel de administración.
 * - Registrar usuario (donante, entidad beneficiaria o chofer): servicio de donaciones (el chofer solo consulta los
 *   camiones de logística), más el usuario
 *   con su rol en el servicio de autenticación (Keycloak).
 * - Ingreso al depósito, depósito, asignaciones, ranking e importar CSV: servicio de donaciones.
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
    private final UbicacionesService ubicaciones;
    private final DepositosService depositosService;
    private final RegistroUsuariosService registroUsuarios;

    public AdminPanelController(DatosPanel datos, LogisticaClient logistica, DonacionesClient donaciones,
                                AdminPanelService servicio, CatalogoService catalogo, ChoferService choferes,
                                UbicacionesService ubicaciones, DepositosService depositosService,
                                RegistroUsuariosService registroUsuarios) {
        this.datos = datos;
        this.logistica = logistica;
        this.donaciones = donaciones;
        this.servicio = servicio;
        this.catalogo = catalogo;
        this.choferes = choferes;
        this.ubicaciones = ubicaciones;
        this.depositosService = depositosService;
        this.registroUsuarios = registroUsuarios;
    }

    /** La página principal de la administración es el depósito. */
    @GetMapping({"/admin", "/admin/"})
    public String inicio() {
        return "redirect:/admin/deposito";
    }

    // ---------- Registrar usuario: donante, entidad beneficiaria o chofer ----------

    static final String VISTA_REGISTRO = "admin/registrar-usuario";
    static final String TIPO_DONANTE = "donante";
    static final String TIPO_ENTIDAD = "entidad";
    static final String TIPO_CHOFER = "chofer";
    private static final List<String> TIPOS_USUARIO = List.of(TIPO_DONANTE, TIPO_ENTIDAD, TIPO_CHOFER);

    @GetMapping("/admin/usuarios/nuevo")
    public String registrarUsuario(@RequestParam(required = false) String tipo, Model model) {
        cargarUbicaciones(model);
        return vistaRegistro(model, tipo);
    }

    /** La antigua pestaña "Registrar donante" lleva al formulario de donante de "Registrar usuario". */
    @GetMapping("/admin/donantes/nuevo")
    public String registrarDonante() {
        return "redirect:/admin/usuarios/nuevo?tipo=" + TIPO_DONANTE;
    }

    /**
     * Arma la página de registro con el formulario del tipo elegido visible. Los camiones cargados
     * (opciones del formulario de chofer) se piden siempre, porque el tipo se puede cambiar sin recargar.
     */
    private String vistaRegistro(Model model, String tipo) {
        model.addAttribute("tipoUsuario", tipo != null && TIPOS_USUARIO.contains(tipo) ? tipo : TIPO_DONANTE);
        // Filas de representantes de la entidad (campo -> email): una vacía si no hay nada cargado.
        if (!model.containsAttribute("representantesEntidad")) {
            model.addAttribute("representantesEntidad", List.of(Map.entry(ValidacionRegistro.PREFIJO_REPRESENTANTE + 0, "")));
        }
        model.addAttribute("maxRepresentantes", ValidacionRegistro.MAX_REPRESENTANTES);
        if (!model.containsAttribute("camionesRegistrados")) {
            try {
                model.addAttribute("camionesRegistrados", registroUsuarios.camionesRegistrados());
            } catch (RestClientException e) {
                log.warn("No se pudieron consultar los camiones: {}", e.getMessage());
                model.addAttribute("camionesRegistrados", List.of());
                model.addAttribute("camionesNoDisponibles", true);
            }
        }
        return VISTA_REGISTRO;
    }

    private String registroExitoso(Model model, String tipo, String mensaje, Optional<String> aviso) {
        model.addAttribute("mensaje", aviso.orElse(mensaje));
        aviso.ifPresent(a -> model.addAttribute("mensajeError", true));
        model.addAttribute("registrado", true);
        model.addAttribute("tipoRegistrado", tipo);
        return vistaRegistro(model, tipo);
    }

    /**
     * Vuelve a mostrar el formulario con lo que ya estaba cargado y los errores marcados en cada campo.
     * mensajeGeneral: aviso para un problema que no es de un campo (por ejemplo, un servicio caído); si es null,
     * el aviso indica cuántos campos hay que revisar.
     */
    private String rechazarRegistro(Model model, String tipo, String mensajeGeneral, Map<String, String> errores,
                                    Map<String, String> form) {
        String mensaje = mensajeGeneral != null ? mensajeGeneral
                : errores.size() == 1 ? "Revisá el campo marcado en rojo."
                  : "Revisá los " + errores.size() + " campos marcados en rojo.";
        model.addAttribute("mensaje", mensaje);
        model.addAttribute("mensajeError", true);
        model.addAttribute("form" + Character.toUpperCase(tipo.charAt(0)) + tipo.substring(1), form);
        model.addAttribute("erroresCampo", errores);
        if (TIPO_ENTIDAD.equals(tipo)) {
            List<Map.Entry<String, String>> representantes = ValidacionRegistro.representantes(form);
            if (!representantes.isEmpty()) model.addAttribute("representantesEntidad", representantes);
        }
        cargarUbicaciones(model, form.get("pais"), form.get("provincia"), form.get("ciudad"));
        return vistaRegistro(model, tipo);
    }

    /** Lo enviado por el formulario, sin el token CSRF (es lo que se vuelve a mostrar si hay errores). */
    private static Map<String, String> datosFormulario(Map<String, String> params) {
        Map<String, String> form = new LinkedHashMap<>(params);
        form.remove("_csrf");
        return form;
    }

    private static Map<String, String> errores(String... campoYMensaje) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (int i = 0; i + 1 < campoYMensaje.length; i += 2) errores.put(campoYMensaje[i], campoYMensaje[i + 1]);
        return errores;
    }

    /** Errores de dirección que informa el servicio de donaciones al guardar (los mismos para donante y entidad). */
    private static Map<String, String> erroresDireccion(String cuerpo) {
        if (cuerpo.contains("DireccionNoUbicada")) {
            return errores("calle", "No encontramos esta dirección en el mapa. Revisá la calle y la altura.",
                    "altura", "Revisá la altura.");
        }
        if (cuerpo.contains("CiudadNotFound")) return errores("ciudad", "Esta ciudad no está cargada en el servicio de donaciones.");
        return errores();
    }

    // ---------- Entidad beneficiaria (servicio de donaciones + autenticación) ----------

    @PostMapping("/admin/usuarios/nuevo/entidad")
    public String procesarEntidad(@RequestParam Map<String, String> params, Model model) {
        Map<String, String> form = datosFormulario(params);
        Map<String, String> errores = ValidacionRegistro.entidad(form);
        if (!errores.isEmpty()) return rechazarRegistro(model, TIPO_ENTIDAD, null, errores, form);

        // El teléfono se guarda sin espacios y con el código de país (como +5491125608707).
        String telCompleto = ValidacionRegistro.valor(form, "codigoPais") + ValidacionRegistro.digitosTelefono(form.get("telefono"));
        try {
            Optional<String> aviso = registroUsuarios.registrarEntidad(new RegistroUsuariosService.AltaEntidad(
                    form.get("razonSocial"), form.get("tipoEntidad"), telCompleto, ValidacionRegistro.emailsRepresentantes(form), form.get("calle"),
                    form.get("entreCalle1"), form.get("entreCalle2"), form.get("altura"), form.get("departamento"),
                    Long.valueOf(form.get("ciudad"))));
            return registroExitoso(model, TIPO_ENTIDAD, "Entidad beneficiaria registrada correctamente.", aviso);
        } catch (IllegalStateException e) {
            return rechazarRegistro(model, TIPO_ENTIDAD, e.getMessage(), errores(), form);
        } catch (RestClientResponseException e) {
            log.warn("El servicio de donaciones rechazó la entidad ({}): {}", e.getStatusCode(), e.getResponseBodyAsString());
            String cuerpo = e.getResponseBodyAsString();
            Map<String, String> delServicio = erroresDireccion(cuerpo);
            if (cuerpo.contains("EntidadBeneficiariaYaExiste") || (delServicio.isEmpty() && e.getStatusCode().value() == 409)) {
                delServicio = errores("telefono", "Ya hay una entidad activa con este teléfono.");
            }
            return rechazarRegistro(model, TIPO_ENTIDAD, delServicio.isEmpty() ? "No pudimos registrar la entidad: " + motivoGeneral(e) : null,
                    delServicio, form);
        } catch (RestClientException e) {
            log.warn("No se pudo registrar la entidad: {}", e.getMessage());
            return rechazarRegistro(model, TIPO_ENTIDAD, "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.",
                    errores(), form);
        }
    }

    /** Motivo de un rechazo que no se puede atribuir a un campo del formulario. */
    private static String motivoGeneral(RestClientResponseException e) {
        String cuerpo = e.getResponseBodyAsString();
        if (cuerpo.contains("GeolocalizadorCaido")) return "el servicio de mapas no respondió. Probá de nuevo en unos minutos.";
        if (cuerpo.contains("ErrorConexionConIncentivos")) return "el servicio de incentivos no respondió, así que no se guardó. Probá de nuevo cuando esté disponible.";
        if (cuerpo.contains("Unprocessable") || e.getStatusCode().value() == 422) return "faltan datos obligatorios o tienen un formato inválido.";
        if (e.getStatusCode().value() == 403) return "tu usuario no tiene permiso para hacer esta operación.";
        return "revisá los datos e intentá de nuevo.";
    }

    // ---------- Chofer (servicio de logística + autenticación) ----------

    @PostMapping("/admin/usuarios/nuevo/chofer")
    public String procesarChofer(@RequestParam Map<String, String> params, Model model) {
        Map<String, String> form = datosFormulario(params);
        Map<String, String> errores = ValidacionRegistro.chofer(form);
        if (!errores.isEmpty()) return rechazarRegistro(model, TIPO_CHOFER, null, errores, form);
        String patente = form.get("patente");
        try {
            Optional<String> aviso = registroUsuarios.registrarChofer(
                    new RegistroUsuariosService.AltaChofer(form.get("nombre"), form.get("email"), patente));
            return registroExitoso(model, TIPO_CHOFER, "Chofer registrado con el camión " + patente + ".", aviso);
        } catch (IllegalStateException e) {
            return rechazarRegistro(model, TIPO_CHOFER, e.getMessage(), errores(), form);
        } catch (IllegalArgumentException e) { // el camión no existe o fue dado de baja
            return rechazarRegistro(model, TIPO_CHOFER, null, errores("patente", e.getMessage()), form);
        } catch (RestClientResponseException e) {
            log.warn("No se pudo registrar el chofer ({}): {}", e.getStatusCode(), e.getResponseBodyAsString());
            if (e.getStatusCode().value() == 409) {
                return rechazarRegistro(model, TIPO_CHOFER, null, errores("email", "Ya existe un usuario con este email."), form);
            }
            return rechazarRegistro(model, TIPO_CHOFER, "No pudimos registrar al chofer: " + motivoGeneral(e), errores(), form);
        } catch (RestClientException e) {
            log.warn("No se pudo registrar el chofer: {}", e.getMessage());
            return rechazarRegistro(model, TIPO_CHOFER,
                    "No pudimos registrar al chofer: el servicio de logística o el de autenticación no respondió. Probá de nuevo en unos minutos.",
                    errores(), form);
        }
    }

    // ---------- Donante (servicio de donaciones + autenticación) ----------

    @PostMapping("/admin/usuarios/nuevo/donante")
    public String procesarDonante(@RequestParam Map<String, String> params, Model model) {
        Map<String, String> form = datosFormulario(params);
        Map<String, String> errores = ValidacionRegistro.donante(form);
        if (!errores.isEmpty()) return rechazarRegistro(model, TIPO_DONANTE, null, errores, form);

        String tipo = form.get("tipo");
        boolean humana = AdminPanelService.HUMANA.equals(tipo);
        String tipoDocumento = humana ? form.get("tipoDocumento") : "CUIT";
        String documento = ValidacionRegistro.documentoNormalizado(tipoDocumento, form.get("documento"));
        String telCompleto = ValidacionRegistro.digitosTelefono(form.get("telefono"));
        if (!vacio(form.get("codigoPais"))) telCompleto = form.get("codigoPais").trim() + " " + telCompleto;
        String nombre = ValidacionRegistro.valor(form, "nombre");
        String apellido = humana ? ValidacionRegistro.valor(form, "apellido") : null;
        // POST /donantes/humanos necesita el id de una ciudad del servicio de donaciones (las opciones del
        // formulario vienen de GET /provincias/{id}/ciudades, así que siempre es un id del servicio).
        try {
            Optional<String> aviso = servicio.registrarDonante(new AdminPanelService.AltaDonante(tipo, tipoDocumento, documento,
                    nombre, apellido, humana ? Integer.valueOf(form.get("edad").trim()) : null, humana ? form.get("genero") : null,
                    form.get("email").trim(), telCompleto, humana ? form.get("calle").trim() : null, humana ? form.get("altura").trim() : null,
                    humana ? Long.valueOf(form.get("ciudad")) : null, humana ? null : form.get("tipoJuridica"),
                    humana ? null : form.get("rubro")));
            return registroExitoso(model, TIPO_DONANTE, "Donante registrado correctamente.", aviso);
        } catch (RestClientResponseException e) {
            log.warn("El servicio de donaciones rechazó el donante ({}): {}", e.getStatusCode(), e.getResponseBodyAsString());
            String cuerpo = e.getResponseBodyAsString();
            Map<String, String> delServicio = erroresDireccion(cuerpo);
            if (cuerpo.contains("DonanteYaExistente")) {
                delServicio = errores("email", "Ya hay un donante activo con este email.");
            } else if (delServicio.isEmpty() && e.getStatusCode().value() == 409) {
                delServicio = errores("email", "Puede que este email ya esté registrado.",
                        "documento", "Puede que este documento ya esté registrado.");
            }
            return rechazarRegistro(model, TIPO_DONANTE, delServicio.isEmpty() ? "No pudimos registrar al donante: " + motivoGeneral(e) : null,
                    delServicio, form);
        } catch (RestClientException e) {
            // Sin servicio: se guarda en los datos de ejemplo para seguir recorriendo el prototipo
            String nombreCompleto = humana ? nombre + " " + apellido : nombre;
            datos.donantes.add(new DonanteBusqueda(datos.siguienteId("D"), nombreCompleto.trim(), tipoDocumento + " " + documento, tipo));
            return registroExitoso(model, TIPO_DONANTE, null,
                    Optional.of("No pudimos conectarnos con el servicio de donaciones: el donante se guardó solo en los datos de ejemplo."));
        }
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
            model.addAttribute("tiposCategoria", CatalogoService.tiposDeEjemplo());
            model.addAttribute("bienes", List.of());
        } else {
            CatalogoService.Catalogo cat = catalogo.cargar();
            model.addAttribute("categorias", cat.opcionesSubcategorias());
            model.addAttribute("tiposCategoria", cat.tiposPorCategoria());
            model.addAttribute("bienes", cat.opcionesBienes());
        }
        model.addAttribute("donantes", donantes);
        cargarDepositos(model);
        cargarUbicaciones(model);
        return "admin/registrar-donacion";
    }


    /** Depósitos donde se puede recibir el ingreso (GET /direcciones/depositos del servicio de donaciones). */
    private void cargarDepositos(Model model) {
        try {
            model.addAttribute("depositos", depositosService.listado());
        } catch (RestClientException e) {
            log.warn("No se pudieron cargar los depósitos: {}", e.getMessage());
            model.addAttribute("depositos", List.of());
        }
    }

    /**
     * Un bien de un ingreso al depósito. La unidad no se carga: la define la subcategoría.
     * foto es opcional y es una sola por bien: se sube a Catbox y al servicio viaja solo su link.
     */
    public static class BienIngresoForm {
        private String categoria, subcategoria, bien, bienTexto;
        private Integer cantidad;
        private LocalDate vencimiento;
        private boolean usado;
        private MultipartFile foto;

        public String getCategoria() { return categoria; }
        public void setCategoria(String categoria) { this.categoria = categoria; }
        public String getSubcategoria() { return subcategoria; }
        public void setSubcategoria(String subcategoria) { this.subcategoria = subcategoria; }
        public String getBien() { return bien; }
        public void setBien(String bien) { this.bien = bien; }
        public String getBienTexto() { return bienTexto; }
        public void setBienTexto(String bienTexto) { this.bienTexto = bienTexto; }
        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
        public LocalDate getVencimiento() { return vencimiento; }
        public void setVencimiento(LocalDate vencimiento) { this.vencimiento = vencimiento; }
        public boolean isUsado() { return usado; }
        public void setUsado(boolean usado) { this.usado = usado; }
        public MultipartFile getFoto() { return foto; }
        public void setFoto(MultipartFile foto) { this.foto = foto; }

        boolean tieneFoto() { return foto != null && !foto.isEmpty(); }
    }

    /** Ingreso al depósito: una donación con uno o más bienes (campos bienes[0].bien, bienes[1].bien...). */
    public static class IngresoForm {
        private List<BienIngresoForm> bienes = new ArrayList<>();

        public List<BienIngresoForm> getBienes() { return bienes; }
        public void setBienes(List<BienIngresoForm> bienes) { this.bienes = bienes; }
    }

    @PostMapping("/admin/deposito/registrar-donacion")
    public String procesarDonacion(@RequestParam(required = false) String donante,
                                   @RequestParam(required = false) String deposito,
                                   @RequestParam LocalDate ingreso,
                                   @RequestParam(required = false) String descripcion,
                                   @RequestParam(required = false) String depCalle,
                                   @RequestParam(required = false) String depAltura,
                                   @RequestParam(required = false) Long depCiudad,      // CAMBIO: String -> Long
                                   @RequestParam(required = false) String depDepto,
                                   IngresoForm form, Model model) {
        List<BienIngresoForm> bienes = form.getBienes().stream().filter(b -> b != null).toList();
        boolean real = esUuid(donante) && !bienes.isEmpty()
                && bienes.stream().allMatch(b -> b.getBien() != null && b.getBien().matches("\\d+"));

        // El tipo de cada bien (perecedero, usable o normal) lo define su categoría, no el formulario.
        Map<String, String> tiposCargados;
        try {
            tiposCargados = real ? catalogo.cargar().tiposPorCategoria() : CatalogoService.tiposDeEjemplo();
        } catch (RestClientException e) {
            log.warn("No se pudo cargar el catálogo: {}", e.getMessage());
            model.addAttribute("mensaje", "No pudimos validar los bienes. Intentá de nuevo en unos minutos.");
            model.addAttribute("mensajeError", true);
            return registrarDonacion(model);
        }
        final Map<String, String> tipos = tiposCargados;
        Function<BienIngresoForm, String> tipoDe = b -> tipos.getOrDefault(b.getCategoria(), CatalogoService.TIPO_NORMAL);

        // Todo es obligatorio salvo lo que depende del tipo: el vencimiento solo en perecederos y "usado" solo en usables.
        String error = vacio(donante) ? "Seleccioná una persona donante antes de registrar el ingreso."
                : bienes.isEmpty() ? "Cargá al menos un bien."
                  : bienes.stream().anyMatch(b -> b.getCantidad() == null || b.getCantidad() < 1) ? "La cantidad de cada bien tiene que ser mayor a cero."
                    : bienes.stream().anyMatch(b -> CatalogoService.TIPO_PERECEDERO.equals(tipoDe.apply(b)) && b.getVencimiento() == null) ? "Los bienes perecederos necesitan fecha de vencimiento."
                        : bienes.stream().anyMatch(b -> CatalogoService.TIPO_PERECEDERO.equals(tipoDe.apply(b))
                                && b.getVencimiento() != null
                                && b.getVencimiento().isBefore(LocalDate.now())) ? "No se puede ingresar un bien perecedero vencido."
                          : vacio(descripcion) ? "Completá la descripción de la donación."
                            : bienes.stream().anyMatch(b -> b.tieneFoto() && !fotoValida(b.getFoto())) ? "La foto de cada bien tiene que ser JPG, PNG o WEBP."
                              : null;
        if (error != null) {
            model.addAttribute("mensaje", error);
            model.addAttribute("mensajeError", true);
            return registrarDonacion(model);
        }
        // Se normaliza según el tipo: nada que no corresponda a la categoría viaja al servicio.
        Function<BienIngresoForm, LocalDate> vencimiento = b -> CatalogoService.TIPO_PERECEDERO.equals(tipoDe.apply(b)) ? b.getVencimiento() : null;
        Function<BienIngresoForm, Boolean> usado = b -> CatalogoService.TIPO_USABLE.equals(tipoDe.apply(b)) && b.isUsado();

        if (real) {
            DireccionPedido direccion;
            try {
                if (vacio(deposito)) throw new IllegalArgumentException("Elegí el depósito donde se recibe la donación.");
                direccion = "__manual__".equals(deposito)
                        ? servicio.direccionManual(depCalle, depAltura, depDepto, depCiudad)
                        : servicio.direccionDeDeposito(deposito);
            } catch (IllegalArgumentException e) {
                model.addAttribute("mensaje", e.getMessage());
                model.addAttribute("mensajeError", true);
                return registrarDonacion(model);
            } catch (RestClientException e) {
                log.warn("No se pudo consultar el depósito elegido: {}", e.getMessage());
                model.addAttribute("mensaje", "No pudimos consultar el depósito elegido. Intentá de nuevo en unos minutos.");
                model.addAttribute("mensajeError", true);
                return registrarDonacion(model);
            }

            // Primero se sube la foto de cada bien a Catbox (si tiene); al servicio de donaciones viaja solo el link.
            List<String> linksFotos = new ArrayList<>();
            try {
                for (BienIngresoForm b : bienes) linksFotos.add(servicio.subirFotoBien(b.getFoto()));
            } catch (RestClientException | IOException | IllegalArgumentException e) {
                log.warn("No se pudo subir la foto de un bien del ingreso: {}", e.getMessage());
                model.addAttribute("mensaje", "No pudimos subir la foto del bien. Intentá de nuevo en unos minutos o registrá el ingreso sin foto.");
                model.addAttribute("mensajeError", true);
                return registrarDonacion(model);
            }
            try {
                List<BienDonadoPedido> pedidos = new ArrayList<>();
                for (int i = 0; i < bienes.size(); i++) {
                    BienIngresoForm b = bienes.get(i);
                    pedidos.add(new BienDonadoPedido(b.getCantidad(), Long.valueOf(b.getBien()), vencimiento.apply(b),
                            usado.apply(b), linksFotos.get(i)));
                }
                servicio.registrarIngreso(UUID.fromString(donante), pedidos, descripcion, direccion);   // CAMBIO: + direccion
                model.addAttribute("mensaje", bienes.size() == 1 ? "Ingreso registrado correctamente."
                        : "Ingreso registrado correctamente (" + bienes.size() + " bienes).");
                model.addAttribute("registrado", true);
            } catch (RestClientException e) {
                log.warn("No se pudo registrar el ingreso: {}", e.getMessage());
                model.addAttribute("mensaje", "No pudimos registrar el ingreso. Revisá los datos e intentá de nuevo.");
                model.addAttribute("mensajeError", true);
                return registrarDonacion(model);
            }
            return "admin/registrar-donacion";
        }
        // Datos de ejemplo: una fila de depósito por bien
        DonanteBusqueda elegido = datos.donantes.stream().filter(d -> d.id.equals(donante)).findFirst().orElse(null);
        for (BienIngresoForm b : bienes) {
            datos.deposito.addFirst(new DonacionDeposito(datos.siguienteId("DEP"),
                    vacio(b.getBienTexto()) ? b.getSubcategoria() : b.getBienTexto(),
                    b.getCategoria() + " · " + b.getSubcategoria(), String.valueOf(b.getCantidad()),
                    elegido == null ? "Donante" : elegido.nombre, DatosPanel.formatear(ingreso), vencimiento.apply(b),
                    EstadoDonacionVista.EN_DEPOSITO));
        }
        model.addAttribute("mensaje", "Ingreso registrado correctamente (datos de ejemplo).");
        model.addAttribute("registrado", true);
        return "admin/registrar-donacion";
    }

    /** La foto de un bien tiene que tener un formato que el navegador pueda mostrar (JPG, PNG o WEBP). */
    private static boolean fotoValida(MultipartFile foto) {
        try {
            AlmacenFotos.validar(foto);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // ---------- Depósito ----------

    @GetMapping("/admin/deposito")
    public String deposito(Model model) {
        List<DonacionDeposito> deposito = conRespaldo(model, DONACIONES, servicio::deposito, () -> datos.deposito);
        // Las donaciones ya vienen segmentadas del servicio: acá solo se agrupan en pendientes y asignadas. Las vencidas no se muestran.
        // Ingresos que el servicio todavía no segmentó (no existen aún como donaciones independientes). Sin datos de ejemplo.
        List<DonacionSinSegmentar> sinSegmentar = esDemostracion(model) ? List.of()
                : conRespaldo(model, DONACIONES, servicio::sinSegmentar, List::of);
        model.addAttribute("sinSegmentar", sinSegmentar);
        model.addAttribute("pendientes", deposito.stream().filter(DonacionDeposito::isPendiente).toList());
        model.addAttribute("asignadas", deposito.stream().filter(d -> d.asignada && !d.isVencida()).toList());
        return "admin/deposito";
    }

    /** El administrador marca una donación del depósito como vencida (POST /donaciones/independientes/{id}/estado_vencido). */
    @PostMapping("/admin/deposito/{id}/vencida")
    public String marcarVencida(@PathVariable String id, RedirectAttributes redirect) {
        if (esUuid(id)) {
            try {
                servicio.marcarVencida(UUID.fromString(id));
                redirect.addFlashAttribute("mensaje", "La donación se marcó como vencida y dejó de mostrarse.");
            } catch (IllegalArgumentException e) {
                redirect.addFlashAttribute("mensaje", e.getMessage());
                redirect.addFlashAttribute("mensajeError", true);
            } catch (RestClientException e) {
                log.warn("No se pudo marcar la donación como vencida: {}", e.getMessage());
                redirect.addFlashAttribute("mensaje", "No pudimos marcar la donación como vencida. Intentá de nuevo.");
                redirect.addFlashAttribute("mensajeError", true);
            }
        } else {
            // Datos de ejemplo
            DonacionDeposito demo = datos.deposito.stream().filter(d -> d.id.equals(id)).findFirst().orElse(null);
            if (demo != null && demo.isPuedeMarcarVencida()) {
                demo.estado = EstadoDonacionVista.VENCIDA;
                redirect.addFlashAttribute("mensaje", "La donación se marcó como vencida (datos de ejemplo).");
            } else {
                redirect.addFlashAttribute("mensaje", "Solo se puede marcar como vencida una donación perecedera que ya pasó su vencimiento.");
                redirect.addFlashAttribute("mensajeError", true);
            }
        }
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

    // ---------- Ubicaciones del formulario (GET /paises y /paises/{id}/provincias del servicio de donaciones) ----------

    /**
     * Países y provincias del país elegido de entrada, con los ids del servicio de donaciones. Las ciudades
     * las pide el formulario al elegir la provincia (GET /ubicaciones/provincias/{id}/ciudades).
     * Si el servicio no responde, los selects quedan vacíos y se avisa: no hay una lista propia del frontend.
     */
    private void cargarUbicaciones(Model model) {
        cargarUbicaciones(model, null, null, null);
    }

    /**
     * Igual que {@link #cargarUbicaciones(Model)} pero conservando el país, la provincia y la ciudad ya elegidos
     * (útil al re-renderizar el formulario de donante después de un error de validación).
     */
    private void cargarUbicaciones(Model model, String paisElegido, String provinciaElegida, String ciudadElegida) {
        List<Ubicacion> paises = List.of();
        List<Ubicacion> provincias = List.of();
        List<Ubicacion> ciudades = List.of();
        String paisSeleccionado = null;
        try {
            paises = ubicaciones.paises();
            final List<Ubicacion> paisesCargados = paises;
            Optional<Ubicacion> elegido = paisElegido == null ? Optional.empty()
                    : paisesCargados.stream().filter(p -> p.id().equals(paisElegido)).findFirst();
            if (elegido.isEmpty()) elegido = ubicaciones.paisPorDefecto(paisesCargados);
            if (elegido.isPresent()) {
                paisSeleccionado = elegido.get().id();
                provincias = ubicaciones.provincias(Integer.valueOf(paisSeleccionado));
            }
            if (provinciaElegida != null && provinciaElegida.matches("\\d+")) {
                ciudades = ubicaciones.ciudades(Long.valueOf(provinciaElegida));
            }
        } catch (RestClientException e) {
            log.warn("No se pudieron consultar los países y provincias: {}", e.getMessage());
            model.addAttribute("ubicacionesNoDisponibles", true);
        }
        model.addAttribute("paises", paises);
        model.addAttribute("paisElegido", paisSeleccionado);
        model.addAttribute("provincias", provincias);
        model.addAttribute("ciudades", ciudades);
        model.addAttribute("provinciaElegida", provinciaElegida);
        model.addAttribute("ciudadElegida", ciudadElegida);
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
            servicio.crearUsuariosDeDonantes(resultado, importId); // usuario en Keycloak por cada donante, como en el alta individual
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

    /** Etapas de la importación y qué parte de la barra ocupa cada una (suman 100). */
    private static final int PESO_GUARDADO = 50;

    /**
     * Avance de la importación de CSV en curso, en dos etapas: guardar los donantes (servicio de donaciones) y
     * crear sus usuarios (autenticación). La barra recorre las dos y solo llega a 100% cuando termina la última;
     * los contadores están en donantes/filas del archivo.
     */
    public record AvanceImportacion(String fase, int procesadas, int total, int porcentaje) {
    }

    /** Avance real de la importación de CSV en curso (lo consulta el frontend mientras sube y procesa el archivo). */
    @GetMapping("/admin/donantes/importar/progreso/{importId}")
    @ResponseBody
    public ResponseEntity<AvanceImportacion> progresoImportacion(@PathVariable UUID importId) {
        int[] usuarios = servicio.avanceCreacionUsuarios(importId);
        if (usuarios != null) { // etapa 2: creando los usuarios
            int fraccion = usuarios[1] == 0 ? 0 : (int) ((long) usuarios[0] * (100 - PESO_GUARDADO) / usuarios[1]);
            return ResponseEntity.ok(new AvanceImportacion("USUARIOS", usuarios[0], usuarios[1],
                    Math.min(99, PESO_GUARDADO + fraccion)));
        }
        try {
            DonacionesClient.ProgresoCargaCsv avance = donaciones.progresoCargaCsv(importId);
            // ERROR también es lo que devuelve el servicio cuando todavía no conoce el importId (el panel le sigue
            // pasando el archivo): se informa "sin avance todavía" en vez de 0/0. Si la importación falló de verdad,
            // el POST que la procesa devuelve el error.
            if (avance == null || "ERROR".equals(avance.estado)) return ResponseEntity.noContent().build();
            if ("FINALIZADO".equals(avance.estado)) { // donaciones terminó: sigue la creación de usuarios
                return ResponseEntity.ok(new AvanceImportacion("USUARIOS", 0, 0, PESO_GUARDADO));
            }
            int fraccion = avance.total <= 0 ? 0 : (int) ((long) avance.procesadas * PESO_GUARDADO / avance.total);
            return ResponseEntity.ok(new AvanceImportacion("GUARDADO", avance.procesadas, avance.total,
                    Math.min(PESO_GUARDADO - 1, fraccion)));
        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }
}
