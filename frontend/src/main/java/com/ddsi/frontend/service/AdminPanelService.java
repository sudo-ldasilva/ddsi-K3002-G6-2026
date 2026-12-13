package com.ddsi.frontend.service;

import com.ddsi.frontend.client.AutenticacionClient;
import com.ddsi.frontend.client.DonacionesApiDTOs.*;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.*;
import com.ddsi.frontend.service.CatalogoService.Catalogo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static com.ddsi.frontend.service.DonantePanelService.corto;
import static com.ddsi.frontend.service.DonantePanelService.estado;

/**
 * Datos y acciones del panel de administración (servicios de donaciones y autenticación).
 * Los métodos lanzan RestClientException si un servicio no responde (el controlador muestra datos de ejemplo).
 */
@Service
public class AdminPanelService {

    private static final Logger log = LoggerFactory.getLogger(AdminPanelService.class);

    private final DonacionesClient donaciones;
    private final AutenticacionClient autenticacion;
    private final CatalogoService catalogo;
    private final UsuarioActual usuarioActual;
    private final AlmacenFotos fotos;
    private final DepositosService depositos;

    /** Avance de la etapa "crear usuarios" de cada importación de CSV en curso: {creados, total}. */
    private final Map<UUID, int[]> avanceUsuarios = new ConcurrentHashMap<>();

    public AdminPanelService(DonacionesClient donaciones, AutenticacionClient autenticacion, CatalogoService catalogo,
                             UsuarioActual usuarioActual, AlmacenFotos fotos, DepositosService depositos) {
        this.donaciones = donaciones;
        this.autenticacion = autenticacion;
        this.catalogo = catalogo;
        this.usuarioActual = usuarioActual;
        this.fotos = fotos;
        this.depositos = depositos;
    }

    // ---------- Donantes ----------

    /** GET /donantes para el buscador del ingreso al depósito. */
    public List<DonanteBusqueda> donantes() {
        return donaciones.donantes().stream()
                .map(d -> new DonanteBusqueda(d.uuid().toString(), d.getNombre(), d.getDocumentoTexto(),
                        d.esJuridica() ? "Persona jurídica" : "Persona humana"))
                .toList();
    }

    // ---------- Privacidad y protección de datos ----------

    /** Entidades beneficiarias para la pantalla de privacidad. */
    public List<EntidadBeneficiaria> entidades() {
        return donaciones.entidadesBeneficiarias();
    }

    /** Usuario con acceso al sistema (se listan los choferes, cuyo PII vive solo en autenticación). */
    public record UsuarioVista(String id, String nombre, String email) {
    }

    /** Choferes registrados en autenticación (rol CHOFER). */
    public List<UsuarioVista> choferes() {
        Optional<String> token = usuarioActual.tokenDeAcceso();
        if (token.isEmpty()) return List.of();
        return autenticacion.listarUsuarios(token.get()).stream()
                .filter(u -> "CHOFER".equalsIgnoreCase(u.rol()))
                .map(u -> new UsuarioVista(u.id() == null ? null : u.id().toString(),
                        u.nombre() == null || u.nombre().isBlank() ? u.email() : u.nombre(), u.email()))
                .toList();
    }

    /** Anonimiza al donante y elimina su acceso a Keycloak. */
    public void eliminarDatosDonante(UUID uuid) {
        eliminarAccesoPorReferencia(uuid);
        donaciones.eliminarDatosDonante(uuid);
    }

    /** Anonimiza a la entidad beneficiaria y elimina el acceso vinculado, si existiera. */
    public void eliminarDatosEntidad(UUID uuid) {
        eliminarAccesoPorReferencia(uuid);
        donaciones.eliminarDatosEntidad(uuid);
    }

    /** Elimina físicamente un usuario de Keycloak (por ejemplo, un chofer). */
    public void eliminarDatosUsuario(UUID id) {
        String token = usuarioActual.tokenDeAcceso()
                .orElseThrow(() -> new RestClientException("Volvé a iniciar sesión para eliminar el usuario."));
        autenticacion.eliminarUsuario(id, token);
    }

