package com.ddsi.frontend.panel;

import com.ddsi.frontend.model.EstadoDonacionVista;

import java.time.LocalDate;
import java.util.List;

/**
 * Modelos de vista de los paneles (donante, entidad beneficiaria y administración).
 * Usan campos públicos para que Thymeleaf los lea directamente (${donacion.bien}).
 */
public final class Modelos {

    private Modelos() {
    }

    // ---------- Shell ----------

    public static class ItemMenu {
        public final String etiqueta;
        public final String href;
        public final String icono;

        public ItemMenu(String etiqueta, String href, String icono) {
            this.etiqueta = etiqueta;
            this.href = href;
            this.icono = icono;
        }
    }

    public static class PanelRol {
        public final String rol;
        public final String tituloMenu;
        public final List<ItemMenu> items;
        public final int itemsMovil;
        public final String usuario;
        public final String usuarioCorto;
        public final String iniciales;
        public final String subtitulo;
        public final String subtituloMenu;
        public final String insignia;
        public final String encabezado;
        public final boolean encabezadoConPunto;
        /** Destino del logo (página principal del rol). */
        public final String inicio;
        /** Página principal del rol (raíz "Inicio" de las migas de pan). */
        public final String paginaPrincipal;
        public final String paginaPrincipalTitulo;

        public PanelRol(String rol, String tituloMenu, List<ItemMenu> items, int itemsMovil, String usuario,
                        String usuarioCorto, String iniciales, String subtitulo, String subtituloMenu, String insignia,
                        String encabezado, boolean encabezadoConPunto, String inicio, String paginaPrincipal, String paginaPrincipalTitulo) {
            this.rol = rol;
            this.tituloMenu = tituloMenu;
            this.items = items;
            this.itemsMovil = itemsMovil;
            this.usuario = usuario;
            this.usuarioCorto = usuarioCorto;
            this.iniciales = iniciales;
            this.subtitulo = subtitulo;
            this.subtituloMenu = subtituloMenu;
            this.insignia = insignia;
            this.encabezado = encabezado;
            this.encabezadoConPunto = encabezadoConPunto;
            this.inicio = inicio;
            this.paginaPrincipal = paginaPrincipal;
            this.paginaPrincipalTitulo = paginaPrincipalTitulo;
        }
    }

    public static class EventoEstado {
        public final EstadoDonacionVista estado;
        public final String fecha;
        public final String hora;

        public EventoEstado(EstadoDonacionVista estado, String fecha, String hora) {
            this.estado = estado;
            this.fecha = fecha;
            this.hora = hora;
        }
    }

    // ---------- Donante ----------

    public static class DonacionDonante {
        public final String id;
        public final String bien;
        public final String categoria;
        public final String subcategoria;
        public final String cantidad;
        public final String fecha;
        public final EstadoDonacionVista estado;
        public final String entidad;
        public final String coordinacion;
        public final String nota;

        public DonacionDonante(String id, String bien, String categoria, String subcategoria, String cantidad,
                               String fecha, EstadoDonacionVista estado, String entidad, String coordinacion, String nota) {
            this.id = id;
            this.bien = bien;
            this.categoria = categoria;
            this.subcategoria = subcategoria;
            this.cantidad = cantidad;
            this.fecha = fecha;
            this.estado = estado;
            this.entidad = entidad;
            this.coordinacion = coordinacion;
            this.nota = nota;
        }

        /** Historial real (servicio de donaciones). Si es null se usa el historial de ejemplo. */
        public List<EventoEstado> historialReal;

        public List<EventoEstado> getHistorial() {
            return historialReal != null ? historialReal : Historial.de(estado);
        }
    }

    /** Datos personales del donante (página "Mi perfil"). */
    public record PerfilDonante(String nombre, String iniciales, String documento, String email, String telefono,
                                String direccion, String donanteDesde) {
    }

    /**
     * Punto del recorrido de un camión. {@code orden} es 0 para el depósito y 1..n para las paradas;
     * {@code visitada} indica que el chofer ya registró su llegada a esa parada.
     */
    public record PuntoRecorrido(int orden, String nombre, String direccion, Double latitud, Double longitud,
                                 boolean visitada) {
        public boolean esDeposito() { return orden == 0; }
        public boolean tieneCoordenadas() { return latitud != null && longitud != null; }
    }

