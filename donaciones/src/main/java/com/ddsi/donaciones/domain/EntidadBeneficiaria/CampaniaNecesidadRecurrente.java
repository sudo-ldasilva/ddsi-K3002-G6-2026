package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table
public class CampaniaNecesidadRecurrente {

    @Id
    private UUID uuid;

    @Enumerated(EnumType.STRING)
    private Periodo periodo;

    @OneToMany(mappedBy = "campaniaRecurrente")
    private ArrayList<CampaniaNecesidadPeriodo> campanias;

    @Column
    private String descripcion;

    @Column
    private boolean activo;

    @OneToMany
    @JoinColumn(name = "ID_Campania_Necesidad_Recurrente")
    private ArrayList<NecesidadBase> necesidadesBase;

    @ManyToOne
    @JoinColumn(name = "ID_Entidad_Beneficiaria")
    private EntidadBeneficiaria entidadBeneficiaria;


    public CampaniaNecesidadRecurrente() {
    }

    public CampaniaNecesidadRecurrente(Periodo periodo, String descripcion, boolean activo, ArrayList<NecesidadBase> necesidadesBase, EntidadBeneficiaria entidadBeneficiaria) {
        if(periodo==null) throw new RuntimeException();
        if(descripcion==null) throw new RuntimeException();
        if(entidadBeneficiaria==null) throw new RuntimeException();
        this.uuid = UUID.randomUUID();
        this.periodo = periodo;
        this.campanias = new ArrayList<>();
        this.descripcion = descripcion;
        this.activo = activo;
        this.necesidadesBase = necesidadesBase;
        this.entidadBeneficiaria = entidadBeneficiaria;

        crearSiguientePeriodoSiEsNecesario();
    }


    public UUID getUUID() {
        return this.uuid;
    }

    public Periodo getPeriodo() {
        return periodo;
    }

    public ArrayList<CampaniaNecesidadPeriodo> getCampanias() {
        return campanias;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Boolean getActivo() {
        return activo;
    }

    public ArrayList<NecesidadBase> getNecesidadesBase() {
        return necesidadesBase;
    }

    public EntidadBeneficiaria getEntidadBeneficiaria() {
        return entidadBeneficiaria;
    }


    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setPeriodo(Periodo periodo) {
        this.periodo = periodo;
    }

    public void setCampanias(ArrayList<CampaniaNecesidadPeriodo> campanias) {
        this.campanias = campanias;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void setNecesidadesBase(ArrayList<NecesidadBase> necesidadesBase) {
        this.necesidadesBase = necesidadesBase;
    }

    public void setEntidadBeneficiaria(EntidadBeneficiaria entidadBeneficiaria) {
        this.entidadBeneficiaria = entidadBeneficiaria;
    }


    public void agregarCampania(CampaniaNecesidadPeriodo campania) {
        this.campanias.add(campania);
    }

    public void crearSiguientePeriodoSiEsNecesario(){
        if (!activo || !this.seCumplioUltimoPeriodo()) return;

        ArrayList<NecesidadIndividual> necesidadesEfectivas = necesidadesBase.stream().map(nec -> new NecesidadIndividual(nec.getSubcategoria(), nec.getCantidadNecesaria(), null)).collect(Collectors.toCollection(ArrayList::new));
        CampaniaNecesidadPeriodo nuevaCampania = new CampaniaNecesidadPeriodo(entidadBeneficiaria, descripcion, this.siguienteFechaInicio(), this, necesidadesEfectivas);
        nuevaCampania.getNecesidades().forEach(nec -> nec.setCampania(nuevaCampania));
        this.agregarCampania(nuevaCampania);
        entidadBeneficiaria.crearCampaniaNecesidad(nuevaCampania);
    }

    private LocalDate siguienteFechaInicio(){
        if (campanias.size() == 0) return LocalDate.now();

        CampaniaNecesidadPeriodo ultimaCampania = campanias.get(campanias.size()-1);

        LocalDate fechaNueva;
        switch(periodo){
            case ANUAL ->  fechaNueva = ultimaCampania.getFechaInicio().plusYears(1);
            case CUATRIMESTRAL -> fechaNueva = ultimaCampania.getFechaInicio().plusMonths(4);
            case MENSUAL -> fechaNueva = ultimaCampania.getFechaInicio().plusMonths(1);
            case SEMANAL ->  fechaNueva = ultimaCampania.getFechaInicio().plusWeeks(1);
            default ->  fechaNueva = ultimaCampania.getFechaInicio();
        }

        return fechaNueva;
    }

    private boolean seCumplioUltimoPeriodo(){
        LocalDate siguienteFecha = this.siguienteFechaInicio();
        LocalDate now = LocalDate.now();
        return siguienteFecha.isBefore(now) || siguienteFecha.isEqual(now);
    }
}
