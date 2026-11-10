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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.ddsi.frontend.service.DonantePanelService.corto;
import static com.ddsi.frontend.service.DonantePanelService.estado;

/**
 * Datos y acciones del panel de administración (servicios de donaciones y autenticación).
 * Los métodos lanzan RestClientException si un servicio no responde (el controlador muestra datos de ejemplo).
 */
@Service
public class AdminPanelService {

    private static final Logger log = LoggerFactory.getLogger(AdminPanelService.class);
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-AR"));

    private final DonacionesClient donaciones;
    private final AutenticacionClient autenticacion;
    private final CatalogoService catalogo;
    private final UsuarioActual usuarioActual;
    private final DireccionPedido deposito;

    public AdminPanelService(DonacionesClient donaciones, AutenticacionClient autenticacion, CatalogoService catalogo,
                             UsuarioActual usuarioActual,
                             @Value("${frontend.deposito.calle}") String calle,
                             @Value("${frontend.deposito.altura}") String altura,
                             @Value("${frontend.deposito.ciudad-id}") Long ciudad) {
        this.donaciones = donaciones;
        this.autenticacion = autenticacion;
        this.catalogo = catalogo;
        this.usuarioActual = usuarioActual;
        this.deposito = new DireccionPedido(calle, null, null, altura, null, ciudad);
    }

    // ---------- Donantes ----------

    /** GET /donantes para el buscador del ingreso al depósito. */
    public List<DonanteBusqueda> donantes() {
        return donaciones.donantes().stream()
                .map(d -> new DonanteBusqueda(d.uuid().toString(), d.getNombre(), d.getDocumentoTexto(),
                        d.esJuridica() ? "Persona jurídica" : "Persona humana"))
                .toList();
    }

    /** Datos del formulario "Registrar donante". */
    public record AltaDonante(String tipo, String tipoDocumento, String documento, String nombre, String apellido,
                              Integer edad, String genero, String email, String telefono, String calle, String altura,
                              Long ciudad, String rubro) {
        boolean esHumana() {
            return "Persona humana".equals(tipo);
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
            String tipoJuridica = "Empresa".equals(alta.tipo()) ? "EMPRESA" : "ONG";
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
            return usuarioActual.isLoginHabilitado()
                    ? Optional.of("No pudimos crear su usuario para ingresar: volvé a iniciar sesión.") : Optional.empty();
        }
        try {
            autenticacion.crearUsuario(new AutenticacionClient.UsuarioPedido(alta.email(), nombre, Set.of("DONANTE"), uuid), token.get());
            return Optional.empty();
        } catch (RestClientException e) {
            log.warn("No se pudo crear el usuario en autenticación: {}", e.getMessage());
            return Optional.of("El donante quedó registrado, pero no pudimos crear su usuario para ingresar con Google.");
        }
    }

    // ---------- Ingreso al depósito ----------

    /** POST /donaciones con un bien. La dirección es la del depósito configurado (frontend.deposito.*). */
    public void registrarIngreso(UUID donante, Long bien, int cantidad, LocalDate vencimiento, boolean usado, String descripcion) {
        donaciones.registrarDonacion(new DonacionPedido(deposito, donante,
                descripcion == null || descripcion.isBlank() ? "Ingreso registrado en el depósito" : descripcion,
                List.of(new BienDonadoPedido(cantidad, bien, vencimiento, usado))));
    }

    // ---------- Depósito ----------

