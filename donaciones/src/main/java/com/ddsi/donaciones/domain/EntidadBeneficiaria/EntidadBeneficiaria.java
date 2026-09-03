package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.dto.EntidadBeneficiariaDTO;
import com.ddsi.donaciones.dto.RepresentanteDTO;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Representante.RepresentanteEntidadBeneficiaria;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;

public class EntidadBeneficiaria {

    private String razonSocial;
    private String tipo;
    private String telefono;
    private Direccion direccion;
    private ArrayList<RepresentanteEntidadBeneficiaria> representantes;
    private ArrayList<CampaniaNecesidad> necesidades;
    private int cantidadDeDonacionesDelCuatrimestre;
    private ArrayList<CampaniaNecesidadRecurrente> campañasRecurrentes;

    //Constructor
    public EntidadBeneficiaria(String razonSocial, String tipo, String telefono, Direccion direccion, ArrayList<RepresentanteEntidadBeneficiaria> representantes) {
        if(razonSocial==null) throw new RuntimeException();
        if(tipo==null) throw new RuntimeException();
        if(telefono==null) throw new RuntimeException();
        if(direccion==null) throw new RuntimeException();
        // if(representantes.isEmpty()) throw new RuntimeException(); // Comentado para poder instanciarlo (hay interdependencia recursiva)
        this.razonSocial = razonSocial;
        this.tipo = tipo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.representantes = representantes;
        this.necesidades = new ArrayList<>();
        this.campañasRecurrentes = new ArrayList<>();
        this.cantidadDeDonacionesDelCuatrimestre = 0;
    }

    //Constructor
    public EntidadBeneficiaria(EntidadBeneficiariaDTO dto) {
        this(dto.getRazonSocial(), dto.getTipo(), dto.getTelefono(), dto.getDireccion(), null);
        ArrayList<RepresentanteEntidadBeneficiaria> representantes = dto.getRepresentantes().stream().map(r -> new RepresentanteEntidadBeneficiaria(r.getContacto(), this)).collect(Collectors.toCollection(ArrayList::new));
        this.setRepresentantes(representantes);
    }

    //Getters
    public ArrayList<CampaniaNecesidad> getNecesidades() {
        return necesidades;
    }

    public ArrayList<RepresentanteEntidadBeneficiaria> getRepresentantes() {
        return representantes;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getTipo() {
        return tipo;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public int getCantidadDeDonacionesDelCuatrimestre() {return cantidadDeDonacionesDelCuatrimestre;}

    public ArrayList<CampaniaNecesidad> getNecesidadesPorSubcategoria(Subcategoria subcategoria) { return necesidades.stream()
            .filter(n -> n.necesitaEstaSubcategoria(subcategoria)).collect(Collectors.toCollection(ArrayList::new));}

    //Setters
    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }

    public void setRepresentantes(ArrayList<RepresentanteEntidadBeneficiaria> representantes) {
        this.representantes = representantes;
    }

    public void setNecesidades(ArrayList<CampaniaNecesidad> necesidades) {
        this.necesidades = necesidades;
    }

    public void setCantidadDeDonacionesDelCuatrimestre(int nuevaCantidad) {this.cantidadDeDonacionesDelCuatrimestre = nuevaCantidad;}

    //CRUD de Necesidades
    public void crearCampaniaNecesidad(CampaniaNecesidad campaniaNecesidad){
        necesidades.add(campaniaNecesidad);
    }

    public CampaniaNecesidad obtenerCampaniaNecesidad(UUID uuid) throws NecesidadNotFoundException{
        for (int i = 0; i < necesidades.size(); i++) {
            if (necesidades.get(i).getUuid().equals(uuid)) {
                return necesidades.get(i);
            }
        }
        throw new NecesidadNotFoundException();
    }

    public CampaniaNecesidad eliminarCampaniaNecesidad(UUID uuid) throws NecesidadNotFoundException{
        for (int i = 0; i < necesidades.size(); i++) {
            if (necesidades.get(i).getUuid().equals(uuid)) {
                return necesidades.remove(i);
            }
        }
        throw new NecesidadNotFoundException();
    }

    //Otros
    public void agregarRepresentante(RepresentanteEntidadBeneficiaria representante) {
        representantes.add(representante);
    }

    public void quitarRepresentante(RepresentanteEntidadBeneficiaria representante) {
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

    public ArrayList<CampaniaNecesidadRecurrente> getCampañasRecurrentes() {
        return campañasRecurrentes;
    }

    public CampaniaNecesidadRecurrente getCampañaRecurrente(UUID uuid) throws NecesidadNotFoundException {
        CampaniaNecesidadRecurrente cnr = campañasRecurrentes.stream().filter(c -> c.getUUID().equals(uuid)).findFirst().orElse(null);
        if (cnr == null) throw new NecesidadNotFoundException();
        return cnr;
    }

    public EntidadBeneficiariaDTO toDto() {
        ArrayList<RepresentanteDTO> contactosRepresentantes = representantes.stream().map(r -> new RepresentanteDTO(r.getContacto())).collect(Collectors.toCollection(ArrayList::new));
        return new EntidadBeneficiariaDTO(razonSocial, tipo, telefono, direccion, contactosRepresentantes);
    }

}
