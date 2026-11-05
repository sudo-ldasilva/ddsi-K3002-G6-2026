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

    public final List<Notificacion> notificacionesDonante = new CopyOnWriteArrayList<>(List.of(
            new Notificacion(1, "assignment", "Asignación realizada", "La asignación de las 6 frazadas al Hogar San José fue realizada. Estado actual: Asignación realizada.", "Hace 18 minutos", false),
            new Notificacion(2, "mission", "Cumpliste la misión “Hábil Donador”", "Completaste una donación de más de 20 bienes.", "Ayer", false),
            new Notificacion(3, "category", "Subiste a la categoría Sostenedor", "Completaste las tres misiones de Colaborador.", "Hace 2 días", false),
            new Notificacion(4, "delivery", "Parroquia San Cayetano recibió tu donación", "La entidad confirmó la recepción de las 23 camperas. Estado actual: Entregada.", "16 may", true),
            new Notificacion(5, "delivery", "Comedor Los Pibes de Lugano recibió tu donación", "La entrega de 9 kg de arroz fue confirmada. Estado actual: Entregada.", "27 mar", true),
            new Notificacion(6, "assignment", "Donación lista para entregar", "El camión AF 318 QL retirará las cajas de leche mañana. Estado actual: Lista para entregar.", "26 may", true)));

    public final List<Notificacion> notificacionesEntidad = new CopyOnWriteArrayList<>(List.of(
            new Notificacion(7, "assignment", "Asignación realizada", "Recibirás 12 kg de fideos. Estado actual: Asignación realizada.", "Hace 9 minutos", false),
            new Notificacion(8, "receipt", "Donación entregada", "Confirmaste 8 cajones de frutas y verduras. Estado actual: Entregada.", "Ayer", true)));

    // ---------- Donante ----------

    public final List<DonacionDonante> donacionesDonante = List.of(
            new DonacionDonante("DON-1048", "Fideos secos", "Alimentos", "No perecederos", "12 kg", "14 jun 2025", EN_DEPOSITO, null, null, "24 paquetes cerrados, con vencimiento en marzo de 2026."),
            new DonacionDonante("DON-1039", "Frazadas de una plaza", "Hogar", "Abrigo", "6 unidades", "7 jun 2025", ASIGNACION_REALIZADA, "Hogar San José", "Retiro previsto para el 19 de junio, de 9 a 12 h.", "Lavadas y embaladas en dos bolsas."),
            new DonacionDonante("DON-1031", "Leche larga vida", "Alimentos", "No perecederos", "18 cajas", "29 may 2025", EN_TRASLADO, "Merendero Rayito de Sol", "Retirada el 17 de junio a las 10:42.", "Cajas de un litro, lote completo."),
            new DonacionDonante("DON-1017", "Camperas para adultos", "Indumentaria", "Abrigo", "23 unidades", "12 may 2025", ENTREGADA, "Parroquia San Cayetano", "Entrega confirmada el 16 de mayo de 2025.", "Talles variados, en buen estado."),
            new DonacionDonante("DON-0994", "Sillas de madera", "Mobiliario", "Comedor", "4 unidades", "3 abr 2025", VENCIDA, null, null, "La publicación venció sin completar una asignación. Se puede volver a publicar."),
            new DonacionDonante("DON-0981", "Arroz", "Alimentos", "No perecederos", "9 kg", "21 mar 2025", ENTREGADA, "Comedor Los Pibes de Lugano", "Entrega confirmada el 27 de marzo de 2025.", "18 paquetes de 500 gramos."),
            new DonacionDonante("DON-0962", "Estufas eléctricas", "Electrodomésticos", "Climatización", "2 unidades", "8 mar 2025", LISTA_PARA_ENTREGAR, "Centro Comunitario El Ceibo", "Retiro previsto para el 21 de junio, de 14 a 17 h.", "Ambas funcionan. Incluyen manual y cable."),
            new DonacionDonante("DON-0948", "Conservas de tomate", "Alimentos", "No perecederos", "14 latas", "18 feb 2025", ENTREGA_FALLIDA, "Centro Comunitario La Ribera", "El traslado no pudo completarse y los bienes volvieron al depósito.", "Las latas permanecen cerradas y fueron revisadas al regresar."));

    public final List<Traslado> trasladosDonante = List.of(
            new Traslado("DON-1031", "Leche larga vida", "18 cajas", "AF 318 QL", "Unidad 04", "Merendero Rayito de Sol", "Lanús Oeste", null, null, 4, "10:42", "11:35", -34.6693, -58.4068),
            new Traslado("DON-0962", "Estufas eléctricas", "2 unidades", "AA 742 XK", "Unidad 02", "Centro Comunitario El Ceibo", "La Boca", null, null, 11, "10:18", "11:12", -34.6254, -58.3932),
            new Traslado("DON-1052", "Frazadas de una plaza", "6 unidades", "AE 905 MN", "Unidad 07", "Hogar San José", "Balvanera", null, null, 18, "09:56", "11:28", -34.6138, -58.4281));

    public static final List<String> CATEGORIAS_INCENTIVOS = List.of("Colaborador", "Sostenedor", "Transformador");
    public static final String CATEGORIA_ACTUAL = "Sostenedor";

    public final List<Mision> misiones = List.of(
            new Mision(1, "Colaborador", "Donaciones Exitosas", "Lográ que una entidad beneficiaria confirme la recepción de una donación.", 1, 1, "donación recibida", "Completada", "exitosa", "Primera entrega", "Marzo de 2025"),
            new Mision(2, "Colaborador", "Completitud", "Doná bienes pertenecientes a dos categorías distintas.", 2, 2, "categorías", "Completada", "completitud", "Dos categorías", "Abril de 2025"),
            new Mision(3, "Colaborador", "Racha", "Realizá al menos una donación durante dos meses consecutivos.", 2, 2, "meses consecutivos", "Completada", "racha", "Racha de 2 meses", "Mayo de 2025"),
            new Mision(4, "Sostenedor", "Hábil Donador", "Completá una donación que incluya más de 20 bienes.", 1, 1, "donación de más de 20 bienes", "Completada", "habil", "Más de 20 bienes", "Junio de 2025"),
            new Mision(5, "Sostenedor", "Completitud", "Doná bienes pertenecientes a cuatro categorías distintas.", 2, 4, "categorías", "En curso", "completitud", "Cuatro categorías", null),
            new Mision(6, "Sostenedor", "Racha", "Realizá al menos una donación durante cuatro meses consecutivos.", 0, 4, "meses consecutivos", "Bloqueada", "racha", "Racha de 4 meses", null),
            new Mision(7, "Transformador", "Donaciones Exitosas", "Lográ que entidades beneficiarias confirmen diez donaciones.", 0, 10, "donaciones recibidas", "Bloqueada", "exitosa", "Diez entregas", null),
            new Mision(8, "Transformador", "Hábil Donador", "Completá una donación que incluya más de 100 bienes.", 0, 1, "donación de más de 100 bienes", "Bloqueada", "habil", "Más de 100 bienes", null),
            new Mision(9, "Transformador", "Racha", "Realizá al menos una donación durante seis meses consecutivos.", 0, 6, "meses consecutivos", "Bloqueada", "racha", "Racha de 6 meses", null));

    public final List<EntidadDirectorio> entidades = List.of(
            new EntidadDirectorio("1", "Comedor Los Pibes de Lugano", "LP", "Comedor", "CABA Sur", "Villa Lugano", "Prepara almuerzos y meriendas para 84 familias del barrio, de lunes a sábado.", "Entidad verificada desde agosto de 2023",
                    List.of(new NecesidadResumen("Fideos secos", "18 kg", "Alimentos"), new NecesidadResumen("Aceite", "12 botellas", "Alimentos"), new NecesidadResumen("Platos hondos", "35 unidades", "Bazar"))),
            new EntidadDirectorio("2", "Escuela Primaria N.º 17", "E17", "Escuela", "GBA Sur", "Villa Fiorito", "Escuela primaria de jornada simple con 276 estudiantes y comedor escolar.", "Entidad verificada desde marzo de 2024",
                    List.of(new NecesidadResumen("Cuadernos rayados", "46 unidades", "Útiles escolares"), new NecesidadResumen("Lápices negros", "9 cajas", "Útiles escolares"))),
            new EntidadDirectorio("3", "Hogar San José", "SJ", "Hogar", "CABA Centro", "Balvanera", "Acompaña a 31 personas mayores con alojamiento, alimentación y atención diaria.", "Entidad verificada desde noviembre de 2022",
                    List.of(new NecesidadResumen("Frazadas de una plaza", "14 unidades", "Hogar"), new NecesidadResumen("Pañales para adultos", "22 paquetes", "Higiene"), new NecesidadResumen("Toallas", "18 unidades", "Hogar"))),
            new EntidadDirectorio("4", "Centro Comunitario El Ceibo", "EC", "Centro comunitario", "CABA Sur", "La Boca", "Sostiene talleres, apoyo escolar y una olla popular para familias de La Boca.", "Entidad verificada desde junio de 2023",
                    List.of(new NecesidadResumen("Arroz", "25 kg", "Alimentos"), new NecesidadResumen("Estufas eléctricas", "3 unidades", "Electrodomésticos"))),
            new EntidadDirectorio("5", "Merendero Rayito de Sol", "RS", "Merendero", "GBA Sur", "Lanús Oeste", "Brinda desayuno y merienda a 57 chicos y chicas tres veces por semana.", "Entidad verificada desde febrero de 2024",
                    List.of(new NecesidadResumen("Leche larga vida", "32 cajas", "Alimentos"), new NecesidadResumen("Cacao en polvo", "8 kg", "Alimentos"), new NecesidadResumen("Tazas plásticas", "28 unidades", "Bazar"))),
            new EntidadDirectorio("6", "Club Social Estrella del Oeste", "EO", "Club de barrio", "GBA Oeste", "Ciudadela", "Ofrece actividades deportivas y apoyo escolar para 112 chicos del barrio.", "Entidad verificada desde septiembre de 2024",
                    List.of(new NecesidadResumen("Pelotas de fútbol", "7 unidades", "Deportes"), new NecesidadResumen("Mesas plegables", "4 unidades", "Mobiliario"))),
            new EntidadDirectorio("7", "Asociación Puertas Abiertas", "PA", "Organización social", "GBA Norte", "San Martín", "Acompaña a familias en emergencia habitacional y organiza un ropero comunitario.", "Entidad verificada desde enero de 2023",
                    List.of(new NecesidadResumen("Camperas para adultos", "26 unidades", "Indumentaria"), new NecesidadResumen("Zapatillas infantiles", "19 pares", "Indumentaria"))),
            new EntidadDirectorio("8", "Casa del Niño Esperanza", "NE", "Hogar", "GBA Sur", "Quilmes", "Centro de día para 43 chicos y chicas en edad escolar.", "Entidad verificada desde mayo de 2023",
                    List.of(new NecesidadResumen("Mochilas escolares", "19 unidades", "Útiles escolares"), new NecesidadResumen("Juegos de sábanas", "11 juegos", "Hogar"))));

    // ---------- Entidad beneficiaria ----------

    public final List<NecesidadEntidad> necesidades = new CopyOnWriteArrayList<>(List.of(
            new NecesidadEntidad("NEC-208", "Fideos secos", "Alimentos", "No perecederos", "18 kg", "Abierta", "30 jun 2025", "Paquetes cerrados de 500 g o 1 kg para preparar los almuerzos de la semana."),
            new NecesidadEntidad("NEC-203", "Aceite de girasol", "Alimentos", "No perecederos", "12 botellas", "Parcialmente cubierta", "25 jun 2025", "Botellas de 900 ml o 1,5 l. Ya recibimos 5 de las 12 solicitadas."),
            new NecesidadEntidad("NEC-197", "Platos hondos", "Bazar", "Vajilla", "35 unidades", "Abierta", null, "Platos de plástico resistente o melamina, aptos para uso diario."),
            new NecesidadEntidad("NEC-184", "Leche larga vida", "Alimentos", "Bebidas", "24 cajas", "Cubierta", "10 jun 2025", "Cajas de un litro para desayunos y meriendas."),
            new NecesidadEntidad("NEC-172", "Lavandina", "Higiene", "Limpieza", "8 botellas", "Abierta", "5 jul 2025", "Botellas cerradas, de uno o dos litros."),
            new NecesidadEntidad("NEC-159", "Sillas plásticas", "Mobiliario", "Comedor", "10 unidades", "Vencida", "31 may 2025", "Sillas apilables, sanas y sin roturas.")));

    public final List<DonacionEntidad> donacionesEntidad = List.of(
            new DonacionEntidad("DON-1081", "Fideos secos", "Alimentos · No perecederos", "12 kg", "Martina Suárez", "22 jun 2025", ASIGNACION_REALIZADA, null, null),
            new DonacionEntidad("DON-1075", "Aceite de girasol", "Alimentos · No perecederos", "7 botellas", "Distribuidora El Molino", "20 jun 2025", EN_TRASLADO, "AF 318 QL", null),
            new DonacionEntidad("DON-1064", "Frutas y verduras", "Alimentos · Frescos", "8 cajones", "Mercado Sur SRL", "18 jun 2025", ENTREGADA, "AE 905 MN", "18 de junio de 2025, 10:47"),
            new DonacionEntidad("DON-1058", "Platos hondos", "Bazar · Vajilla", "24 unidades", "Lucía Fernández", "17 jun 2025", ENTREGADA, "AA 742 XK", "17 de junio de 2025, 14:12"),
            new DonacionEntidad("DON-1049", "Arroz largo fino", "Alimentos · No perecederos", "15 kg", "Cooperativa La Esquina", "16 jun 2025", ENTREGADA, "AF 318 QL", "16 de junio de 2025, 12:36"),
            new DonacionEntidad("DON-1041", "Lavandina", "Higiene · Limpieza", "6 botellas", "Mariano Rossi", "24 jun 2025", LISTA_PARA_ENTREGAR, null, null),
            new DonacionEntidad("DON-1036", "Leche larga vida", "Alimentos · Bebidas", "18 cajas", "Fundación Compartir", "21 jun 2025", EN_TRASLADO, "AC 611 TZ", null));

    public final List<Traslado> trasladosEntidad = List.of(
            new Traslado("DON-1075", "Aceite de girasol", "7 botellas", "AF 318 QL", null, null, null, "Distribuidora El Molino", "Av. Montes de Oca y Suárez", 6, null, "11:20", -34.6518, -58.3927),
            new Traslado("DON-1036", "Leche larga vida", "18 cajas", "AC 611 TZ", null, null, null, "Fundación Compartir", "Av. Caseros y Entre Ríos", 14, null, "12:05", -34.6267, -58.4115));

    // ---------- Administración ----------

    public final List<DonanteBusqueda> donantes = new CopyOnWriteArrayList<>(List.of(
            new DonanteBusqueda("1", "Martina Suárez", "DNI 31.284.691", "Persona humana"),
            new DonanteBusqueda("2", "Distribuidora El Molino", "CUIT 30-71284936-2", "Empresa"),
            new DonanteBusqueda("3", "Mariano Rossi", "DNI 27.945.118", "Persona humana"),
            new DonanteBusqueda("4", "Fundación Compartir", "CUIT 30-68951247-1", "Organización"),
            new DonanteBusqueda("5", "Lucía Fernández", "DNI 34.110.582", "Persona humana")));

    public final List<DonacionDeposito> deposito = new CopyOnWriteArrayList<>(List.of(
            new DonacionDeposito("DEP-2841", "Fideos secos", "Alimentos · No perecederos", "12 kg", "Martina Suárez", "18 jun 2025", "14 mar 2026", EN_DEPOSITO),
            new DonacionDeposito("DEP-2836", "Leche larga vida", "Alimentos · Bebidas", "18 cajas", "Fundación Compartir", "17 jun 2025", "28 sep 2025", ASIGNACION_REALIZADA),
            new DonacionDeposito("DEP-2819", "Arroz largo fino", "Alimentos · No perecederos", "15 kg", "Cooperativa La Esquina", "10 jun 2025", "8 jun 2025", VENCIDA),
            new DonacionDeposito("DEP-2808", "Camperas para adultos", "Indumentaria · Abrigo", "23 unidades", "Lucía Fernández", "6 jun 2025", null, EN_DEPOSITO),
            new DonacionDeposito("DEP-2797", "Aceite de girasol", "Alimentos · No perecederos", "7 botellas", "Distribuidora El Molino", "2 jun 2025", "1 jun 2025", VENCIDA),
            new DonacionDeposito("DEP-2782", "Cuadernos rayados", "Útiles escolares · Cuadernos", "46 unidades", "Papelera del Sur", "27 may 2025", null, EN_DEPOSITO),
            new DonacionDeposito("DEP-2764", "Lavandina", "Higiene · Limpieza", "8 botellas", "Mariano Rossi", "21 may 2025", "30 jul 2025", EN_DEPOSITO)));

    public final List<AsignacionPendiente> asignaciones = List.of(
            new AsignacionPendiente("DEP-2841", "Fideos secos", "12 kg", "Alimentos · No perecederos", "18 jun 2025", "14 mar 2026", List.of(
                    new Sugerencia("Comedor Los Pibes de Lugano", "Comedor", "Villa Lugano", 94, List.of("Necesidad abierta por 18 kg", "A 6,2 km del depósito", "Sin asignaciones similares esta semana")),
                    new Sugerencia("Merendero Rayito de Sol", "Merendero", "Lanús Oeste", 83, List.of("Necesidad abierta de alimentos", "Atiende a 57 chicos", "Última entrega hace 23 días")),
                    new Sugerencia("Centro Comunitario El Ceibo", "Centro comunitario", "La Boca", 76, List.of("Categoría compatible", "A 3,8 km del depósito", "Tiene otra entrega prevista")))),
            new AsignacionPendiente("DEP-2808", "Camperas para adultos", "23 unidades", "Indumentaria · Abrigo", "6 jun 2025", null, List.of(
                    new Sugerencia("Asociación Puertas Abiertas", "Organización social", "San Martín", 91, List.of("Necesidad abierta por 26 camperas", "Ropero comunitario activo", "Sin asignaciones de abrigo")),
                    new Sugerencia("Hogar San José", "Hogar", "Balvanera", 79, List.of("Necesidad estacional compatible", "A 5,1 km del depósito", "Capacidad de recepción confirmada")))),
            new AsignacionPendiente("DEP-2782", "Cuadernos rayados", "46 unidades", "Útiles escolares · Cuadernos", "27 may 2025", null, List.of(
                    new Sugerencia("Escuela Primaria N.º 17", "Escuela", "Villa Fiorito", 97, List.of("Necesidad exacta por 46 cuadernos", "Inicio del segundo trimestre", "No recibió útiles este mes")),
                    new Sugerencia("Casa del Niño Esperanza", "Centro de día", "Quilmes", 81, List.of("Necesidad de materiales escolares", "Atiende a 43 chicos", "Puede recibir esta semana")))),
            new AsignacionPendiente("DEP-2764", "Lavandina", "8 botellas", "Higiene · Limpieza", "21 may 2025", "30 jul 2025", List.of(
                    new Sugerencia("Hogar San José", "Hogar", "Balvanera", 88, List.of("Necesidad de limpieza activa", "Vencimiento próximo", "A 5,1 km del depósito")),
                    new Sugerencia("Club Social Estrella del Oeste", "Club de barrio", "Ciudadela", 72, List.of("Categoría compatible", "Alta frecuencia de uso", "Recepción disponible")))));

    public final Map<String, List<PosicionRanking>> rankings = new LinkedHashMap<>();

    {
        rankings.put("Junio 2025", List.of(
                new PosicionRanking("Martina Suárez", "Persona humana", 17), new PosicionRanking("Distribuidora El Molino", "Empresa", 14),
                new PosicionRanking("Fundación Compartir", "Organización", 11), new PosicionRanking("Lucía Fernández", "Persona humana", 9),
                new PosicionRanking("Cooperativa La Esquina", "Organización", 8), new PosicionRanking("Mariano Rossi", "Persona humana", 6),
                new PosicionRanking("Papelera del Sur", "Empresa", 5), new PosicionRanking("Mercado Sur SRL", "Empresa", 4)));
        rankings.put("Mayo 2025", List.of(
                new PosicionRanking("Fundación Compartir", "Organización", 19), new PosicionRanking("Martina Suárez", "Persona humana", 13),
                new PosicionRanking("Mercado Sur SRL", "Empresa", 12), new PosicionRanking("Distribuidora El Molino", "Empresa", 10),
                new PosicionRanking("Paula Benítez", "Persona humana", 7), new PosicionRanking("Cooperativa La Esquina", "Organización", 6),
                new PosicionRanking("Lucía Fernández", "Persona humana", 5), new PosicionRanking("Papelera del Sur", "Empresa", 3)));
        rankings.put("Abril 2025", List.of(
                new PosicionRanking("Mercado Sur SRL", "Empresa", 16), new PosicionRanking("Cooperativa La Esquina", "Organización", 15),
                new PosicionRanking("Martina Suárez", "Persona humana", 10), new PosicionRanking("Fundación Compartir", "Organización", 9),
                new PosicionRanking("Mariano Rossi", "Persona humana", 8), new PosicionRanking("Distribuidora El Molino", "Empresa", 5),
                new PosicionRanking("Paula Benítez", "Persona humana", 4), new PosicionRanking("Lucía Fernández", "Persona humana", 2)));
    }

    /** Respaldo de la flota si el servicio de logística no responde. */
    public final List<CamionVista> camionesDeEjemplo = List.of(
            new CamionVista("AF318QL", 1800, 12, 2.6, false),
            new CamionVista("AA742XK", 2200, 14, 2.7, true),
            new CamionVista("AE905MN", 1500, 10, 2.5, false),
            new CamionVista("AC611TZ", 1700, 11, 2.6, true),
            new CamionVista("AB593RS", 3500, 20, 3.0, true));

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
