package com.ddsi.frontend.client;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Respuestas y pedidos del servicio de donaciones (solo los campos que usa el frontend).
 * Reflejan los DTO de com.ddsi.donaciones.dto y los ejemplos de la colección de Bruno.
 */
public final class DonacionesApiDTOs {

    private DonacionesApiDTOs() {
    }

    // ---------- Respuestas ----------

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DonacionIndependiente(UUID uuid, Long subcategoria, UUID donante, int cantidadBienes,
                                        String estadoActual, LocalDate fecha, Comprobante comprobante,
                                        UUID necesidad, UUID donacion, List<String> fotos,
                                        List<CambioDeEstado> historial) {
        /** Sin historial (respuestas que no lo traen): los paneles usan solo las fechas que sí conocen. */
        public DonacionIndependiente(UUID uuid, Long subcategoria, UUID donante, int cantidadBienes,
                                     String estadoActual, LocalDate fecha, Comprobante comprobante,
                                     UUID necesidad, UUID donacion, List<String> fotos) {
            this(uuid, subcategoria, donante, cantidadBienes, estadoActual, fecha, comprobante, necesidad, donacion, fotos, null);
        }
    }

    /** Un estado por el que pasó la donación y la fecha y hora reales en que empezó. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CambioDeEstado(String estado, LocalDateTime fechaInicio) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Comprobante(Long id, LocalDateTime fechaHora, String camion, List<String> fotos) {
    }

    /** GET /donaciones: donación completa (con todos sus bienes). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Donacion(UUID uuid, UUID direccionDeposito, UUID donante, String descripcion,
                           List<BienDonado> bienes, Boolean fueSegmentada, LocalDate fecha) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record BienDonado(int cantidad, Long bien, LocalDate fechaVencimiento, Boolean esUsado) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Bien(Long id, String descripcion, String foto, Long subcategoria, double peso, double volumen) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Categoria(Long id, String nombre, boolean esPerecedero, boolean esUsable) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Subcategoria(Long id, String nombre, String unidadDeConteo, Long categoria) {
    }

    /** GET /entidadesBeneficiarias y /entidadesBeneficiarias/{uuid} (EntidadBeneficiariaResponseDTO: el id llega como "uuid"). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EntidadBeneficiaria(@JsonAlias("uuid") UUID id, String razonSocial, String tipo, String telefono, UUID direccion,
                                      List<RepresentanteApi> representantes) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RepresentanteApi(ContactoApi contacto) {
    }

    /** Contacto del servicio de donaciones: tipoContacto MAIL, SMS, WHATSAPP o TELEFONO. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ContactoApi(String direccion, String tipoContacto) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CampaniaNecesidad(UUID uuid, String tipo, List<NecesidadIndividual> necesidades, String descripcion,
                                    LocalDate fechaInicio, String situacionExcepcional, UUID entidadBeneficiaria,
                                    UUID campaniaRecurrente) {
        /** tipo "Periodo": la crea una campaña recurrente en cada período. "Extraordinaria": se carga una sola vez. */
        public boolean esDePeriodo() {
            return "Periodo".equals(tipo);
        }
    }

    /** GET /entidadesBeneficiarias/{uuid}/necesidadesRecurrentes y /campaniasNecesidadRecurrente/{uuid} */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CampaniaRecurrente(UUID uuid, String periodo, List<UUID> campanias, String descripcion, Boolean activo,
                                     List<NecesidadPedido> necesidadesBase, UUID entidadBeneficiaria) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record NecesidadIndividual(UUID uuid, Long subcategoria, int cantidadNecesaria, List<UUID> donaciones) {
    }

    /** GET /rankingNecesidades/{donación}: campañas sugeridas por cada algoritmo, en orden. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ranking(String algoritmo, List<CampaniaNecesidad> necesidades) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Documento(String tipoDocumento, String numeroDocumento) {
    }

    /** GET /donantes: persona humana (nombreYApellido) o jurídica (razonSocial). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DonanteApi(UUID uuid, String mail, Documento documento, String tipo,
                             String nombreYApellido, String razonSocial) {
        @com.fasterxml.jackson.annotation.JsonIgnore
        public String getNombre() {
            if (nombreYApellido != null && !nombreYApellido.isBlank()) return nombreYApellido;
            if (razonSocial != null && !razonSocial.isBlank()) return razonSocial;
            return mail;
        }

        @com.fasterxml.jackson.annotation.JsonIgnore
        public boolean esJuridica() {
            return razonSocial != null || (tipo != null && tipo.toLowerCase().startsWith("jur"));
        }

        @com.fasterxml.jackson.annotation.JsonIgnore
        public String getDocumentoTexto() {
            return documento == null ? "" : documento.tipoDocumento() + " " + documento.numeroDocumento();
        }
    }

    /** GET /donantes/{uuid}: detalle (persona humana expone nombreYApellido y direccion; donanteDesde = fecha de alta). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DonanteDetalle(UUID uuid, String mail, Documento documento, String tipo,
                                 String nombreYApellido, String razonSocial, UUID direccion, LocalDate donanteDesde) {
        @com.fasterxml.jackson.annotation.JsonIgnore
        public String getNombre() {
            if (nombreYApellido != null && !nombreYApellido.isBlank()) return nombreYApellido;
            if (razonSocial != null && !razonSocial.isBlank()) return razonSocial;
            return mail;
        }

        @com.fasterxml.jackson.annotation.JsonIgnore
        public String getDocumentoTexto() {
            return documento == null ? "" : (documento.tipoDocumento() + " " + documento.numeroDocumento()).trim();
        }
    }

    /** GET /donantes/{uuid}/contactos */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Contacto(Long id, String direccion, String tipoContacto) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Direccion(UUID uuid, String callePrincipal, String calleEntre1, String calleEntre2, String altura,
                            String nroDepartamento, Long ciudadId) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Pais(Integer id, String nombre) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Provincia(Long id, String nombre) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ciudad(Long id, String nombre, Provincia provincia) {
    }

    // ---------- Pedidos ----------

    public record DireccionPedido(String callePrincipal, String calleEntre1, String calleEntre2, String altura,
                                  String nroDepartamento, Long ciudadId) {
    }

    public record DocumentoPedido(String tipoDocumento, String numeroDocumento) {
    }

    /** POST /donantes/humanos */
    public record PersonaHumanaPedido(String mail, DocumentoPedido documento, String nombreYApellido, Integer edad,
                                      String genero, String tipo, DireccionPedido direccion) {
    }

    public record ContactoPedido(String direccion, String tipoContacto) {
    }

    public record RepresentantePedido(ContactoPedido contacto) {
    }

    /** POST /entidadesBeneficiarias (EntidadBeneficiariaRequestDTO). El mail del representante es el de su usuario. */
    public record EntidadBeneficiariaPedido(String razonSocial, String tipo, String telefono, DireccionPedido direccion,
                                            List<RepresentantePedido> representantes) {
    }

    /** POST /donantes/juridicos */
    public record PersonaJuridicaPedido(String mail, DocumentoPedido documento, String razonSocial,
                                        String tipoPersonaJuridica, String tipo, String rubro,
                                        List<RepresentantePedido> representantes) {
    }

    /** Un bien de POST /donaciones. foto es el link (Catbox) de la única foto del bien; null si no se cargó. */
    public record BienDonadoPedido(int cantidad, Long bien, LocalDate fechaVencimiento, Boolean esUsado, String foto) {
    }

    /** POST /donaciones */
    public record DonacionPedido(DireccionPedido direccionDeposito, UUID donante, String descripcion,
                                 List<BienDonadoPedido> bienes) {
    }

    public record NecesidadPedido(Long subcategoria, int cantidadNecesaria) {
    }

    /** POST /entidadesBeneficiarias/{uuid}/necesidadesExtraordinarias */
    public record CampaniaPedido(List<NecesidadPedido> necesidades, String descripcion, String situacionExcepcional) {
    }

    /**
     * POST /entidadesBeneficiarias/{uuid}/necesidadesRecurrentes y PUT /campaniasNecesidadRecurrente/{uuid}.
     * periodo: SEMANAL | MENSUAL | CUATRIMESTRAL | ANUAL (enum Periodo del servicio de donaciones).
     */
    public record CampaniaRecurrentePedido(String periodo, String descripcion, List<NecesidadPedido> necesidadesBase,
                                           Boolean activo) {
    }
}