package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.Bien;
import com.ddsi.frontend.client.DonacionesApiDTOs.Categoria;
import com.ddsi.frontend.client.DonacionesApiDTOs.Subcategoria;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.Opcion;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Catálogo de bienes del servicio de donaciones: categorías, subcategorías y bienes.
 * GET /categorias, GET /categorias/{id}/subcategorias y GET /bienes.
 */
@Service
public class CatalogoService {

    /** Catálogo ya resuelto, para no pedir lo mismo varias veces en una misma pantalla. */
    public record Catalogo(Map<Long, Categoria> categorias, Map<Long, Subcategoria> subcategorias, List<Bien> bienes) {

        public String nombreSubcategoria(Long id) {
            Subcategoria s = subcategorias.get(id);
            return s == null ? "Bien" : s.nombre();
        }

        public String nombreCategoria(Long subcategoriaId) {
            Subcategoria s = subcategorias.get(subcategoriaId);
            Categoria c = s == null ? null : categorias.get(s.categoria());
            return c == null ? "Sin categoría" : c.nombre();
        }

        public String cantidad(int cantidad, Long subcategoriaId) {
            Subcategoria s = subcategorias.get(subcategoriaId);
            String unidad = s == null || s.unidadDeConteo() == null ? "" : " " + abreviar(s.unidadDeConteo());
            return cantidad + unidad;
        }

        /** Unidad de conteo del servicio ("Kilogramos", "Litros") con la misma abreviatura que los formularios (kg, l). */
        static String abreviar(String unidad) {
            String u = unidad.trim().toLowerCase();
            if (u.startsWith("kilo") || u.equals("kg") || u.equals("kg.")) return "kg";
            if (u.startsWith("litro") || u.equals("l") || u.equals("l.")) return "l";
            return u;
        }

        /** Tipo de bien de cada categoría (por nombre): "perecedero", "usable" o "normal". */
        public Map<String, String> tiposPorCategoria() {
            Map<String, String> tipos = new LinkedHashMap<>();
            categorias.values().forEach(c -> tipos.put(c.nombre(), tipoDe(c)));
            return tipos;
        }

        /** Mismo criterio que el servicio de donaciones: si es perecedero manda la fecha de vencimiento;
         *  si no, si es usable se indica si está usado; si ninguno de los dos, es un bien normal. */
        static String tipoDe(Categoria c) {
            return c.esPerecedero() ? TIPO_PERECEDERO : c.esUsable() ? TIPO_USABLE : TIPO_NORMAL;
        }

        /** Opciones de subcategoría agrupadas por categoría (para selects categoría > subcategoría). */
        public Map<String, List<Opcion>> opcionesSubcategorias() {
            Map<String, List<Opcion>> opciones = new LinkedHashMap<>();
            categorias.values().forEach(c -> opciones.put(c.nombre(), new ArrayList<>()));
            subcategorias.values().forEach(s -> {
                Categoria c = categorias.get(s.categoria());
                if (c != null) opciones.get(c.nombre()).add(new Opcion(String.valueOf(s.id()), s.nombre(), c.nombre(),
                        s.unidadDeConteo() == null || s.unidadDeConteo().isBlank() ? null
                                : s.unidadDeConteo().trim().toLowerCase(java.util.Locale.ROOT)));
            });
            return opciones;
        }

        /** Bienes con la subcategoría a la que pertenecen (para el select dependiente "Bien"). */
        public List<Opcion> opcionesBienes() {
            return bienes.stream().map(b -> new Opcion(String.valueOf(b.id()), b.descripcion(), String.valueOf(b.subcategoria()))).toList();
        }
    }

    public static final String TIPO_PERECEDERO = "perecedero";
    public static final String TIPO_USABLE = "usable";
    public static final String TIPO_NORMAL = "normal";

    private final DonacionesClient donaciones;

    public CatalogoService(DonacionesClient donaciones) {
        this.donaciones = donaciones;
    }

    public Catalogo cargar() {
        Map<Long, Categoria> categorias = new LinkedHashMap<>();
        Map<Long, Subcategoria> subcategorias = new HashMap<>();
        for (Categoria c : donaciones.categorias()) {
            categorias.put(c.id(), c);
            donaciones.subcategorias(c.id()).forEach(s -> subcategorias.put(s.id(), s));
        }
        return new Catalogo(categorias, subcategorias, donaciones.bienes());
    }

    /** Tipos de los datos de ejemplo (por nombre de categoría). */
    public static Map<String, String> tiposDeEjemplo() {
        Map<String, String> tipos = new LinkedHashMap<>();
        DatosPanel.CATEGORIAS.keySet().forEach(cat -> tipos.put(cat, switch (cat) {
            case "Alimentos" -> TIPO_PERECEDERO;
            case "Indumentaria", "Útiles escolares" -> TIPO_USABLE;
            default -> TIPO_NORMAL;
        }));
        return tipos;
    }

    /** GET /bienes: los bienes del catálogo (sin cargar categorías ni subcategorías). */
    public List<Bien> bienes() {
        return donaciones.bienes();
    }

    /** Opciones de los datos de ejemplo (el valor es el nombre). */
    public static Map<String, List<Opcion>> opcionesDeEjemplo() {
        Map<String, List<Opcion>> opciones = new LinkedHashMap<>();
        DatosPanel.CATEGORIAS.forEach((cat, subs) ->
                opciones.put(cat, subs.stream().map(s -> new Opcion(s, s, cat)).toList()));
        return opciones;
    }
}