    /** Camión en recorrido (seguimiento del donante y entregas en traslado de la entidad). */
    public static class Traslado {
        public final String id;
        public final String bien;
        public final String cantidad;
        public final String camion;
        public final String unidad;
        public final String destino;
        public final String localidad;
        public final String donante;
        public final String ubicacion;
        public final Integer minutosDesdeActualizacion;
        public final String salida;
        public final String llegadaEstimada;
        public final Double latitud;
        public final Double longitud;
        /** Enlace al recorrido del camión (logística: GET /rutas/{uuid}/mapa), si se conoce. */
        public String recorridoUrl;
        /** Recorrido de esta donación: depósito, paradas previas y su destino (las paradas posteriores no se muestran). */
        public List<PuntoRecorrido> recorrido = List.of();
        /** Ubicación real del camión: la última parada visitada, o el depósito si todavía no visitó ninguna. */
        public PuntoRecorrido posicionCamion;

        /** Texto de la ubicación del camión para las tarjetas. */
        public String getTextoPosicionCamion() {
            if (posicionCamion == null) return null;
            return posicionCamion.esDeposito() ? "En el depósito (todavía no visitó ninguna parada)"
                    : "Última parada visitada: " + posicionCamion.nombre();
        }

        public Traslado(String id, String bien, String cantidad, String camion, String unidad, String destino,
                        String localidad, String donante, String ubicacion, Integer minutosDesdeActualizacion,
                        String salida, String llegadaEstimada, Double latitud, Double longitud) {
            this.id = id;
            this.bien = bien;
            this.cantidad = cantidad;
            this.camion = camion;
            this.unidad = unidad;
            this.destino = destino;
            this.localidad = localidad;
            this.donante = donante;
            this.ubicacion = ubicacion;
            this.minutosDesdeActualizacion = minutosDesdeActualizacion;
            this.salida = salida;
            this.llegadaEstimada = llegadaEstimada;
            this.latitud = latitud;
            this.longitud = longitud;
        }
    }

    public static class Mision {
        public final int id;
        public final String categoria;
        public final String titulo;
        public final String descripcion;
        public final int progreso;
        public final int total;
        public final String unidad;
        public final String estado; // Completada | En curso | Bloqueada
        public final String tipo;   // exitosa | completitud | racha | habil
        public final String insignia;
        public final String mesObtenida;

        public Mision(int id, String categoria, String titulo, String descripcion, int progreso, int total,
                      String unidad, String estado, String tipo, String insignia, String mesObtenida) {
            this.id = id;
            this.categoria = categoria;
            this.titulo = titulo;
            this.descripcion = descripcion;
            this.progreso = progreso;
            this.total = total;
            this.unidad = unidad;
            this.estado = estado;
            this.tipo = tipo;
            this.insignia = insignia;
            this.mesObtenida = mesObtenida;
        }

        public boolean isBloqueada() {
            return "Bloqueada".equals(estado);
        }

        public boolean isCompletada() {
            return "Completada".equals(estado);
        }

        public int getPorcentaje() {
            return total == 0 ? 0 : progreso * 100 / total;
        }

        public boolean isRacha() {
            return "racha".equals(tipo);
        }
    }

    public static class NecesidadResumen {
        public final String bien;
        public final String cantidad;
        public final String categoria;

        public NecesidadResumen(String bien, String cantidad, String categoria) {
            this.bien = bien;
            this.cantidad = cantidad;
            this.categoria = categoria;
        }
    }

    /**
     * Campaña de necesidad de una entidad, vista por el donante: lo que la entidad declaró (situación excepcional y
     * descripción, ambas opcionales) y las necesidades de esa campaña.
     */
    public static class CampaniaResumen {
        public final String situacionExcepcional;
        public final String descripcion;
        public final List<NecesidadResumen> necesidades;

        public CampaniaResumen(String situacionExcepcional, String descripcion, List<NecesidadResumen> necesidades) {
            this.situacionExcepcional = situacionExcepcional;
            this.descripcion = descripcion;
            this.necesidades = necesidades;
        }

        public boolean isTieneTexto() {
            return (situacionExcepcional != null && !situacionExcepcional.isBlank())
                    || (descripcion != null && !descripcion.isBlank());
        }
    }

