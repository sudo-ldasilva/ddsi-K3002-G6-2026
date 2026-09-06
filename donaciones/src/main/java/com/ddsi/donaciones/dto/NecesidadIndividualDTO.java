package com.ddsi.donaciones.dto;

import java.util.ArrayList;
import java.util.UUID;

public class NecesidadIndividualDTO {
    private UUID uuid;
    private SubcategoriaDTO subcategoria;//que se necesita,ej)sillas,ropa,comida
    private int cantidadNecesaria;//cuanto se necesita
    private ArrayList<DonacionIndependienteDTO> donaciones;//las donaciones independientes que se van juntando para satisfacer
    private UUID campaniaUUID;

    public NecesidadIndividualDTO() {}

    public NecesidadIndividualDTO(UUID uuid, SubcategoriaDTO subcategoria, int cantidadNecesaria, UUID campaniaUUID, ArrayList<DonacionIndependienteDTO> donaciones) {
        this.uuid = uuid;
        this.subcategoria = subcategoria;
        this.cantidadNecesaria = cantidadNecesaria;
        this.campaniaUUID = campaniaUUID;
        this.donaciones = donaciones;
    }

    public UUID getUuid() {
        return uuid;
    };
    public SubcategoriaDTO getSubcategoria() {
        return subcategoria;
    }
    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }
    public ArrayList<DonacionIndependienteDTO> getDonaciones() {
        return donaciones;
    }
    public UUID getCampaniaUUID() {
        return campaniaUUID;
    }
}
