package com.ddsi.frontend.panel;

import com.ddsi.frontend.panel.Modelos.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import static com.ddsi.frontend.model.EstadoDonacionVista.*;

/**
 * Datos de ejemplo de los paneles, tomados del diseño de Figma, guardados en memoria.
 * Los formularios de los paneles los modifican para que la navegación sea realista,
 * pero se pierden al reiniciar la aplicación.
 * TODO: reemplazar cada sección por llamadas a los servicios cuando expongan estos datos.
 */
@Component
public class DatosPanel {

    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-AR"));

    private final AtomicInteger secuencia = new AtomicInteger(300);

    // ---------- Catálogo de categorías (formularios) ----------

    public static final Map<String, List<String>> CATEGORIAS = new LinkedHashMap<>();

    static {
        CATEGORIAS.put("Alimentos", List.of("No perecederos", "Frescos", "Bebidas"));
        CATEGORIAS.put("Higiene", List.of("Higiene personal", "Limpieza"));
        CATEGORIAS.put("Indumentaria", List.of("Abrigo", "Calzado", "Ropa infantil"));
        CATEGORIAS.put("Mobiliario", List.of("Comedor", "Escolar", "Guardado"));
        CATEGORIAS.put("Bazar", List.of("Vajilla", "Cocina"));
        CATEGORIAS.put("Útiles escolares", List.of("Cuadernos", "Escritura", "Material didáctico"));
    }

    public Map<String, List<String>> getCategorias() {
        return CATEGORIAS;
    }

    // ---------- Notificaciones ----------

    public final List<Notificacion> notificacionesEntidad = new CopyOnWriteArrayList<>(List.of(
            new Notificacion(7, "assignment", "Asignación realizada", "Recibirás 12 kg de fideos. Estado actual: Asignación realizada.", "Hace 9 minutos", false),
            new Notificacion(8, "receipt", "Donación entregada", "Confirmaste 40 kg de frutas y verduras. Estado actual: Entregada.", "Ayer", true)));

    // ---------- Entidad beneficiaria ----------

    /** Perfil fijo de la entidad de demostración. TODO: tomarlo del servicio de donaciones. */
    public final PerfilEntidad perfilEntidad = new PerfilEntidad("Comedor Los Pibes de Lugano", "LP",
            "Prepara almuerzos y meriendas para 84 familias, de lunes a sábado.",
            "30-71523648-9", "Av. Riestra 6120", "11 4602 3381", "contacto@lospibesdelugano.org",
            "Graciela Méndez", "Agosto de 2023");

    public final List<NecesidadEntidad> necesidades = new CopyOnWriteArrayList<>(List.of(
            new NecesidadEntidad("NEC-208", "Fideos secos", "Alimentos", "No perecederos", "18 kg", "Abierta", "Paquetes cerrados de 500 g o 1 kg para preparar los almuerzos de la semana."),
            new NecesidadEntidad("NEC-203", "Aceite de girasol", "Alimentos", "No perecederos", "12 l", "Parcialmente cubierta", "Botellas de 900 ml o 1,5 l. Ya recibimos 5 de los 12 litros solicitados."),
            new NecesidadEntidad("NEC-197", "Arroz largo fino", "Alimentos", "No perecederos", "25 kg", "Abierta", "Paquetes cerrados de 1 kg."),
            new NecesidadEntidad("NEC-184", "Leche larga vida", "Alimentos", "Bebidas", "24 l", "Cubierta", "Cajas de un litro para desayunos y meriendas."),
            new NecesidadEntidad("NEC-172", "Lavandina", "Higiene", "Limpieza", "8 l", "Abierta", "Botellas cerradas, de uno o dos litros.")));

    {
        // Ejemplos de necesidades recurrentes (el resto son extraordinarias)
        necesidades.get(0).periodo = "SEMANAL";
        necesidades.get(3).periodo = "MENSUAL";
    }