    /** Inventario: todas las donaciones independientes con su donante y vencimiento (GET /donaciones). */
    public List<DonacionDeposito> deposito() {
        Catalogo cat = catalogo.cargar();
        Map<UUID, String> nombres = nombresDonantes();
        Map<Long, Long> subcategoriaDeBien = new HashMap<>();
        cat.bienes().forEach(b -> subcategoriaDeBien.put(b.id(), b.subcategoria()));
        // Vencimiento: el de los bienes de la donación original que corresponden a la misma subcategoría
        Map<String, LocalDate> vencimientos = new HashMap<>();
        for (Donacion d : donaciones.donaciones()) {
            if (d.bienes() == null) continue;
            for (BienDonado b : d.bienes()) {
                if (b.fechaVencimiento() == null) continue;
                vencimientos.merge(d.uuid() + "|" + subcategoriaDeBien.get(b.bien()), b.fechaVencimiento(),
                        (a, c) -> a.isBefore(c) ? a : c);
            }
        }
        return donaciones.todasLasIndependientes().stream()
                .sorted(Comparator.comparing(DonacionIndependiente::fecha, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(d -> new DonacionDeposito(corto(d.uuid()), cat.nombreSubcategoria(d.subcategoria()),
                        cat.nombreCategoria(d.subcategoria()) + " · " + cat.nombreSubcategoria(d.subcategoria()),
                        cat.cantidad(d.cantidadBienes(), d.subcategoria()), nombres.getOrDefault(d.donante(), "Donante"),
                        DatosPanel.formatear(d.fecha()),
                        DatosPanel.formatear(vencimientos.get(d.donacion() + "|" + d.subcategoria())),
                        estado(d.estadoActual())))
                .toList();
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
        List<AsignacionPendiente> lista = new ArrayList<>();
        for (DonacionIndependiente d : donaciones.donacionesIndependientes(false)) {
            if (estado(d.estadoActual()) != EstadoDonacionVista.EN_DEPOSITO) continue;
            List<Sugerencia> sugerencias = new ArrayList<>();
            Set<UUID> vistas = new HashSet<>();
            try {
                for (Ranking r : donaciones.rankingNecesidades(d.uuid())) {
                    if (r.necesidades() == null) continue;
                    for (CampaniaNecesidad c : r.necesidades()) {
                        if (!vistas.add(c.uuid())) continue;
                        EntidadBeneficiaria e = entidades.get(c.entidadBeneficiaria());
                        List<String> motivos = new ArrayList<>();
                        motivos.add("Sugerida por el algoritmo “" + legible(r.algoritmo()) + "”");
                        if (c.descripcion() != null && !c.descripcion().isBlank()) motivos.add(c.descripcion());
                        Sugerencia s = new Sugerencia(e == null ? "Entidad beneficiaria" : e.razonSocial(),
                                e == null || e.tipo() == null ? "Entidad" : e.tipo(), c.tipo() == null ? "" : c.tipo(), null, motivos);
                        s.campania = c.uuid().toString();
                        sugerencias.add(s);
                    }
                }
            } catch (RestClientException e) {
                log.warn("No se pudo calcular el ranking de la donación {}: {}", d.uuid(), e.getMessage());
            }
            lista.add(new AsignacionPendiente(d.uuid().toString(), cat.nombreSubcategoria(d.subcategoria()),
                    cat.cantidad(d.cantidadBienes(), d.subcategoria()),
                    cat.nombreCategoria(d.subcategoria()) + " · " + cat.nombreSubcategoria(d.subcategoria()),
                    DatosPanel.formatear(d.fecha()), null, sugerencias));
        }
        return lista;
    }

    /** POST /campaniasNecesidad/{campaña}/asignaciones/{donación} */
    public void asignar(UUID campania, UUID donacion) {
        donaciones.asignar(campania, donacion);
    }

    // ---------- Ranking de donantes ----------

    /** Ranking mensual: cantidad de donaciones ingresadas por donante en cada mes (GET /donaciones). */
    public Map<String, List<PosicionRanking>> rankingMensual() {
        Map<UUID, DonanteApi> donantes = new HashMap<>();
        donaciones.donantes().forEach(d -> donantes.put(d.uuid(), d));
        Map<YearMonth, Map<UUID, Long>> porMes = donaciones.donaciones().stream()
                .filter(d -> d.fecha() != null && d.donante() != null)
                .collect(Collectors.groupingBy(d -> YearMonth.from(d.fecha()), TreeMap::new,
                        Collectors.groupingBy(Donacion::donante, Collectors.counting())));
        Map<String, List<PosicionRanking>> resultado = new LinkedHashMap<>();
        new ArrayList<>(porMes.keySet()).reversed().forEach(mes -> {
            List<PosicionRanking> posiciones = porMes.get(mes).entrySet().stream()
                    .sorted(Map.Entry.<UUID, Long>comparingByValue().reversed())
                    .map(e -> {
                        DonanteApi d = donantes.get(e.getKey());
                        return new PosicionRanking(d == null ? "Donante" : d.getNombre(),
                                d == null ? "" : d.esJuridica() ? "Persona jurídica" : "Persona humana", e.getValue().intValue());
                    })
                    .toList();
            String nombre = MES.format(mes);
            resultado.put(Character.toUpperCase(nombre.charAt(0)) + nombre.substring(1), posiciones);
        });
        return resultado;
    }

    private Map<UUID, String> nombresDonantes() {
        Map<UUID, String> nombres = new HashMap<>();
        donaciones.donantes().forEach(d -> nombres.put(d.uuid(), d.getNombre()));
        return nombres;
    }

    private static String legible(String algoritmo) {
        if (algoritmo == null) return "selección";
        return algoritmo.replaceAll("([a-z])([A-Z])", "$1 $2").replace("Algoritmo", "").trim();
    }
}
