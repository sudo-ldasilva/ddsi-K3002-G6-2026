package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table
public class EntidadBeneficiaria {

    @Id
    private UUID uuid;

    @Column(length = 30, nullable = false)
    @NotBlank
    private String razonSocial;

    @Column(length=30,  nullable = false)
    @NotBlank
    private String tipo;

    @Column(length=15, unique=true, nullable = false)
    @NotBlank
    private String telefono;

    @Embedded
    private Direccion direccion;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ID_Entidad_Beneficiaria")
    private List<Representante> representantes = new ArrayList<>();

    @OneToMany(mappedBy = "entidadBeneficiaria")
    private List<CampaniaNecesidad> necesidades = new ArrayList<>();

    @Column(nullable = false)
    @Min(0)
    private int cantidadDeDonacionesDelCuatrimestre;

    @OneToMany(mappedBy = "entidadBeneficiaria")
    private List<CampaniaNecesidadRecurrente> campaniasRecurrentes = new ArrayList<>();

    //Constructor
    public EntidadBeneficiaria() {
    }

    public EntidadBeneficiaria(String razonSocial, String tipo, String telefono, Direccion direccion, List<Representante> representantes) {
        if(razonSocial==null) throw new UnprocessableEntityException();
        if(tipo==null) throw new UnprocessableEntityException();
        if(telefono==null) throw new UnprocessableEntityException();
        if(direccion==null) throw new UnprocessableEntityException();
        if(representantes.isEmpty()) throw new UnprocessableEntityException();
        this.uuid = UUID.randomUUID();
        this.razonSocial = razonSocial;
        this.tipo = tipo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.representantes = representantes;
        this.necesidades = new ArrayList<>();
        this.campaniasRecurrentes = new ArrayList<>();
        this.cantidadDeDonacionesDelCuatrimestre = 0;
    }

    //Getters
    public UUID getUuid() {
        return uuid;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String getTipo() {
        return tipo;
    }

    public String getTelefono() {
        return telefono;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public List<Representante> getRepresentantes() {
        return representantes;
    }

    public List<CampaniaNecesidad> getNecesidades() {
        return necesidades;
    }

    public int getCantidadDeDonacionesDelCuatrimestre() {return cantidadDeDonacionesDelCuatrimestre;}

    public List<CampaniaNecesidadRecurrente> getCampaniasRecurrentes() {
        return campaniasRecurrentes;
    }

    //Setters
    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }

    public void setRepresentantes(List<Representante> representantes) {
        this.representantes = representantes;
    }

    public void setNecesidades(List<CampaniaNecesidad> necesidades) {
        this.necesidades = necesidades;
    }

    public void setCantidadDeDonacionesDelCuatrimestre(int nuevaCantidad) {this.cantidadDeDonacionesDelCuatrimestre = nuevaCantidad;}

    public void setCampaniasRecurrentes(List<CampaniaNecesidadRecurrente> campaniasRecurrentes) {
        this.campaniasRecurrentes = campaniasRecurrentes;
    }

    //CRUD de Necesidades
    public void crearCampaniaNecesidad(CampaniaNecesidad campaniaNecesidad){
        necesidades.add(campaniaNecesidad);
    }

    public CampaniaNecesidad obtenerCampaniaNecesidad(UUID uuid) {
        for (CampaniaNecesidad necesidad : necesidades) {
            if (necesidad.getUuid().equals(uuid)) {
                return necesidad;
            }
        }
        throw new NecesidadNotFoundException();
    }

    public CampaniaNecesidad eliminarCampaniaNecesidad(UUID uuid) {
        for (int i = 0; i < necesidades.size(); i++) {
            if (necesidades.get(i).getUuid().equals(uuid)) {
                necesidades.get(i).setActivo(false);
                return necesidades.get(i);
            }
        }
        return null;
    }

    //Otros
    public void agregarRepresentante(Representante representante) {
        representantes.add(representante);
    }

    public void quitarRepresentante(Representante representante) {
        representantes.remove(representante);
    }

    public void sumarDonacionCuatrimestral() {
        this.cantidadDeDonacionesDelCuatrimestre++;
    }

    public boolean necesitaEstaSubcategoria(Subcategoria subcategoria){
        return necesidades.stream().anyMatch(n -> n.necesitaEstaSubcategoria(subcategoria));
    }

    public void agregarCampaniaRecurrente(CampaniaNecesidadRecurrente cnr) {
        campaniasRecurrentes.add(cnr);
    }

    public CampaniaNecesidadRecurrente getCampaniaRecurrente(UUID uuid) {
        CampaniaNecesidadRecurrente cnr = campaniasRecurrentes.stream().filter(c -> c.getUUID().equals(uuid)).findFirst().orElse(null);
        if (cnr == null) throw new NecesidadNotFoundException();
        return cnr;
    }

    public List<CampaniaNecesidad> getNecesidadesPorSubcategoria(Subcategoria subcategoria) { return necesidades.stream()
            .filter(n ->n.isActivo() && n.necesitaEstaSubcategoria(subcategoria)).toList();}

}