    private void eliminarAccesoPorReferencia(UUID referencia) {
        usuarioActual.tokenDeAcceso().ifPresent(token -> {
            try {
                autenticacion.eliminarPorReferencia(referencia, token);
            } catch (RestClientResponseException e) {
                log.warn("No se encontró un usuario de Keycloak para la referencia {}: {}", referencia, e.getStatusCode());
            } catch (RestClientException e) {
                log.warn("No se pudo eliminar el acceso de la referencia {} en autenticación: {}", referencia, e.getMessage());
            }
        });
    }

    /** Únicos tipos de donante. */
    public static final String HUMANA = "Persona humana";
    public static final String JURIDICA = "Persona jurídica";
    /** Tipos de persona jurídica que acepta el servicio de donaciones (TipoPersonaJuridica). */
    public static final List<String> TIPOS_JURIDICA = List.of("EMPRESA", "ONG", "INSTITUCION", "GUBERNAMENTAL");

    /** Datos del formulario "Registrar donante". */
    public record AltaDonante(String tipo, String tipoDocumento, String documento, String nombre, String apellido,
                              Integer edad, String genero, String email, String telefono, String calle, String altura,
                              Long ciudad, String tipoJuridica, String rubro) {
        boolean esHumana() {
            return HUMANA.equals(tipo);
        }
    }

    /**
     * Registra al donante: POST /donantes/humanos o /donantes/juridicos, su teléfono como contacto
     * (POST /donantes/{uuid}/contactos) y su usuario en autenticación (rol DONANTE) para que pueda ingresar con Google.
     * Devuelve un aviso si el usuario no se pudo crear (el donante igual queda registrado).
     */
    public Optional<String> registrarDonante(AltaDonante alta) {
        DonanteApi creado;
        String nombre;
        if (alta.esHumana()) {
            nombre = (alta.nombre() + " " + (alta.apellido() == null ? "" : alta.apellido())).trim();
            creado = donaciones.crearPersonaHumana(new PersonaHumanaPedido(alta.email(),
                    new DocumentoPedido(alta.tipoDocumento(), alta.documento()), nombre, alta.edad(), alta.genero(), "Humana",
                    new DireccionPedido(alta.calle(), null, null, alta.altura(), null, alta.ciudad())));
        } else {
            nombre = alta.nombre();
            String tipoJuridica = alta.tipoJuridica() != null && TIPOS_JURIDICA.contains(alta.tipoJuridica()) ? alta.tipoJuridica() : "EMPRESA";
            creado = donaciones.crearPersonaJuridica(new PersonaJuridicaPedido(alta.email(),
                    new DocumentoPedido("CUIT", alta.documento()), nombre, tipoJuridica, "Juridica",
                    alta.rubro() == null || alta.rubro().isBlank() ? "Sin especificar" : alta.rubro(),
                    List.of(new RepresentantePedido(new ContactoPedido(alta.email(), "MAIL")))));
        }
        UUID uuid = creado == null ? null : creado.uuid();
        if (uuid != null && alta.telefono() != null && !alta.telefono().isBlank()) {
            try {
                donaciones.agregarContacto(uuid, new ContactoPedido(alta.telefono(), "TELEFONO"));
            } catch (RestClientException e) {
                log.warn("No se pudo agregar el teléfono del donante: {}", e.getMessage());
            }
        }
        if (uuid == null) return Optional.empty();
        Optional<String> token = usuarioActual.tokenDeAcceso();
        if (token.isEmpty()) {
            return Optional.of("No pudimos crear su usuario para ingresar: volvé a iniciar sesión.");
        }
        try {
            autenticacion.crearUsuario(new AutenticacionClient.UsuarioPedido(alta.email(), nombre, "DONANTE", uuid), token.get());
            return Optional.empty();
        } catch (RestClientException e) {
            log.warn("No se pudo crear el usuario en autenticación: {}", e.getMessage());
            return Optional.of("El donante quedó registrado, pero no pudimos crear su usuario para ingresar con Google.");
        }
    }

