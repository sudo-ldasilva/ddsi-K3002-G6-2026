package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.*;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.IncentivosClient;
import com.ddsi.frontend.client.IncentivosClient.DonanteIncentivos;
import com.ddsi.frontend.client.IncentivosClient.Insignia;
import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.*;
import com.ddsi.frontend.service.CatalogoService.Catalogo;
import com.ddsi.frontend.service.TrasladosService.InfoTraslado;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Datos del panel de la persona donante, armados con los servicios de donaciones, logística e incentivos.
 * Los métodos lanzan RestClientException si un servicio no responde (el controlador muestra datos de ejemplo).
 */
@Service
public class DonantePanelService {

    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale.forLanguageTag("es-AR"));
    private static final List<String> ORDEN_CATEGORIAS = List.of("Colaborador", "Sostenedor", "Transformador");

    private final DonacionesClient donaciones;
    private final IncentivosClient incentivos;
    private final CatalogoService catalogo;
    private final TrasladosService traslados;

    public DonantePanelService(DonacionesClient donaciones, IncentivosClient incentivos,
                               CatalogoService catalogo, TrasladosService traslados) {
        this.donaciones = donaciones;
        this.incentivos = incentivos;
        this.catalogo = catalogo;
        this.traslados = traslados;
    }

    // ---------- Mis donaciones ----------

    /** Donaciones independientes del donante: GET /donaciones/independientes (asignadas y sin asignar). */
    public List<DonacionDonante> misDonaciones(UUID donante) {
        Catalogo cat = catalogo.cargar();
        Map<UUID, String> entidadPorNecesidad = entidadPorNecesidad();
        Map<UUID, InfoTraslado> enViaje = traslados.porDonacion();
        return donaciones.todasLasIndependientes().stream()
                .filter(d -> donante.equals(d.donante()))
                .sorted(Comparator.comparing(DonacionIndependiente::fecha, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(d -> {
                    EstadoDonacionVista estado = estado(d.estadoActual());
                    InfoTraslado t = enViaje.get(d.uuid());
                    String coordinacion = t != null && t.camion() != null ? "Viaja en el camión " + t.camion() + "." : null;
                    if (estado == EstadoDonacionVista.ENTREGADA && d.comprobante() != null && d.comprobante().fechaHora() != null) {
                        coordinacion = "Entrega confirmada el " + DatosPanel.formatear(d.comprobante().fechaHora().toLocalDate()) + ".";
                    }
                    DonacionDonante vista = new DonacionDonante(String.valueOf(d.uuid()), cat.nombreSubcategoria(d.subcategoria()),
                            cat.nombreCategoria(d.subcategoria()), cat.nombreSubcategoria(d.subcategoria()),
                            cat.cantidad(d.cantidadBienes(), d.subcategoria()), DatosPanel.formatear(d.fecha()), estado,
                            d.necesidad() == null ? null : entidadPorNecesidad.get(d.necesidad()), coordinacion,
                            "Donación registrada en el depósito.");
                    vista.historialReal = historialDe(d, estado);
                    return vista;
                })
                .toList();
    }

    /*
     Se muestra el historial de los estados de una donación. Si la respuesta no trae el
     historial, se muestra solo el estado actual con la fecha de ingreso
     */
    private static List<EventoEstado> historialDe(DonacionIndependiente d, EstadoDonacionVista estadoActual) {
        if (d.historial() != null) {
            List<EventoEstado> real = d.historial().stream()
                    .filter(c -> c.estado() != null && c.fechaInicio() != null)
                    .sorted(Comparator.comparing(CambioDeEstado::fechaInicio))
                    .map(c -> new EventoEstado(estado(c.estado()), DatosPanel.formatear(c.fechaInicio().toLocalDate()), null))
                    .toList();
            if (!real.isEmpty()) return real;
        }
        return List.of(new EventoEstado(estadoActual, DatosPanel.formatear(d.fecha()), null));
    }

    // ---------- Seguimiento ----------

    /** Donaciones del donante en traslado, con camión y destino de logística. */
    public List<Traslado> seguimiento(UUID donante) {
        Catalogo cat = catalogo.cargar();
        Map<UUID, InfoTraslado> enViaje = traslados.porDonacion();
        Map<UUID, String> entidadPorNecesidad = entidadPorNecesidad();
        List<Traslado> lista = new ArrayList<>();
        for (DonacionIndependiente d : donaciones.donacionesIndependientes(true)) {
            if (!donante.equals(d.donante()) || estado(d.estadoActual()) != EstadoDonacionVista.EN_TRASLADO) continue;
            InfoTraslado t = enViaje.get(d.uuid());
            Traslado traslado = new Traslado(String.valueOf(d.uuid()), cat.nombreSubcategoria(d.subcategoria()),
                    cat.cantidad(d.cantidadBienes(), d.subcategoria()),
                    t == null || t.camion() == null ? "Sin asignar" : t.camion(), null,
                    t != null && t.destino() != null ? t.destino() : entidadPorNecesidad.getOrDefault(d.necesidad(), "Entidad beneficiaria"),
                    t == null ? null : t.direccion(), null, t == null ? null : t.direccion(), null, null, null,
                    t == null ? null : t.latitud(), t == null ? null : t.longitud());
            if (t != null) {
                traslado.recorridoUrl = t.recorridoUrl();
                traslado.recorrido = t.recorrido();
                traslado.posicionCamion = t.posicionCamion();
            }
            lista.add(traslado);
        }
        return lista;
    }

    // ---------- Incentivos ----------

    /** Vista de incentivos: categoría, misión actual con su progreso e insignias. */
    public record Incentivos(List<Mision> misiones, List<String> categorias, String categoriaActual, Mision misionActual,
                             long completadasEnCategoria, long insigniasObtenidas, boolean mostrarInsignias) {
    }

    /** GET /donantes (incentivos), /donantes/{uuid}/mision, /insignias y /metricas. */
    public Incentivos incentivos(UUID donante) {
        DonanteIncentivos d = incentivos.donante(donante)
                .orElseThrow(() -> new RestClientException("El donante no está registrado en incentivos"));
        IncentivosClient.Categoria categoria = d.categoriaActual();
        List<Insignia> obtenidas = incentivos.insignias(donante);
        int progreso = incentivos.progreso(donante);
        IncentivosClient.Mision enCurso = incentivos.misionActual(donante);

        List<Mision> misiones = new ArrayList<>();
        Set<Long> vistas = new HashSet<>();
        int numero = 1;
        for (Insignia i : obtenidas) {
            if (i.mision() == null || !vistas.add(i.mision().id())) continue;
            misiones.add(vista(numero++, categoria == null ? "" : categoria.nombre(), i.mision(), i.mision().cantidadNecesaria(),
                    "Completada", i.fechaCompletada() == null ? null : capitalizar(MES.format(i.fechaCompletada()))));
        }
        Mision actual = null;
        if (categoria != null && categoria.misionesACompletar() != null) {
            List<IncentivosClient.Mision> lista = categoria.misionesACompletar();
            for (int i = 0; i < lista.size(); i++) {
                IncentivosClient.Mision m = lista.get(i);
                if (!vistas.add(m.id())) continue;
                boolean esActual = i == d.indiceMisionActual() || (enCurso != null && Objects.equals(enCurso.id(), m.id()));
                Mision vista = vista(numero++, categoria.nombre(), m, esActual ? progreso : 0,
                        esActual ? "En curso" : (i < d.indiceMisionActual() ? "Completada" : "Bloqueada"), null);
                if (esActual) actual = vista;
                misiones.add(vista);
            }
        }
        String nombreCategoria = categoria == null ? "Sin categoría" : categoria.nombre();
        List<String> categorias = ORDEN_CATEGORIAS.contains(nombreCategoria) ? ORDEN_CATEGORIAS : cadena(categoria);
        long completadas = misiones.stream().filter(m -> m.categoria.equals(nombreCategoria) && m.isCompletada()).count();
        return new Incentivos(misiones, categorias, nombreCategoria, actual, completadas,
                misiones.stream().filter(Mision::isCompletada).count(), d.mostrarInsignias());
    }

    public void mostrarInsignias(UUID donante, boolean mostrar) {
        incentivos.mostrarInsignias(donante, mostrar);
    }

    // ---------- Perfil ----------

    /** Datos del donante desde el servicio de donaciones (sin datos de demostración). */
    public PerfilDonante perfil(UUID donante, String emailSesion) {
        DonanteDetalle d = donaciones.donante(donante);
        if (d == null) throw new RestClientException("No se encontró el donante");
        String nombre = d.getNombre();
        String documento = d.getDocumentoTexto();
        String direccion = null;
        try {
            if (d.direccion() != null) direccion = texto(donaciones.direccion(d.direccion()));
        } catch (RestClientException ignorada) {
            // se muestra sin dirección
        }
        String telefono = null;
        try {
            for (Contacto c : donaciones.contactos(donante)) {
                if (c == null || c.direccion() == null || c.direccion().isBlank()) continue;
                String tipo = c.tipoContacto() == null ? "" : c.tipoContacto().toUpperCase();
                if ("TELEFONO".equals(tipo) || "WHATSAPP".equals(tipo)) {
                    telefono = c.direccion();
                    break;
                }
            }
        } catch (RestClientException ignorada) {
            // se muestra sin teléfono
        }
        String email = (d.mail() != null && !d.mail().isBlank()) ? d.mail() : emailSesion;
        return new PerfilDonante(nombre, iniciales(nombre), valorODefault(documento), valorODefault(email),
                valorODefault(telefono), valorODefault(direccion), valorODefault(donanteDesde(donante, d.donanteDesde())));
    }

    private static final DateTimeFormatter MES_Y_ANIO =
            DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale.forLanguageTag("es-AR"));

    /**
     * "Donante desde" (por ejemplo "Marzo de 2025"): la fecha de alta que registra donaciones. Los donantes dados de
     * alta antes de que se guardara no la tienen: para ellos se usa la fecha de su primera donación.
     */
    private String donanteDesde(UUID donante, LocalDate fechaAlta) {
        LocalDate desde = fechaAlta;
        if (desde == null) {
            try {
                desde = donaciones.todasLasIndependientes().stream()
                        .filter(di -> donante.equals(di.donante()) && di.fecha() != null)
                        .map(DonacionIndependiente::fecha)
                        .min(Comparator.naturalOrder()).orElse(null);
            } catch (RestClientException ignorada) {
                // queda sin fecha
            }
        }
        if (desde == null) return null;
        String texto = MES_Y_ANIO.format(desde);
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    private static String valorODefault(String valor) {
        return (valor == null || valor.isBlank()) ? "No informado" : valor;
    }

    // ---------- Entidades beneficiarias ----------

    /** GET /entidadesBeneficiarias, sus necesidades y su dirección exacta (calle y altura). */
    public List<EntidadDirectorio> entidades() {
        Catalogo cat = catalogo.cargar();
        List<EntidadDirectorio> lista = new ArrayList<>();
        for (EntidadBeneficiaria e : donaciones.entidadesBeneficiarias()) {
            List<NecesidadResumen> necesidades = new ArrayList<>();
            List<CampaniaResumen> campanias = new ArrayList<>();
            for (CampaniaNecesidad c : donaciones.necesidadesDeEntidad(e.id())) {
                if (c.necesidades() == null) continue;
                List<NecesidadResumen> deCampania = new ArrayList<>();
                c.necesidades().forEach(n -> deCampania.add(new NecesidadResumen(cat.nombreSubcategoria(n.subcategoria()),
                        cat.cantidad(n.cantidadNecesaria(), n.subcategoria()), cat.nombreCategoria(n.subcategoria()))));
                necesidades.addAll(deCampania);
                String situacion = c.situacionExcepcional() == null || c.situacionExcepcional().isBlank()
                        ? null : c.situacionExcepcional().trim();
                String descripcionCampania = c.descripcion() == null || c.descripcion().isBlank() ? null : c.descripcion().trim();
                // Si la entidad no escribió una situación, el panel guarda la descripción como situación:
                // en ese caso no hay una situación aparte y se muestra solo la descripción.
                if (situacion != null && situacion.equals(descripcionCampania)) situacion = null;
                campanias.add(new CampaniaResumen(situacion, descripcionCampania, deCampania));
            }
            String direccion = null;
            try {
                if (e.direccion() != null) direccion = texto(donaciones.direccion(e.direccion()));
            } catch (RestClientException ignorada) {
                // la entidad se muestra igual, sin dirección
            }
            String descripcion = e.telefono() == null ? "" : "Teléfono de contacto: " + e.telefono() + ".";
            lista.add(new EntidadDirectorio(e.id().toString(), e.razonSocial(), iniciales(e.razonSocial()),
                    direccion, descripcion, "Entidad registrada", necesidades, campanias));
        }
        return lista;
    }

    // ---------- Auxiliares ----------

    /** "Calle 123, depto 4B" (sin barrio, zona ni provincia). */
    static String texto(Direccion d) {
        if (d == null || d.callePrincipal() == null || d.callePrincipal().isBlank()) return null;
        StringBuilder texto = new StringBuilder(d.callePrincipal().trim());
        if (d.altura() != null && !d.altura().isBlank()) texto.append(' ').append(d.altura().trim());
        if (d.nroDepartamento() != null && !d.nroDepartamento().isBlank()) texto.append(", depto ").append(d.nroDepartamento().trim());
        return texto.toString();
    }

    /** Necesidad individual -> nombre de la entidad que la pidió. */
    Map<UUID, String> entidadPorNecesidad() {
        Map<UUID, String> resultado = new HashMap<>();
        for (EntidadBeneficiaria e : donaciones.entidadesBeneficiarias()) {
            for (CampaniaNecesidad c : donaciones.necesidadesDeEntidad(e.id())) {
                if (c.necesidades() != null) c.necesidades().forEach(n -> resultado.put(n.uuid(), e.razonSocial()));
            }
        }
        return resultado;
    }

    static EstadoDonacionVista estado(String valor) {
        try {
            return EstadoDonacionVista.valueOf(valor);
        } catch (RuntimeException e) {
            return EstadoDonacionVista.EN_DEPOSITO;
        }
    }

    /** Identificador corto para mostrar (los UUID son muy largos para una tabla). */
    static String corto(UUID uuid) {
        return uuid == null ? "" : uuid.toString().substring(0, 8).toUpperCase();
    }

    static String iniciales(String nombre) {
        StringBuilder ini = new StringBuilder();
        if (nombre != null) for (String p : nombre.trim().split("\\s+")) if (!p.isEmpty() && ini.length() < 2) ini.append(Character.toUpperCase(p.charAt(0)));
        return ini.toString();
    }

    private static Mision vista(int numero, String categoria, IncentivosClient.Mision m, int progreso, String estado, String mes) {
        String nombre = m.nombre() == null ? "Misión" : m.nombre();
        String descripcion = "Llegá a " + m.cantidadNecesaria() + " " + (m.unidadDeMedida() == null ? "" : m.unidadDeMedida()) + ".";
        return new Mision(numero, categoria, nombre, descripcion.replace("  ", " "), Math.min(progreso, m.cantidadNecesaria()),
                m.cantidadNecesaria(), m.unidadDeMedida() == null ? "" : m.unidadDeMedida(), estado, tipo(nombre), nombre, mes);
    }

    private static String tipo(String nombre) {
        String n = nombre.toLowerCase();
        if (n.contains("racha")) return "racha";
        if (n.contains("complet")) return "completitud";
        if (n.contains("exitosa")) return "exitosa";
        return "habil";
    }

    private static List<String> cadena(IncentivosClient.Categoria categoria) {
        List<String> nombres = new ArrayList<>();
        for (IncentivosClient.Categoria c = categoria; c != null && nombres.size() < 6; c = c.categoriaSiguiente()) nombres.add(c.nombre());
        return nombres.isEmpty() ? List.of("Sin categoría") : nombres;
    }

    private static String capitalizar(String texto) {
        return texto.isEmpty() ? texto : Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    static LocalDate hoy() {
        return LocalDate.now();
    }
}