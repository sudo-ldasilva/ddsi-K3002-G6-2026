package com.ddsi.frontend.controller;

import com.ddsi.frontend.service.AdminPanelService;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Validación de los formularios de "Registrar usuario". Cada método devuelve los errores por campo
 * (nombre del campo del formulario -> mensaje), en el orden en que aparecen; vacío si todo está bien.
 * Los largos máximos son los de las columnas de los servicios (donaciones), para que un dato largo
 * se marque en el campo en lugar de terminar en un error del servicio.
 */
final class ValidacionRegistro {

    private ValidacionRegistro() { }

    static final String OBLIGATORIO = "Este campo es obligatorio.";
    /** Campos del email de cada representante de una entidad: representante0, representante1, ... */
    static final String PREFIJO_REPRESENTANTE = "representante";
    static final int MAX_REPRESENTANTES = 5;
    private static final String EMAIL = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";
    private static final List<String> TIPOS_DOCUMENTO = List.of("DNI", "CUIL", "CUIT", "OTRO");
    private static final List<String> GENEROS = List.of("FEMENINO", "MASCULINO", "NOBINARIO", "OTRO");

    // ---------- Donante ----------

    static Map<String, String> donante(Map<String, String> f) {
        Map<String, String> e = new LinkedHashMap<>();
        String tipo = f.get("tipo");
        boolean humana = AdminPanelService.HUMANA.equals(tipo);
        boolean juridica = AdminPanelService.JURIDICA.equals(tipo);
        if (!humana && !juridica) {
            e.put("tipo", "Elegí persona humana o persona jurídica.");
            return e;
        }
        String tipoDocumento = humana ? valor(f, "tipoDocumento") : "CUIT";
        if (humana && !TIPOS_DOCUMENTO.contains(tipoDocumento)) e.put("tipoDocumento", "Elegí un tipo de documento.");
        else documento(e, "documento", tipoDocumento, f.get("documento"));

        if (humana) {
            obligatorio(e, f, "nombre");
            obligatorio(e, f, "apellido");
            if (!e.containsKey("nombre") && !e.containsKey("apellido")
                    && (valor(f, "nombre") + " " + valor(f, "apellido")).length() > 40) {
                e.put("apellido", "El nombre y el apellido juntos pueden tener hasta 40 caracteres.");
            }
            edad(e, f.get("edad"));
            if (vacio(f.get("genero"))) e.put("genero", "Elegí una opción.");
            else if (!GENEROS.contains(f.get("genero"))) e.put("genero", "Elegí una opción de la lista.");
        } else {
            largo(e, f, "nombre", 100);
            if (!AdminPanelService.TIPOS_JURIDICA.contains(valor(f, "tipoJuridica"))) e.put("tipoJuridica", "Elegí una opción de la lista.");
            if (valor(f, "rubro").length() > 20) e.put("rubro", "Puede tener como máximo 20 caracteres.");
        }
        email(e, "email", f.get("email"));
        telefono(e, "telefono", f.get("codigoPais"), f.get("telefono"), 0);
        if (humana) direccion(e, f, false);
        return e;
    }

    // ---------- Entidad beneficiaria ----------

    static Map<String, String> entidad(Map<String, String> f) {
        Map<String, String> e = new LinkedHashMap<>();
        largo(e, f, "razonSocial", 30);
        largo(e, f, "tipoEntidad", 30);
        representantes(e, f);
        // El teléfono de la entidad se guarda junto con el código de país, en una columna de 15 caracteres.
        telefono(e, "telefono", f.get("codigoPais"), f.get("telefono"), 15);
        direccion(e, f, true);
        return e;
    }

    // ---------- Chofer ----------

    static Map<String, String> chofer(Map<String, String> f) {
        Map<String, String> e = new LinkedHashMap<>();
        largo(e, f, "nombre", 100);
        email(e, "email", f.get("email"));
        if (vacio(f.get("patente"))) e.put("patente", "Elegí el camión que va a manejar el chofer.");
        return e;
    }

    // ---------- Normalización ----------

    /** Número de documento sin puntos, guiones ni espacios (DNI, CUIL y CUIT); "OTRO" se deja como se escribió. */
    static String documentoNormalizado(String tipoDocumento, String documento) {
        if (documento == null) return null;
        return "OTRO".equals(tipoDocumento) ? documento.trim() : documento.replaceAll("[\\s.\\-]", "");
    }

    /** Solo los dígitos del teléfono escrito (sin espacios, guiones ni paréntesis). */
    static String digitosTelefono(String telefono) {
        return telefono == null ? "" : telefono.replaceAll("[\\s\\-().]", "");
    }

    // ---------- Reglas ----------

    private static void documento(Map<String, String> e, String campo, String tipo, String valor) {
        if (vacio(valor)) { e.put(campo, OBLIGATORIO); return; }
        String numero = documentoNormalizado(tipo, valor);
        switch (tipo) {
            case "DNI" -> { if (!numero.matches("\\d{7,8}")) e.put(campo, "El DNI tiene que tener 7 u 8 números."); }
            case "CUIL", "CUIT" -> { if (!numero.matches("\\d{11}")) e.put(campo, "El " + tipo + " tiene que tener 11 números (sin guiones)."); }
            default -> { if (numero.length() > 20) e.put(campo, "Puede tener como máximo 20 caracteres."); }
        }
    }