    /**
     * Tras importar el CSV de donantes, crea en autenticación (Keycloak) el usuario de cada donante cargado, rol DONANTE.
     * Los que ya tenían usuario (409) se cuentan aparte; cualquier otro fallo se informa sin frenar al resto.
     * Completa los contadores usuariosCreados / usuariosExistentes / usuariosConError del resultado.
     */
    public void crearUsuariosDeDonantes(DonacionesClient.ResultadoCargaCsv resultado) {
        crearUsuariosDeDonantes(resultado, null);
    }

    /** Igual que la anterior, pero informa el avance de esta etapa para la barra de progreso de la importación. */
    public void crearUsuariosDeDonantes(DonacionesClient.ResultadoCargaCsv resultado, UUID importId) {
        List<DonacionesClient.DonanteCargado> donantes = resultado.donantes == null ? List.of() : resultado.donantes;
        if (donantes.isEmpty()) return;
        List<String> errores = new ArrayList<>();
        Optional<String> token = usuarioActual.tokenDeAcceso();
        if (token.isEmpty()) {
            errores.add("No pudimos crear los usuarios de los donantes: volvé a iniciar sesión e importá el archivo de nuevo.");
            resultado.usuariosConError = errores;
            return;
        }
        int[] avance = new int[]{0, donantes.size()};
        if (importId != null) avanceUsuarios.put(importId, avance);
        try {
            for (DonacionesClient.DonanteCargado d : donantes) {
                avance[0]++;
                if (d.id() == null || d.email() == null) continue;
                try {
                    autenticacion.crearUsuario(new AutenticacionClient.UsuarioPedido(d.email(), d.nombre(), "DONANTE", d.id()), token.get());
                    resultado.usuariosCreados++;
                } catch (RestClientResponseException e) {
                    if (e.getStatusCode().value() == 409) {
                        resultado.usuariosExistentes++; // ya tenía usuario
                    } else {
                        log.warn("No se pudo crear el usuario de {} ({}): {}", d.email(), e.getStatusCode(), e.getResponseBodyAsString());
                        errores.add(d.email() + ": no se pudo crear el usuario (" + e.getStatusCode().value() + ")");
                    }
                } catch (RestClientException e) {
                    log.warn("No se pudo crear el usuario de {}: {}", d.email(), e.getMessage());
                    errores.add(d.email() + ": no se pudo crear el usuario (autenticación no responde)");
                }
            }
        } finally {
            if (importId != null) avanceUsuarios.remove(importId);
        }
        resultado.usuariosConError = errores;
    }

    /** Avance de la etapa "crear usuarios" de una importación: {creados, total}, o null si no está en esa etapa. */
    public int[] avanceCreacionUsuarios(UUID importId) {
        int[] avance = avanceUsuarios.get(importId);
        return avance == null ? null : avance.clone();
    }

    // ---------- Ingreso al depósito ----------

    /**
     * Sube a Catbox la foto de un bien del ingreso y devuelve su link (lo que viaja en el campo foto del bien).
     * La foto es opcional: si no se cargó ninguna devuelve null.
     *
     * @throws IllegalArgumentException si la foto no es JPG, PNG o WEBP
     * @throws IOException              si no se pudo leer el archivo o Catbox no devolvió un link
     */
    public String subirFotoBien(MultipartFile foto) throws IOException {
        if (foto == null || foto.isEmpty()) return null;
        return fotos.guardar(foto);
    }

    /** POST /donaciones con la dirección de recepción elegida en el formulario. */
    public void registrarIngreso(UUID donante, List<BienDonadoPedido> bienes, String descripcion, DireccionPedido direccion) {
        donaciones.registrarDonacion(new DonacionPedido(direccion, donante,
                descripcion == null || descripcion.isBlank() ? "Ingreso registrado en el depósito" : descripcion,
                bienes));
    }