    public static class EntidadDirectorio {
        public final String id;
        public final String nombre;
        public final String iniciales;
        /** Dirección exacta (calle, altura y departamento). */
        public final String direccion;
        public final String descripcion;
        public final String verificadaDesde;
        public final List<NecesidadResumen> necesidades;
        /** Las mismas necesidades agrupadas por campaña, con la situación excepcional y la descripción de cada una. */
        public final List<CampaniaResumen> campanias;

        /** Datos de ejemplo: una sola campaña con todas las necesidades y sin textos. */
        public EntidadDirectorio(String id, String nombre, String iniciales, String direccion,
                                 String descripcion, String verificadaDesde, List<NecesidadResumen> necesidades) {
            this(id, nombre, iniciales, direccion, descripcion, verificadaDesde, necesidades,
                    List.of(new CampaniaResumen(null, null, necesidades)));
        }

        public EntidadDirectorio(String id, String nombre, String iniciales, String direccion,
                                 String descripcion, String verificadaDesde, List<NecesidadResumen> necesidades,
                                 List<CampaniaResumen> campanias) {
            this.campanias = campanias;
            this.id = id;
            this.nombre = nombre;
            this.iniciales = iniciales;
            this.direccion = direccion;
            this.descripcion = descripcion;
            this.verificadaDesde = verificadaDesde;
            this.necesidades = necesidades;
        }

        /** Texto donde busca el filtro de la página (nombre, dirección y necesidades). */
        public String getTextoBusqueda() {
            StringBuilder texto = new StringBuilder(String.join(" ", nombre, direccion == null ? "" : direccion));
            necesidades.forEach(n -> texto.append(' ').append(n.bien));
            return texto.toString().toLowerCase();
        }
    }

    // ---------- Entidad beneficiaria ----------

    public static class NecesidadEntidad {
        public final String id;
        public final String bien;
        public final String categoria;
        public final String subcategoria;
        public final String cantidad;
        public final String estado; // Abierta | Parcialmente cubierta | Cubierta
        public final String descripcion;
        /** Campaña de necesidad del servicio de donaciones (para desactivarla). Null en los datos de ejemplo. */
        public String campania;
        /** Campaña recurrente que generó esta necesidad (null si es extraordinaria). Se desactiva para que no se repita. */
        public String campaniaRecurrente;
        /** Período de repetición (SEMANAL, MENSUAL, ...) si es recurrente; null si es extraordinaria. */
        public String periodo;
        /** True si es recurrente y la suscripción sigue activa (se va a volver a publicar). */
        public boolean suscripta;
        /** Cuántas necesidades tiene la campaña de esta fila. Desactivar una desactiva la campaña entera. */
        public int necesidadesEnCampania = 1;

        public NecesidadEntidad(String id, String bien, String categoria, String subcategoria, String cantidad,
                                String estado, String descripcion) {
            this.id = id;
            this.bien = bien;
            this.categoria = categoria;
            this.subcategoria = subcategoria;
            this.cantidad = cantidad;
            this.estado = estado;
            this.descripcion = descripcion;
        }

        public boolean isRecurrente() {
            return periodo != null;
        }

        /** "Extraordinaria" o "Se repite cada mes", para la columna Tipo. */
        public String getTipo() {
            return isRecurrente() ? "Recurrente" : "Extraordinaria";
        }

        /** Texto de confirmación de "Desactivar": avisa si la campaña tiene más necesidades, porque se desactivan todas. */
        public String getTextoDesactivar() {
            String base = "La necesidad de " + bien + " (" + cantidad + ") dejará de estar publicada"
                    + (isRecurrente() ? " y no se volverá a publicar en los próximos períodos." : " para las personas donantes.");
            return necesidadesEnCampania > 1
                    ? base + " Forma parte de una campaña con " + necesidadesEnCampania + " necesidades: se van a desactivar todas."
                    : base;
        }

        public String getDetalleTipo() {
            if (!isRecurrente()) return "Una sola vez";
            return suscripta ? "Se repite " + textoPeriodo(periodo) : "Ya no se repite";
        }

        public static String textoPeriodo(String periodo) {
            return switch (periodo == null ? "" : periodo) {
                case "SEMANAL" -> "cada semana";
                case "MENSUAL" -> "cada mes";
                case "CUATRIMESTRAL" -> "cada cuatrimestre";
                case "ANUAL" -> "cada año";
                default -> "periódicamente";
            };
        }