    private static void edad(Map<String, String> e, String valor) {
        if (vacio(valor)) { e.put("edad", OBLIGATORIO); return; }
        try {
            int edad = Integer.parseInt(valor.trim());
            if (edad < 18 || edad > 120) e.put("edad", "La edad tiene que estar entre 18 y 120 años.");
        } catch (NumberFormatException ex) {
            e.put("edad", "Ingresá la edad en números.");
        }
    }

    private static void email(Map<String, String> e, String campo, String valor) {
        if (vacio(valor)) e.put(campo, OBLIGATORIO);
        else if (valor.trim().length() > 100) e.put(campo, "Puede tener como máximo 100 caracteres.");
        else if (!valor.trim().matches(EMAIL)) e.put(campo, "Ingresá un email válido, como nombre@correo.com.");
    }

    /** Cada representante tiene un email válido, distinto de los demás; hay al menos uno y como máximo MAX_REPRESENTANTES. */
    private static void representantes(Map<String, String> e, Map<String, String> f) {
        List<Map.Entry<String, String>> representantes = representantes(f);
        if (representantes.isEmpty()) {
            e.put(PREFIJO_REPRESENTANTE + 0, "Cargá el email de al menos un representante.");
            return;
        }
        Set<String> cargados = new HashSet<>();
        for (Map.Entry<String, String> r : representantes) {
            email(e, r.getKey(), r.getValue());
            if (!e.containsKey(r.getKey()) && !cargados.add(r.getValue().trim().toLowerCase(Locale.ROOT))) {
                e.put(r.getKey(), "Este email ya está cargado en otro representante.");
            }
        }
        if (representantes.size() > MAX_REPRESENTANTES) {
            e.putIfAbsent(representantes.get(representantes.size() - 1).getKey(),
                    "Podés cargar hasta " + MAX_REPRESENTANTES + " representantes.");
        }
    }

    /**
     * Los campos de representantes del formulario (representante0, representante1, ...) con su email, en el orden
     * de su número. Los números no tienen por qué ser consecutivos: el formulario permite quitar filas.
     */
    static List<Map.Entry<String, String>> representantes(Map<String, String> f) {
        return f.entrySet().stream()
                .filter(c -> c.getKey().matches(PREFIJO_REPRESENTANTE + "\\d{1,3}"))
                .sorted(Comparator.comparingInt(c -> Integer.parseInt(c.getKey().substring(PREFIJO_REPRESENTANTE.length()))))
                .map(c -> Map.entry(c.getKey(), c.getValue() == null ? "" : c.getValue()))
                .toList();
    }

    /** Los emails de los representantes, sin espacios y en el orden del formulario. */
    static List<String> emailsRepresentantes(Map<String, String> f) {
        return representantes(f).stream().map(r -> r.getValue().trim()).toList();
    }

    /** maximoConCodigo: largo máximo del código de país más el número (0 = sin límite propio). */
    private static void telefono(Map<String, String> e, String campo, String codigoPais, String valor, int maximoConCodigo) {
        if (vacio(valor)) { e.put(campo, OBLIGATORIO); return; }
        String digitos = digitosTelefono(valor);
        if (!digitos.matches("\\d{6,13}")) {
            e.put(campo, "Ingresá solo números (entre 6 y 13), sin el código de país.");
        } else if (maximoConCodigo > 0 && ((codigoPais == null ? "" : codigoPais.trim()) + digitos).length() > maximoConCodigo) {
            e.put(campo, "El teléfono, con el código de país, puede tener como máximo " + maximoConCodigo + " caracteres.");
        }
    }

    private static void direccion(Map<String, String> e, Map<String, String> f, boolean conEntreCalles) {
        largo(e, f, "calle", 40);
        largo(e, f, "altura", 10);
        if (conEntreCalles) {
            if (valor(f, "entreCalle1").length() > 40) e.put("entreCalle1", "Puede tener como máximo 40 caracteres.");
            if (valor(f, "entreCalle2").length() > 40) e.put("entreCalle2", "Puede tener como máximo 40 caracteres.");
            if (valor(f, "departamento").length() > 10) e.put("departamento", "Puede tener como máximo 10 caracteres.");
        }
        if (vacio(f.get("pais"))) e.put("pais", "Elegí un país.");
        if (vacio(f.get("provincia"))) e.put("provincia", "Elegí una provincia.");
        if (vacio(f.get("ciudad"))) e.put("ciudad", "Elegí una ciudad.");
        else if (!f.get("ciudad").matches("\\d+")) e.put("ciudad", "Elegí una ciudad de la lista.");
    }

    private static void obligatorio(Map<String, String> e, Map<String, String> f, String campo) {
        if (vacio(f.get(campo))) e.put(campo, OBLIGATORIO);
    }

    private static void largo(Map<String, String> e, Map<String, String> f, String campo, int maximo) {
        if (vacio(f.get(campo))) e.put(campo, OBLIGATORIO);
        else if (valor(f, campo).length() > maximo) e.put(campo, "Puede tener como máximo " + maximo + " caracteres.");
    }

    static String valor(Map<String, String> f, String campo) {
        String v = f.get(campo);
        return v == null ? "" : v.trim();
    }

    static boolean vacio(String v) {
        return v == null || v.isBlank();
    }
}