    /** Opción "Ingresar otra dirección manualmente…". */
    public DireccionPedido direccionManual(String calle, String altura, String depto, Long ciudad) {
        if (calle == null || calle.isBlank() || altura == null || altura.isBlank() || ciudad == null) {
            throw new IllegalArgumentException("Completá la calle, la altura y la ciudad de la dirección del depósito.");
        }
        return new DireccionPedido(calle.trim(), null, null, altura.trim(),
                depto == null || depto.isBlank() ? null : depto.trim(), ciudad);
    }

    /** Depósito elegido de la lista (GET /direcciones/depositos). */
    public DireccionPedido direccionDeDeposito(String id) {
        return depositos.direccionDe(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el depósito elegido."));
    }

    // ---------- Depósito ----------

    /**
     * Inventario: las donaciones independientes que devuelve el servicio, ya segmentadas por él (GET /donaciones/independientes).
     * Las pendientes de asignar y las ya asignadas se piden por separado (asignadas=false / asignadas=true).
     */
    public List<DonacionDeposito> deposito() {
        Catalogo cat = catalogo.cargar();
        Map<UUID, String> nombres = nombresDonantes();
        Map<Long, Long> subcategoriaDeBien = new HashMap<>();
        cat.bienes().forEach(b -> subcategoriaDeBien.put(b.id(), b.subcategoria()));
        Map<UUID, Donacion> originales = new HashMap<>();
        donaciones.donaciones().forEach(o -> originales.put(o.uuid(), o));

        List<DonacionDeposito> filas = new ArrayList<>();
        for (boolean asignadas : new boolean[]{false, true}) {
            donaciones.donacionesIndependientes(asignadas).stream()
                    .sorted(Comparator.comparing(DonacionIndependiente::fecha, Comparator.nullsLast(Comparator.reverseOrder())))
                    .forEach(d -> {
                        List<BienDonado> bienes = bienesDe(d, originales.get(d.donacion()), subcategoriaDeBien);
                        boolean perecedero = CatalogoService.TIPO_PERECEDERO.equals(tipoDe(cat, d.subcategoria()));
                        filas.add(new DonacionDeposito(d.uuid().toString(), cat.nombreSubcategoria(d.subcategoria()),
                                cat.nombreCategoria(d.subcategoria()) + " · " + cat.nombreSubcategoria(d.subcategoria()),
                                cat.cantidad(cantidadDe(d, bienes), d.subcategoria()),
                                nombres.getOrDefault(d.donante(), "Donante"),
                                DatosPanel.formatear(d.fecha()), perecedero ? vencimientoDe(bienes) : null, perecedero,
                                asignadas, estado(d.estadoActual())));
                    });
        }
        return filas;
    }

    /** Ingresos que el servicio todavía no segmentó (GET /donaciones con fueSegmentada=false), una fila por donación. */
    public List<DonacionSinSegmentar> sinSegmentar() {
        Catalogo cat = catalogo.cargar();
        Map<UUID, String> nombres = nombresDonantes();
        Map<Long, Bien> bienesCatalogo = new HashMap<>();
        cat.bienes().forEach(b -> bienesCatalogo.put(b.id(), b));
        return donaciones.donaciones().stream()
                .filter(d -> !Boolean.TRUE.equals(d.fueSegmentada()))
                .sorted(Comparator.comparing(Donacion::fecha, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(d -> new DonacionSinSegmentar(d.uuid().toString(), nombres.getOrDefault(d.donante(), "Donante"),
                        DatosPanel.formatear(d.fecha()), d.descripcion(),
                        (d.bienes() == null ? List.<BienDonado>of() : d.bienes()).stream().map(b -> {
                            Bien bien = bienesCatalogo.get(b.bien());
                            Long sub = bien == null ? null : bien.subcategoria();
                            String nombre = bien != null && bien.descripcion() != null ? bien.descripcion() : cat.nombreSubcategoria(sub);
                            return nombre + " · " + cat.cantidad(b.cantidad(), sub)
                                    + (b.fechaVencimiento() == null ? "" : " · vence " + DatosPanel.formatear(b.fechaVencimiento()));
                        }).toList()))
                .toList();
    }

    /**
     * POST /donaciones/independientes/{uuid}/estado_vencido.
     * Antes de pedirlo se verifica que la donación esté en el depósito, sea perecedera y ya haya pasado su vencimiento.
     *
     * @throws IllegalArgumentException si la donación no se puede marcar como vencida
     */
    public void marcarVencida(UUID donacionIndependiente) {
        DonacionIndependiente d = donaciones.donacionIndependiente(donacionIndependiente);
        if (d == null) throw new IllegalArgumentException("No se encontró la donación.");
        if (estado(d.estadoActual()) != EstadoDonacionVista.EN_DEPOSITO) {
            throw new IllegalArgumentException("Solo se pueden marcar como vencidas las donaciones que están en el depósito.");
        }
        Catalogo cat = catalogo.cargar();
        if (!CatalogoService.TIPO_PERECEDERO.equals(tipoDe(cat, d.subcategoria()))) {
            throw new IllegalArgumentException("Solo los bienes perecederos pueden vencer.");
        }
        Map<Long, Long> subcategoriaDeBien = new HashMap<>();
        cat.bienes().forEach(b -> subcategoriaDeBien.put(b.id(), b.subcategoria()));
        Donacion origen = donaciones.donaciones().stream().filter(o -> o.uuid().equals(d.donacion())).findFirst().orElse(null);
        LocalDate vencimiento = vencimientoDe(bienesDe(d, origen, subcategoriaDeBien));
        if (!DonacionDeposito.estaPorVencer(true, vencimiento, LocalDate.now())) {
            throw new IllegalArgumentException("La donación todavía no pasó su fecha de vencimiento.");
        }
        donaciones.marcarVencida(donacionIndependiente);
    }

    /**
     * Vencimiento más próximo por donación original y subcategoría. Permite resolver el vencimiento tanto en el
     * depósito como en las donaciones independientes que todavía no fueron asignadas.
     */
    private Map<String, LocalDate> vencimientosPorSubcategoria(Catalogo cat) {
        Map<Long, Long> subcategoriaDeBien = new HashMap<>();
        cat.bienes().forEach(b -> subcategoriaDeBien.put(b.id(), b.subcategoria()));
        Map<String, LocalDate> vencimientos = new HashMap<>();
        for (Donacion d : donaciones.donaciones()) {
            if (d.bienes() == null) continue;
            for (BienDonado b : d.bienes()) {
                if (b.fechaVencimiento() == null) continue;
                vencimientos.merge(d.uuid() + "|" + subcategoriaDeBien.get(b.bien()), b.fechaVencimiento(),
                        (a, c) -> a.isBefore(c) ? a : c);
            }
        }
        return vencimientos;
    }

    // ---------- Asignaciones pendientes ----------

    /**
     * Donaciones sin asignar (GET /donaciones/independientes?asignadas=false) con las campañas sugeridas
     * por los algoritmos de selección (GET /rankingNecesidades/{donación}).
     */
    public List<AsignacionPendiente> asignacionesPendientes() {
        Catalogo cat = catalogo.cargar();
        Map<UUID, EntidadBeneficiaria> entidades = new HashMap<>();
        donaciones.entidadesBeneficiarias().forEach(e -> entidades.put(e.id(), e));
        // Vencimiento y usado/nuevo no vienen en la donación independiente: se toman de los bienes de la donación original
        Map<Long, Long> subcategoriaDeBien = new HashMap<>();
        cat.bienes().forEach(b -> subcategoriaDeBien.put(b.id(), b.subcategoria()));
        Map<UUID, Donacion> originales = new HashMap<>();
        donaciones.donaciones().forEach(o -> originales.put(o.uuid(), o));
        List<AsignacionPendiente> lista = new ArrayList<>();
        for (DonacionIndependiente d : donaciones.donacionesIndependientes(false)) {
            if (estado(d.estadoActual()) != EstadoDonacionVista.EN_DEPOSITO) continue;
            // Cada algoritmo devuelve sus campañas en orden de prioridad. Si coinciden, el servicio
            // devuelve un único ranking "final", que vale para los dos algoritmos.
            Map<String, List<Sugerencia>> sugerencias = new LinkedHashMap<>();
            AsignacionPendiente.ALGORITMOS.forEach(a -> sugerencias.put(a, new ArrayList<>()));
            try {
                for (Ranking r : donaciones.rankingNecesidades(d.uuid())) {
                    if (r.necesidades() == null) continue;
                    List<Sugerencia> ordenadas = new ArrayList<>();
                    for (CampaniaNecesidad c : r.necesidades()) {
                        EntidadBeneficiaria e = entidades.get(c.entidadBeneficiaria());
                        String situacion = c.situacionExcepcional() == null || c.situacionExcepcional().isBlank()
                                ? null : c.situacionExcepcional().trim();
                        String descripcion = c.descripcion() == null || c.descripcion().isBlank() ? null : c.descripcion().trim();
                        // Si la entidad no escribió una situación, el panel guarda la descripción como situación:
                        // en ese caso no hay una situación aparte y se muestra solo la descripción.
                        if (situacion != null && situacion.equals(descripcion)) situacion = null;
                        // Sin motivos: la descripción se muestra aparte, con su rótulo.
                        Sugerencia s = new Sugerencia(e == null ? "Entidad beneficiaria" : e.razonSocial(), List.of());
                        s.campania = c.uuid().toString();
                        s.situacionExcepcional = situacion;
                        s.descripcion = descripcion;
                        ordenadas.add(s);
                    }
                    String algoritmo = algoritmo(r.algoritmo());
                    if (algoritmo == null) AsignacionPendiente.ALGORITMOS.forEach(a -> sugerencias.put(a, ordenadas));
                    else sugerencias.put(algoritmo, ordenadas);
                }
            } catch (RestClientException e) {
                log.warn("No se pudo calcular el ranking de la donación {}: {}", d.uuid(), e.getMessage());
            }
            // Perecederos: fecha de vencimiento. Usables: si están usados o son nuevos. El resto no lleva ninguno de los dos.
            List<BienDonado> bienes = bienesDe(d, originales.get(d.donacion()), subcategoriaDeBien);
            String tipo = tipoDe(cat, d.subcategoria());
            String vencimiento = null;
            String condicion = null;
            if (CatalogoService.TIPO_PERECEDERO.equals(tipo)) {
                String fecha = DatosPanel.formatear(vencimientoDe(bienes));
                vencimiento = fecha != null ? fecha : SIN_DATO;
            } else if (CatalogoService.TIPO_USABLE.equals(tipo)) {
                String estadoDelBien = condicionDe(bienes);
                condicion = estadoDelBien != null ? estadoDelBien : SIN_DATO;
            }
            lista.add(new AsignacionPendiente(d.uuid().toString(), cat.nombreSubcategoria(d.subcategoria()),
                    cat.cantidad(cantidadDe(d, bienes), d.subcategoria()),
                    cat.nombreCategoria(d.subcategoria()) + " · " + cat.nombreSubcategoria(d.subcategoria()),
                    DatosPanel.formatear(d.fecha()), vencimiento, condicion, sugerencias));
        }
        return lista;
    }

    /** Texto cuando el bien lo requiere (perecedero o usable) pero el servicio no devolvió el dato. */
    private static final String SIN_DATO = "No informado";

    /** Tipo de bien ("perecedero", "usable" o "normal") de la categoría a la que pertenece la subcategoría. */
    private static String tipoDe(Catalogo cat, Long subcategoria) {
        Subcategoria s = cat.subcategorias().get(subcategoria);
        Categoria c = s == null ? null : cat.categorias().get(s.categoria());
        return c == null ? CatalogoService.TIPO_NORMAL : Catalogo.tipoDe(c);
    }

    /**
     * Bienes de la donación original que forman parte de esta donación independiente: los de su misma subcategoría.
     * Al segmentar, el servicio deja afuera los perecederos que ya estaban vencidos (se ignoran los que vencían antes
     * de la fecha de creación) y crea una donación independiente por cada fecha de vencimiento. Si quedaran varias
     * fechas el front no puede saber a cuál corresponde esta donación: se toma la más próxima, de modo que el
     * vencimiento y la cantidad que se muestran pertenezcan al mismo grupo de bienes.
     */
    private static List<BienDonado> bienesDe(DonacionIndependiente d, Donacion origen, Map<Long, Long> subcategoriaDeBien) {
        if (origen == null || origen.bienes() == null) return List.of();
        List<BienDonado> deLaSubcategoria = origen.bienes().stream()
                .filter(b -> Objects.equals(subcategoriaDeBien.get(b.bien()), d.subcategoria()))
                .toList();
        List<BienDonado> bienes = deLaSubcategoria.stream()
                .filter(b -> b.fechaVencimiento() == null || d.fecha() == null || !b.fechaVencimiento().isBefore(d.fecha()))
                .toList();
        // Si todos los bienes de la subcategoría ya vencían antes de la fecha de la donación, el filtro los descarta a todos
        // y se perdería el vencimiento (y con él el botón para marcarla vencida): en ese caso se usan todos.
        if (bienes.isEmpty()) bienes = deLaSubcategoria;
        LocalDate proxima = vencimientoDe(bienes);
        return proxima == null ? bienes : bienes.stream().filter(b -> proxima.equals(b.fechaVencimiento())).toList();
    }

    /** Fecha de vencimiento más próxima de los bienes, o null si ninguno vence (no son perecederos). */
    private static LocalDate vencimientoDe(List<BienDonado> bienes) {
        return bienes.stream()
                .map(BienDonado::fechaVencimiento)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }

    /**
     * Cantidad donada, en la unidad de la subcategoría: la suma de la cantidad de sus bienes. La donación independiente
     * solo informa cuántos bienes registrados tiene (cantidadBienes), no cuántos kilos o unidades: una donación de
     * 10 kg es un único bien con cantidad 10. Si no se encontraron los bienes se usa ese conteo, que es lo único disponible.
     */
    private static int cantidadDe(DonacionIndependiente d, List<BienDonado> bienes) {
        return bienes.isEmpty() ? d.cantidadBienes() : bienes.stream().mapToInt(BienDonado::cantidad).sum();
    }

    /**
     * "Usado", "Nuevo" o "Usados y nuevos", o null si ningún bien informa su condición.
     * El servicio agrupa en una misma donación independiente todos los bienes de la subcategoría, sin separarlos por condición.
     */
    private static String condicionDe(List<BienDonado> bienes) {
        boolean usados = bienes.stream().anyMatch(b -> Boolean.TRUE.equals(b.esUsado()));
        boolean nuevos = bienes.stream().anyMatch(b -> Boolean.FALSE.equals(b.esUsado()));
        return usados && nuevos ? "Usados y nuevos" : usados ? "Usado" : nuevos ? "Nuevo" : null;
    }

    /** POST /campaniasNecesidad/{campaña}/asignaciones/{donación} */
    public void asignar(UUID campania, UUID donacion) {
        donaciones.asignar(campania, donacion);
    }

    private Map<UUID, String> nombresDonantes() {
        Map<UUID, String> nombres = new HashMap<>();
        donaciones.donantes().forEach(d -> nombres.put(d.uuid(), d.getNombre()));
        return nombres;
    }

    /** Nombre del algoritmo de {@link AsignacionPendiente#ALGORITMOS} que generó el ranking, o null si es el "final" compartido. */
    private static String algoritmo(String nombre) {
        if (nombre == null) return null;
        String n = nombre.toLowerCase();
        if (n.contains("sem")) return AsignacionPendiente.ALGORITMOS.get(0);
        if (n.contains("subat")) return AsignacionPendiente.ALGORITMOS.get(1);
        return null;
    }
}