        public String getClaseEstado() {
            return switch (estado) {
                case "Abierta" -> "border-primario-borde bg-primario-suave text-primario";
                case "Parcialmente cubierta" -> "border-primario-borde bg-primario-suave text-primario";
                case "Cubierta" -> "border-primario-borde bg-primario text-white";
                default -> "border-borde-medio bg-fondo-tabla text-tinta-suave";
            };
        }
    }

    /** Perfil de la entidad beneficiaria (página "Perfil de la entidad"). */
    public record PerfilEntidad(String nombre, String iniciales, String tipo, String telefono, String direccion,
                                List<ContactoVista> representantes) {
    }

    /** Contacto de un representante de la entidad: tipo legible ("Email", "Teléfono"...) y valor. */
    public record ContactoVista(String tipo, String valor) {
    }

    public static class DonacionEntidad {
        public final String id;
        public final String bien;
        public final String categoria;
        public final String cantidad;
        public final String donante;
        public final String fechaEstimada;
        public EstadoDonacionVista estado;
        public final String camion;
        public final String entregadaEl;
        public boolean recepcionConfirmada;
        /** Entrega de logística que contiene esta donación (para confirmar la recepción). */
        public String entregaId;

        public DonacionEntidad(String id, String bien, String categoria, String cantidad, String donante,
                               String fechaEstimada, EstadoDonacionVista estado, String camion, String entregadaEl) {
            this.id = id;
            this.bien = bien;
            this.categoria = categoria;
            this.cantidad = cantidad;
            this.donante = donante;
            this.fechaEstimada = fechaEstimada;
            this.estado = estado;
            this.camion = camion;
            this.entregadaEl = entregadaEl;
        }

        /** Agrupa los bienes que viajan en la misma entrega. */
        public String getClaveEntrega() {
            return entregaId != null ? entregaId : id;
        }

        /** Código corto de la entrega, para distinguirla de las demás. */
        public String getCodigoEntrega() {
            String clave = getClaveEntrega();
            return clave == null || clave.length() <= 8 ? clave : clave.substring(0, 8).toUpperCase();
        }

        /** Con datos reales: true si la donación está en una entrega de logística que se puede confirmar. */
        public Boolean confirmable;

        /** Día límite para confirmar, ya formateado. */
        public String confirmarHasta;

        /** Historial real (servicio de logística/donaciones). Si es null se usa el historial de ejemplo. */
        public List<EventoEstado> historialReal;

        public List<EventoEstado> getHistorial() {
            return historialReal != null ? historialReal : Historial.de(estado);
        }

        /** Código corto para mostrar al usuario (nunca el UUID completo). */
        public String getCodigo() {
            return id == null || id.length() <= 8 ? id : id.substring(0, 8).toUpperCase();
        }

        public boolean isPendienteDeConfirmar() {
            if (confirmable != null) return confirmable && !recepcionConfirmada;
            return estado == EstadoDonacionVista.ENTREGADA && !recepcionConfirmada;
        }
    }

    // ---------- Administración ----------

    public static class DonacionDeposito {
        public final String id;
        public final String bien;
        public final String categoria;
        public final String cantidad;
        public final String donante;
        public final String ingreso;
        /** Vencimiento ya formateado; null si el bien no vence (no es perecedero). */
        public final String vencimiento;
        /** Fecha de vencimiento sin formatear; null si el bien no vence. */
        public final LocalDate fechaVencimiento;
        /** true si la categoría del bien es perecedera: solo estos pueden vencer. */
        public final boolean perecedero;
        /** true si la donación ya tiene una entidad beneficiaria asignada. */
        public final boolean asignada;
        public EstadoDonacionVista estado;

        public DonacionDeposito(String id, String bien, String categoria, String cantidad, String donante,
                                String ingreso, LocalDate fechaVencimiento, boolean perecedero, boolean asignada,
                                EstadoDonacionVista estado) {
            this.id = id;
            this.bien = bien;
            this.categoria = categoria;
            this.cantidad = cantidad;
            this.donante = donante;
            this.ingreso = ingreso;
            this.fechaVencimiento = fechaVencimiento;
            this.vencimiento = Formato.formatear(fechaVencimiento);
            this.perecedero = perecedero;
            this.asignada = asignada;
            this.estado = estado;
        }

