package com.ddsi.donaciones.dto;

import java.util.List;
import java.util.UUID;

public class NecesidadIndividualDTO {
    private final UUID uuid;
    private final SubcategoriaDTO subcategoria;//que se necesita,ej)sillas,ropa,comida
    private final int cantidadNecesaria;//cuanto se necesita
    private final List<UUID> donaciones;//las donaciones independientes que se van juntando para satisfacer
    private final UUID campaniaUUID;

    public NecesidadIndividualDTO(UUID uuid, SubcategoriaDTO subcategoria, int cantidadNecesaria, UUID campaniaUUID, List<UUID> donaciones) {
        this.uuid = uuid;
        this.subcategoria = subcategoria;
        this.cantidadNecesaria = cantidadNecesaria;
        this.campaniaUUID = campaniaUUID;
        this.donaciones = donaciones;
    }

    public UUID getUuid() {
        return uuid;
    }
    public SubcategoriaDTO getSubcategoria() {
        return subcategoria;
    }
    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }
    public List<UUID> getDonaciones() {
        return donaciones;
    }
    public UUID getCampaniaUUID() {
        return campaniaUUID;
    }
}