    public final List<DonacionEntidad> donacionesEntidad = List.of(
            new DonacionEntidad("DON-1081", "Fideos secos", "Alimentos · No perecederos", "12 kg", "Martina Suárez", "22 jun 2025", ASIGNACION_REALIZADA, null, null),
            new DonacionEntidad("DON-1075", "Aceite de girasol", "Alimentos · No perecederos", "7 l", "Distribuidora El Molino", "20 jun 2025", EN_TRASLADO, "AF 318 QL", null),
            new DonacionEntidad("DON-1064", "Frutas y verduras", "Alimentos · Frescos", "8 kg", "Mercado Sur SRL", "18 jun 2025", ENTREGADA, "AE 905 MN", "18 de junio de 2025, 10:47"),
            new DonacionEntidad("DON-1058", "Platos hondos", "Bazar · Vajilla", "24 kg", "Lucía Fernández", "17 jun 2025", ENTREGADA, "AA 742 XK", "17 de junio de 2025, 14:12"),
            new DonacionEntidad("DON-1049", "Arroz largo fino", "Alimentos · No perecederos", "15 kg", "Cooperativa La Esquina", "16 jun 2025", ENTREGADA, "AF 318 QL", "16 de junio de 2025, 12:36"),
            new DonacionEntidad("DON-1041", "Lavandina", "Higiene · Limpieza", "6 l", "Mariano Rossi", "24 jun 2025", LISTA_PARA_ENTREGAR, null, null),
            new DonacionEntidad("DON-1036", "Leche larga vida", "Alimentos · Bebidas", "18 l", "Fundación Compartir", "21 jun 2025", EN_TRASLADO, "AC 611 TZ", null));

    public final List<Traslado> trasladosEntidad = List.of(
            new Traslado("DON-1075", "Aceite de girasol", "7 l", "AF 318 QL", null, null, null, "Distribuidora El Molino", "Av. Montes de Oca y Suárez", 6, null, "11:20", -34.6518, -58.3927),
            new Traslado("DON-1036", "Leche larga vida", "18 l", "AC 611 TZ", null, null, null, "Fundación Compartir", "Av. Caseros y Entre Ríos", 14, null, "12:05", -34.6267, -58.4115));

    // ---------- Administración ----------

    public final List<DonanteBusqueda> donantes = new CopyOnWriteArrayList<>(List.of(
            new DonanteBusqueda("1", "Martina Suárez", "DNI 31.284.691", "Persona humana"),
            new DonanteBusqueda("2", "Distribuidora El Molino", "CUIT 30-71284936-2", "Persona jurídica"),
            new DonanteBusqueda("3", "Mariano Rossi", "DNI 27.945.118", "Persona humana"),
            new DonanteBusqueda("4", "Fundación Compartir", "CUIT 30-68951247-1", "Persona jurídica"),
            new DonanteBusqueda("5", "Lucía Fernández", "DNI 34.110.582", "Persona humana")));

    public final List<DonacionDeposito> deposito = new CopyOnWriteArrayList<>(List.of(
            // Donaciones de la ruta del chofer de demostración (ver rutaChofer)
            new DonacionDeposito("DEP-2861", "Leche larga vida", "Alimentos · Bebidas", "18 l", "Fundación Compartir", "20 jun 2025", "30 oct 2025", LISTA_PARA_ENTREGAR),
            new DonacionDeposito("DEP-2858", "Arroz largo fino", "Alimentos · No perecederos", "20 kg", "Cooperativa La Esquina", "19 jun 2025", "2 abr 2026", LISTA_PARA_ENTREGAR),
            new DonacionDeposito("DEP-2855", "Camperas para adultos", "Indumentaria · Abrigo", "10 kg", "Lucía Fernández", "19 jun 2025", null, LISTA_PARA_ENTREGAR),
            new DonacionDeposito("DEP-2852", "Fideos secos", "Alimentos · No perecederos", "15 kg", "Martina Suárez", "18 jun 2025", "20 mar 2026", LISTA_PARA_ENTREGAR),
            new DonacionDeposito("DEP-2841", "Fideos secos", "Alimentos · No perecederos", "12 kg", "Martina Suárez", "18 jun 2025", "14 mar 2026", EN_DEPOSITO),
            new DonacionDeposito("DEP-2836", "Leche larga vida", "Alimentos · Bebidas", "18 l", "Fundación Compartir", "17 jun 2025", "28 sep 2025", ASIGNACION_REALIZADA),
            new DonacionDeposito("DEP-2819", "Arroz largo fino", "Alimentos · No perecederos", "15 kg", "Cooperativa La Esquina", "10 jun 2025", "8 jun 2025", VENCIDA),
            new DonacionDeposito("DEP-2808", "Camperas para adultos", "Indumentaria · Abrigo", "14 kg", "Lucía Fernández", "6 jun 2025", null, EN_DEPOSITO),
            new DonacionDeposito("DEP-2797", "Aceite de girasol", "Alimentos · No perecederos", "7 l", "Distribuidora El Molino", "2 jun 2025", "1 jun 2025", VENCIDA),
            new DonacionDeposito("DEP-2782", "Cuadernos rayados", "Útiles escolares · Cuadernos", "9 kg", "Papelera del Sur", "27 may 2025", null, EN_DEPOSITO),
            new DonacionDeposito("DEP-2764", "Lavandina", "Higiene · Limpieza", "8 l", "Mariano Rossi", "21 may 2025", "30 jul 2025", EN_DEPOSITO)));

