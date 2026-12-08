package com.ddsi.logistica;

import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.dto.ParadaDTO;
import com.ddsi.logistica.dto.RutaDTO;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contrato JSON con el front y con Donaciones (RabbitMQ): el identificador viaja siempre como "uuid".
 * Con Jackson 3 un getter getUUID() sin @JsonProperty("uuid") sale como "UUID" y el otro lado lo recibe null.
 */
class ContratoJsonUuidTest {

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private void assertUuidEnMinuscula(Object dto) {
        String json = mapper.writeValueAsString(dto);
        assertTrue(json.contains("\"uuid\":\"" + id + "\""), json);
        assertFalse(json.contains("\"UUID\""), json);
    }

    @Test
    void rutasParadasYEntregasSalenConUuid() {
        assertUuidEnMinuscula(new RutaDTO(id, new ArrayList<>(), null, LocalDate.now()));
        assertUuidEnMinuscula(new ParadaDTO(id, new ArrayList<>(), null, null));
        assertUuidEnMinuscula(new EntregaDTO(id, List.of(), "Entidad", null, null, null, null, 1, 1, Estado.PENDIENTE, null));
        assertUuidEnMinuscula(new DonacionIndependiente(id, 1, 1, null, null, "Entidad", null, null));
    }

    @Test
    void elPedidoDeRutasDeDonacionesConservaElUuid() {
        // Así lo publica donaciones (DonacionIndependienteLogisticaDTO.getUuid)
        String json = "[{\"uuid\":\"" + id + "\",\"peso\":2.5,\"volumen\":1.0,\"razonSocial\":\"Entidad\"}]";

        DonacionIndependienteDTO[] recibidas = mapper.readValue(json, DonacionIndependienteDTO[].class);

        assertEquals(id, recibidas[0].getUUID());
    }
}