        /** Datos de ejemplo: son perecederos los alimentos con vencimiento; está asignada si ya pasó de "en depósito". */
        public DonacionDeposito(String id, String bien, String categoria, String cantidad, String donante,
                                String ingreso, LocalDate fechaVencimiento, EstadoDonacionVista estado) {
            this(id, bien, categoria, cantidad, donante, ingreso, fechaVencimiento,
                    fechaVencimiento != null && categoria.startsWith("Alimentos"),
                    estado != EstadoDonacionVista.EN_DEPOSITO && estado != EstadoDonacionVista.VENCIDA, estado);
        }

        public boolean isVencida() {
            return estado == EstadoDonacionVista.VENCIDA;
        }

        /** Pendiente de asignar: todavía no tiene entidad y no está vencida. */
        public boolean isPendiente() {
            return !asignada && !isVencida();
        }

        /** Solo se marca como vencida un bien perecedero, todavía en el depósito, cuya fecha de vencimiento ya pasó. */
        public boolean isPuedeMarcarVencida() {
            return estado == EstadoDonacionVista.EN_DEPOSITO && !asignada
                    && estaPorVencer(perecedero, fechaVencimiento, LocalDate.now());
        }

        /** Regla compartida con el servidor: perecedero y con vencimiento anterior a hoy. */
        public static boolean estaPorVencer(boolean perecedero, LocalDate fechaVencimiento, LocalDate hoy) {
            return perecedero && fechaVencimiento != null && fechaVencimiento.isBefore(hoy);
        }
    }

    /** Ingreso al depósito que el servicio todavía no segmentó: se muestra tal cual llegó, una fila por donación. */
    public static class DonacionSinSegmentar {
        public final String id;
        public final String donante;
        public final String ingreso;
        public final String descripcion;
        /** Un texto por bien: "Arroz largo fino · 20 kg · vence 2 abr 2026". */
        public final List<String> bienes;

        public DonacionSinSegmentar(String id, String donante, String ingreso, String descripcion, List<String> bienes) {
            this.id = id;
            this.donante = donante;
            this.ingreso = ingreso;
            this.descripcion = descripcion;
            this.bienes = bienes;
        }
    }

    /** Entidad sugerida por un algoritmo de asignación (en orden de prioridad). */
    public static class Sugerencia {
        public final String entidad;
        /** Campaña de necesidad a la que se asigna (servicio de donaciones). Null en los datos de ejemplo. */
        public String campania;
        /** Situación excepcional que la entidad declaró en la campaña de necesidad. Null o vacío si no tiene. */
        public String situacionExcepcional;
        /** Descripción de la campaña de necesidad. Null o vacío si no tiene. */
        public String descripcion;
        public final List<String> motivos;

        public Sugerencia(String entidad, List<String> motivos) {
            this.entidad = entidad;
            this.motivos = motivos;
        }
    }

    /** Donación que está en el depósito esperando que se le asigne una entidad. */
    public static class AsignacionPendiente {
        /** Etiquetas de los algoritmos del servicio de donaciones (AlgoritmoSeleccion), tal como los nombra el servicio. */
        public static final List<String> ALGORITMOS = List.of("Compatibilidad Semántica", "Prioridad Subatendidos");

        public final String id;
        public final String bien;
        public final String cantidad;
        public final String categoria;
        public final String ingreso;
        public final String vencimiento;
        /** Condición del bien (usado/nuevo) cuando es usable; null si no corresponde. */
        public final String condicion;
        /**
         * Entidades que aparecieron en la ejecución de ambos algoritmos (ranking "final" del servicio), en orden de
         * prioridad.
         */
        public final List<Sugerencia> coincidencias;
        /** Ejecución de cada algoritmo, en orden de prioridad. Puede venir vacía. */
        public final java.util.Map<String, List<Sugerencia>> porAlgoritmo;

        public AsignacionPendiente(String id, String bien, String cantidad, String categoria, String ingreso,
                                   String vencimiento, String condicion, List<Sugerencia> coincidencias,
                                   java.util.Map<String, List<Sugerencia>> porAlgoritmo) {
            this.id = id;
            this.bien = bien;
            this.cantidad = cantidad;
            this.categoria = categoria;
            this.ingreso = ingreso;
            this.vencimiento = vencimiento;
            this.condicion = condicion;
            this.coincidencias = coincidencias;
            this.porAlgoritmo = porAlgoritmo;
        }