    /** Donaciones vencidas que la administración quitó de su listado (solo se dejan de mostrar). */
    public final java.util.Set<String> vencidasEliminadas = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** Donaciones en el depósito sin asignar, con las entidades que sugiere cada algoritmo (en orden de prioridad). */
    public final List<AsignacionPendiente> asignaciones = new CopyOnWriteArrayList<>(List.of(
            new AsignacionPendiente("DEP-2841", "Fideos secos", "12 kg", "Alimentos · No perecederos", "18 jun 2025", "14 mar 2026", porAlgoritmo(
                    List.of(new Sugerencia("Comedor Los Pibes de Lugano", List.of("Necesidad abierta por 18 kg de fideos secos")),
                            new Sugerencia("Merendero Rayito de Sol", List.of("Necesidad abierta de alimentos no perecederos")),
                            new Sugerencia("Centro Comunitario El Ceibo", List.of("Categoría compatible: alimentos"))),
                    List.of(new Sugerencia("Merendero Rayito de Sol", List.of("Recibió menos donaciones en los últimos meses")),
                            new Sugerencia("Centro Comunitario El Ceibo", List.of("Sin entregas de alimentos este mes")),
                            new Sugerencia("Comedor Los Pibes de Lugano", List.of("Necesidad abierta por 18 kg de fideos secos"))))),
            new AsignacionPendiente("DEP-2808", "Camperas para adultos", "14 kg", "Indumentaria · Abrigo", "6 jun 2025", null, porAlgoritmo(
                    List.of(new Sugerencia("Asociación Puertas Abiertas", List.of("Necesidad abierta de camperas para adultos")),
                            new Sugerencia("Hogar San José", List.of("Necesidad de abrigo compatible"))),
                    List.of(new Sugerencia("Hogar San José", List.of("Recibió menos donaciones en los últimos meses")),
                            new Sugerencia("Asociación Puertas Abiertas", List.of("Necesidad abierta de camperas para adultos"))))),
            new AsignacionPendiente("DEP-2782", "Cuadernos rayados", "9 kg", "Útiles escolares · Cuadernos", "27 may 2025", null, porAlgoritmo(
                    List.of(new Sugerencia("Escuela Primaria N.º 17", List.of("Necesidad exacta de cuadernos rayados")),
                            new Sugerencia("Casa del Niño Esperanza", List.of("Necesidad de útiles escolares"))),
                    List.of(new Sugerencia("Casa del Niño Esperanza", List.of("No recibió útiles escolares este año")),
                            new Sugerencia("Escuela Primaria N.º 17", List.of("Necesidad exacta de cuadernos rayados"))))),
            new AsignacionPendiente("DEP-2764", "Lavandina", "8 l", "Higiene · Limpieza", "21 may 2025", "30 jul 2025", porAlgoritmo(
                    List.of(new Sugerencia("Hogar San José", List.of("Necesidad de productos de limpieza activa")),
                            new Sugerencia("Club Social Estrella del Oeste", List.of("Categoría compatible: higiene"))),
                    List.of(new Sugerencia("Club Social Estrella del Oeste", List.of("Recibió menos donaciones en los últimos meses")),
                            new Sugerencia("Hogar San José", List.of("Necesidad de productos de limpieza activa")))))));

    private static Map<String, List<Sugerencia>> porAlgoritmo(List<Sugerencia> semantica, List<Sugerencia> subatendidos) {
        Map<String, List<Sugerencia>> mapa = new LinkedHashMap<>();
        mapa.put(AsignacionPendiente.ALGORITMOS.get(0), semantica);
        mapa.put(AsignacionPendiente.ALGORITMOS.get(1), subatendidos);
        return mapa;
    }

    public final Map<String, List<PosicionRanking>> rankings = new LinkedHashMap<>();

