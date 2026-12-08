package com.ddsi.incentivos;

import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.dto.DonanteResponseDTO;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contrato JSON con el front y n8n: el donante viaja con "uuid" y su categoría con la lista de misiones
 * ("misionesACompletar") y la siguiente ("categoriaSiguiente"), que el panel de incentivos necesita.
 */
class ContratoJsonUuidTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void elDonanteSaleConUuidYSuCategoriaConLasMisiones() {
        UUID id = UUID.fromString("22222222-2222-2222-2222-222222222222");
        Categoria siguiente = new Categoria("Plata", new ArrayList<>(), null);
        Categoria actual = new Categoria("Bronce", new ArrayList<>(), siguiente);

        String json = mapper.writeValueAsString(new DonanteResponseDTO(id, "Ana", actual, 0, List.of(), true));

        assertTrue(json.contains("\"uuid\":\"" + id + "\""), json);
        assertFalse(json.contains("\"UUID\""), json);
        assertTrue(json.contains("\"misionesACompletar\""), json);
        assertTrue(json.contains("\"categoriaSiguiente\":{"), json);
        assertFalse(json.contains("\"siguiente\""), json);
    }

    @Test
    void lasInsigniasNoSalenConUUID() {
        assertFalse(mapper.writeValueAsString(new Insignia()).contains("\"UUID\""));
    }
}