        /** Sin condición (datos de ejemplo de DatosPanel). */
        public AsignacionPendiente(String id, String bien, String cantidad, String categoria, String ingreso,
                                   String vencimiento, List<Sugerencia> coincidencias,
                                   java.util.Map<String, List<Sugerencia>> porAlgoritmo) {
            this(id, bien, cantidad, categoria, ingreso, vencimiento, null, coincidencias, porAlgoritmo);
        }

        public EstadoDonacionVista getEstado() {
            return EstadoDonacionVista.EN_DEPOSITO;
        }

        /** Código corto para mostrar al usuario (nunca el UUID completo). */
        public String getCodigo() {
            return id == null || id.length() <= 8 ? id : id.substring(0, 8).toUpperCase();
        }

        /** Opciones del desplegable: el ranking final (intersección) y luego cada algoritmo. */
        public java.util.Map<String, List<Sugerencia>> getVistas() {
            java.util.Map<String, List<Sugerencia>> vistas = new java.util.LinkedHashMap<>();
            vistas.put("Final", coincidencias);
            vistas.putAll(porAlgoritmo);
            return vistas;
        }

        /** El final si hubo coincidencias; si no, el primer algoritmo con resultados. */
        public String getVistaInicial() {
            return getVistas().entrySet().stream().filter(v -> !v.getValue().isEmpty())
                    .map(java.util.Map.Entry::getKey).findFirst().orElse("Final");
        }

        /** True si ambos algoritmos coincidieron en al menos una entidad. */
        public boolean hayCoincidencias() {
            return coincidencias != null && !coincidencias.isEmpty();
        }

        /** True si ningún algoritmo encontró entidades con necesidades compatibles. */
        public boolean sinSugerencias() {
            return !hayCoincidencias() && porAlgoritmo.values().stream().allMatch(List::isEmpty);
        }
    }

    public static class DonanteBusqueda {
        public final String id;
        public final String nombre;
        public final String documento;
        public final String tipo;

        public DonanteBusqueda(String id, String nombre, String documento, String tipo) {
            this.id = id;
            this.nombre = nombre;
            this.documento = documento;
            this.tipo = tipo;
        }

        public String getIniciales() {
            StringBuilder iniciales = new StringBuilder();
            for (String parte : nombre.split(" ")) {
                if (!parte.isEmpty() && iniciales.length() < 2) iniciales.append(parte.charAt(0));
            }
            return iniciales.toString();
        }
    }

    /** Fila del ranking de donantes: nombre e insignias obtenidas en el mes (lo calcula incentivos). */
    public static class PosicionRanking {
        public final String donante;
        public final String tipo;
        public final int insignias;

        public PosicionRanking(String donante, String tipo, int insignias) {
            this.donante = donante;
            this.tipo = tipo;
            this.insignias = insignias;
        }
    }

    /** Camión de la flota (servicio de logística: patente, capacidades y disponibilidad). */
    public static class CamionVista {
        public final String patente;
        public final double capacidadCarga;
        public final double capacidadVolumen;
        public final double altura;
        public final boolean disponible;

        public CamionVista(String patente, double capacidadCarga, double capacidadVolumen, double altura,
                           boolean disponible) {
            this.patente = patente;
            this.capacidadCarga = capacidadCarga;
            this.capacidadVolumen = capacidadVolumen;
            this.altura = altura;
            this.disponible = disponible;
        }
    }

    // ---------- Chofer ----------

    /** Persona que maneja un camión de la flota (por ahora con datos fijos). */
    public record Chofer(String nombre, String iniciales, String documento, String telefono, String email,
                         String licencia, String patente) {
    }

    /**
     * Parada de la ruta del chofer: el depósito (regreso) o una entidad con las donaciones que se le dejan.
     * El chofer solo informa si llegó (visitada); si la entrega se recibió lo confirma la entidad beneficiaria.
     */
    public static class ParadaRuta {
        public final String id;
        public final int orden;
        public final String nombre;
        public final String direccion;
        public final boolean deposito;
        /** Descripción de las donaciones que se dejan en la parada (vacía en el depósito). */
        public final List<String> bienes;
        public boolean visitada;
        /** Hora en que el chofer informó la llegada (HH:mm), si ya llegó. */
        public String horaVisita;
        /** El chofer informó que no pasó (queda resuelta, pero no visitada). */
        public boolean omitida;