    {
        rankings.put("Junio 2025", List.of(
                new PosicionRanking("Martina Suárez", "Persona humana", 17), new PosicionRanking("Distribuidora El Molino", "Persona jurídica", 14),
                new PosicionRanking("Fundación Compartir", "Persona jurídica", 11), new PosicionRanking("Lucía Fernández", "Persona humana", 9),
                new PosicionRanking("Cooperativa La Esquina", "Persona jurídica", 8), new PosicionRanking("Mariano Rossi", "Persona humana", 6),
                new PosicionRanking("Papelera del Sur", "Persona jurídica", 5), new PosicionRanking("Mercado Sur SRL", "Persona jurídica", 4)));
        rankings.put("Mayo 2025", List.of(
                new PosicionRanking("Fundación Compartir", "Persona jurídica", 19), new PosicionRanking("Martina Suárez", "Persona humana", 13),
                new PosicionRanking("Mercado Sur SRL", "Persona jurídica", 12), new PosicionRanking("Distribuidora El Molino", "Persona jurídica", 10),
                new PosicionRanking("Paula Benítez", "Persona humana", 7), new PosicionRanking("Cooperativa La Esquina", "Persona jurídica", 6),
                new PosicionRanking("Lucía Fernández", "Persona humana", 5), new PosicionRanking("Papelera del Sur", "Persona jurídica", 3)));
        rankings.put("Abril 2025", List.of(
                new PosicionRanking("Mercado Sur SRL", "Persona jurídica", 16), new PosicionRanking("Cooperativa La Esquina", "Persona jurídica", 15),
                new PosicionRanking("Martina Suárez", "Persona humana", 10), new PosicionRanking("Fundación Compartir", "Persona jurídica", 9),
                new PosicionRanking("Mariano Rossi", "Persona humana", 8), new PosicionRanking("Distribuidora El Molino", "Persona jurídica", 5),
                new PosicionRanking("Paula Benítez", "Persona humana", 4), new PosicionRanking("Lucía Fernández", "Persona humana", 2)));
    }

    /** Respaldo de la flota si el servicio de logística no responde. */
    public final List<CamionVista> camionesDeEjemplo = List.of(
            new CamionVista("AF318QL", 1800, 12, 2.6, false),
            new CamionVista("AA742XK", 2200, 14, 2.7, true),
            new CamionVista("AE905MN", 1500, 10, 2.5, false),
            new CamionVista("AC611TZ", 1700, 11, 2.6, true),
            new CamionVista("AB593RS", 3500, 20, 3.0, true));

    // ---------- Chofer ----------

    /** Chofer de demostración y el camión que tiene asignado. TODO: tomarlo del servicio cuando exista. */
    public final Chofer chofer = new Chofer("Jorge Benítez", "JB", "DNI 28.415.903", "11 5823 4470",
            "jorge.benitez@donatrack.org", "Profesional C1 · vence 3 mar 2027", "AF318QL");

    /** Ruta asignada al camión del chofer (null si no tiene ninguna). */
    public volatile RutaChofer rutaChofer = new RutaChofer("RUTA-0412", LocalDate.now(), "AF318QL", List.of(
            new EntregaRuta("ENT-1201", "Comedor Los Pibes de Lugano", "Av. Riestra 6120",
                    List.of("DEP-2852", "DEP-2858"), List.of("Fideos secos · 15 kg", "Arroz largo fino · 20 kg")),
            new EntregaRuta("ENT-1202", "Merendero Rayito de Sol", "Av. Hipólito Yrigoyen 4785",
                    List.of("DEP-2861"), List.of("Leche larga vida · 18 l")),
            new EntregaRuta("ENT-1203", "Asociación Puertas Abiertas", "Av. Ricardo Balbín 1890",
                    List.of("DEP-2855"), List.of("Camperas para adultos · 10 kg"))));

    /** Rutas que el chofer ya completó (las más recientes primero). */
    public final List<RutaChofer> rutasRealizadas = new CopyOnWriteArrayList<>(List.of(
            realizada("RUTA-0398", LocalDate.now().minusDays(2), "Av. Belgrano 2756", "ENTREGADA", "Pinzón 1145", "FALLIDA"),
            realizada("RUTA-0377", LocalDate.now().minusDays(6), "Av. Rivadavia 3480", "ENTREGADA",
                    "Av. Calchaquí 1450", "ENTREGADA", "Av. Gaona 3320", "ENTREGADA")));

    /** Ruta ya completada: pares dirección, estado final (ENTREGADA o FALLIDA). */
    private static RutaChofer realizada(String id, LocalDate fecha, String... direccionesYEstados) {
        List<EntregaRuta> entregas = new java.util.ArrayList<>();
        for (int i = 0; i < direccionesYEstados.length; i += 2) {
            EntregaRuta e = new EntregaRuta(id + "-" + (i / 2 + 1), null, direccionesYEstados[i], List.of(), List.of());
            e.estado = direccionesYEstados[i + 1];
            entregas.add(e);
        }
        return new RutaChofer(id, fecha, "AF318QL", entregas);
    }

    // ---------- Operaciones de los formularios ----------

    public String siguienteId(String prefijo) {
        return prefijo + "-" + secuencia.incrementAndGet();
    }

    public static String formatear(LocalDate fecha) {
        return fecha == null ? null : FECHA_CORTA.format(fecha).replace(".", "");
    }

    public void marcarLeidas(List<Notificacion> notificaciones, Integer id) {
        notificaciones.stream().filter(n -> id == null || n.id == id).forEach(n -> n.leida = true);
    }
}
