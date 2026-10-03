package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Representante.Representante;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;

import jakarta.persistence.*;

@Entity
@Table
public class EntidadBeneficiaria {

    @Id
    private UUID uuid;

    @Column
    private String razonSocial;

    @Column(length=50)
    private String tipo;

    @Column(length=15, unique=true)
    private String telefono;

    @OneToOne
    @JoinColumn(name = "ID_Direccion")
    private Direccion direccion;

    @OneToMany
    @JoinColumn(name = "ID_Entidad_Beneficiaria")
    private ArrayList<Representante> representantes;

    @OneToMany(mappedBy = "entidadBeneficiaria")
    private ArrayList<CampaniaNecesidad> necesidades;

    @Column
    private int cantidadDeDonacionesDelCuatrimestre;

    @OneToMany(mappedBy = "entidadBeneficiaria")
    private ArrayList<CampaniaNecesidadRecurrente> campañasRecurrentes;

    //Constructor
    public EntidadBeneficiaria() {
    }

    public EntidadBeneficiaria(String razonSocial, String tipo, String telefono, Direccion direccion, ArrayList<Representante> representantes) {
        if(razonSocial==null) throw new RuntimeException();
        if(tipo==null) throw new RuntimeException();
        if(telefono==null) throw new RuntimeException();
        if(direccion==null) throw new RuntimeException();
        if(representantes.isEmpty()) throw new RuntimeException();
        this.uuid = UUID.randomUUID();
        this.razonSocial = razonSocial;
        this.tipo = tipo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.representantes = representantes;
        this.necesidades = new ArrayList<>();
        this.campañasRecurrentes = new ArrayList<>();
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

    public ArrayList<Representante> getRepresentantes() {
        return representantes;
    }

    public ArrayList<CampaniaNecesidad> getNecesidades() {
        return necesidades;
    }

    public int getCantidadDeDonacionesDelCuatrimestre() {return cantidadDeDonacionesDelCuatrimestre;}

    public ArrayList<CampaniaNecesidadRecurrente> getCampañasRecurrentes() {
        return campañasRecurrentes;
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

    public void setRepresentantes(ArrayList<Representante> representantes) {
        this.representantes = representantes;
    }

    public void setNecesidades(ArrayList<CampaniaNecesidad> necesidades) {
        this.necesidades = necesidades;
    }

    public void setCantidadDeDonacionesDelCuatrimestre(int nuevaCantidad) {this.cantidadDeDonacionesDelCuatrimestre = nuevaCantidad;}

    public void setCampañasRecurrentes(ArrayList<CampaniaNecesidadRecurrente> campañasRecurrentes) {
        this.campañasRecurrentes = campañasRecurrentes;
    }

    //CRUD de Necesidades
    public void crearCampaniaNecesidad(CampaniaNecesidad campaniaNecesidad){
        necesidades.add(campaniaNecesidad);
    }

    public CampaniaNecesidad obtenerCampaniaNecesidad(UUID uuid) {
        for (int i = 0; i < necesidades.size(); i++) {
            if (necesidades.get(i).getUuid().equals(uuid)) {
                return necesidades.get(i);
            }
        }
        System.out.println("La entidad no encontro la campaña");
        throw new NecesidadNotFoundException();
    }

    public CampaniaNecesidad eliminarCampaniaNecesidad(UUID uuid) {
        for (int i = 0; i < necesidades.size(); i++) {
            if (necesidades.get(i).getUuid().equals(uuid)) {
                return necesidades.remove(i);
            }
        }
        throw new NecesidadNotFoundException();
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

    public void agregarCampañaRecurrente(CampaniaNecesidadRecurrente cnr) {
        campañasRecurrentes.add(cnr);
    }

    public CampaniaNecesidadRecurrente getCampañaRecurrente(UUID uuid) {
        CampaniaNecesidadRecurrente cnr = campañasRecurrentes.stream().filter(c -> c.getUUID().equals(uuid)).findFirst().orElse(null);
        if (cnr == null) throw new NecesidadNotFoundException();
        return cnr;
    }

    public ArrayList<CampaniaNecesidad> getNecesidadesPorSubcategoria(Subcategoria subcategoria) { return necesidades.stream()
            .filter(n -> n.necesitaEstaSubcategoria(subcategoria)).collect(Collectors.toCollection(ArrayList::new));}

}