        public ParadaRuta(String id, int orden, String nombre, String direccion, boolean deposito, List<String> bienes) {
            this.id = id;
            this.orden = orden;
            this.nombre = nombre;
            this.direccion = direccion;
            this.deposito = deposito;
            this.bienes = bienes;
        }

        public String getEtiquetaEstado() {
            if (omitida) return "No pasó";
            return visitada ? "Visitada" : "Pendiente";
        }

        public String getClaseEstado() {
            return visitada && !omitida ? "border-primario-borde bg-primario text-white"
                    : "border-borde-medio bg-fondo-tabla text-tinta-suave";
        }
    }

    /**
     * Ruta asignada al camión de un chofer: paradas en orden, de depósito a depósito.
     * Se cierra cuando el chofer vuelve al depósito e informa si el camión queda disponible.
     */
    public static class RutaChofer {
        public final String id;
        public final java.time.LocalDate fecha;
        public final String patente;
        public final List<ParadaRuta> paradas;
        public boolean iniciada;
        /** True si la ruta viene del servicio de logística (las acciones se le notifican). */
        public boolean real;
        /** Link al tramo actual: de la última parada visitada a la siguiente. */
        public String mapaTramoUrl;
        /** Lo que informó el chofer al volver al depósito (null si todavía no lo informó). */
        public Boolean camionDisponible;
        /** Depósito donde el chofer retira las entregas antes de iniciar el recorrido. */
        public String direccionDeposito;

        public RutaChofer(String id, java.time.LocalDate fecha, String patente, List<ParadaRuta> paradas) {
            this.id = id;
            this.fecha = fecha;
            this.patente = patente;
            this.paradas = paradas;
        }

        /** Próxima parada (las paradas se visitan en orden). Null si ya volvió al depósito. */
        public ParadaRuta getSiguiente() {
            return paradas.stream().filter(p -> !p.visitada).findFirst().orElse(null);
        }

        /** Paradas ya visitadas, en orden (sin una eventual salida del depósito de rutas viejas). */
        public List<ParadaRuta> getVisitadas() {
            return paradas.stream().filter(p -> p.visitada && !(p.deposito && p.orden == 0)).toList();
        }

        /** Paradas en entidades (sin el depósito). */
        public long getCantidadEntidades() {
            return paradas.stream().filter(p -> !p.deposito).count();
        }

        public long getEntidadesVisitadas() {
            return paradas.stream().filter(p -> !p.deposito && p.visitada && !p.omitida).count();
        }

        /** Paradas que quedan después de la siguiente (no se muestran: el chofer solo ve la próxima). */
        public long getRestantesDespuesDeLaSiguiente() {
            long pendientes = paradas.stream().filter(p -> !p.visitada).count();
            return Math.max(0, pendientes - 1);
        }

        /** Volvió al depósito (todas las paradas visitadas). */
        public boolean isFinalizada() {
            return !paradas.isEmpty() && paradas.stream().allMatch(p -> p.visitada);
        }

        public boolean isDisponibilidadInformada() {
            return camionDisponible != null;
        }

        /** Terminada del todo: volvió al depósito e informó la disponibilidad del camión. */
        public boolean isCompletada() {
            return isFinalizada() && isDisponibilidadInformada();
        }

        public String getFechaTexto() {
            return com.ddsi.frontend.panel.DatosPanel.formatear(fecha);
        }
    }

    // ---------- Opciones de formularios (catálogo) ----------

    /** Opción de un select: valor que se envía (id del servicio o nombre en los datos de ejemplo) y texto visible. */
    public static class Opcion {
        public final String valor;
        public final String nombre;
        /** Valor de la opción "padre" (por ejemplo, la subcategoría de un bien), para selects dependientes. */
        public final String padre;
        /** Unidad de conteo (kg, l...) cuando la opción es una subcategoría; null en el resto. */
        public final String unidad;

        public Opcion(String valor, String nombre, String padre) {
            this(valor, nombre, padre, null);
        }

        public Opcion(String valor, String nombre, String padre, String unidad) {
            this.valor = valor;
            this.nombre = nombre;
            this.padre = padre;
            this.unidad = unidad;
        }
    }
}
