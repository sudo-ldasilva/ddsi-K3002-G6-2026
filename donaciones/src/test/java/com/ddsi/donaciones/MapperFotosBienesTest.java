package com.ddsi.donaciones;

import com.ddsi.donaciones.domain.Donacion.Bien;
import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.BienDonadoUsable;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.mapper.Mapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Las fotos de los bienes donados (links de Catbox cargados desde el back) llegan en las respuestas. */
class MapperFotosBienesTest {

    private final Mapper mapper = new Mapper();

    @Test
    void laDonacionIndependienteExponeLasFotosDeSusBienes() {
        Subcategoria ropa = Fixtures.subcategoria(1L, "Ropa", false, true);
        Bien bien = Fixtures.bien(1L, ropa);
        BienDonado conFoto = new BienDonadoUsable(2, bien, " https://files.catbox.moe/abrigo.jpg ", true);
        BienDonado sinFoto = new BienDonadoUsable(1, bien, null, false);
        BienDonado vacia = new BienDonadoUsable(1, bien, "  ", false);
        Donacion donacion = Fixtures.donacion(Fixtures.donante(UUID.randomUUID(), "ana@mail.com"), conFoto, sinFoto, vacia);
        DonacionIndependiente di = Fixtures.independiente(donacion, ropa, null, EstadoDeDonacion.ENTREGADA,
                conFoto, sinFoto, vacia);

        DonacionIndependienteDTO dto = mapper.toDTO(di);

        assertEquals(List.of("https://files.catbox.moe/abrigo.jpg"), dto.getFotos());
    }

    @Test
    void elBienDonadoExponeSuFoto() {
        Bien bien = Fixtures.bien(1L, Fixtures.subcategoria(1L, "Ropa", false, true));
        BienDonado conFoto = new BienDonadoUsable(2, bien, "https://files.catbox.moe/abrigo.jpg", true);

        assertEquals("https://files.catbox.moe/abrigo.jpg", mapper.toDTO(conFoto).getFoto());
    }
}
