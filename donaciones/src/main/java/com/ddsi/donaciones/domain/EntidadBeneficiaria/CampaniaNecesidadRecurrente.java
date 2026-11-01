package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table
public class CampaniaNecesidadRecurrente {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @Enumerated(EnumType.STRING)
    private Periodo periodo;

    @OneToMany(mappedBy = "campaniaRecurrente", cascade = CascadeType.ALL)
    private List<CampaniaNecesidadPeriodo> campanias = new ArrayList<>();

    @Column(length = 100, nullable = false)
    @NotBlank
    private String descripcion;

    @Column
    private Boolean activo;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ID_Campania_Necesidad_Recurrente")
    @Size(min = 1)
    private List<NecesidadBase> necesidadesBase = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "ID_Entidad_Beneficiaria", nullable = false)
    private EntidadBeneficiaria entidadBeneficiaria;


    public CampaniaNecesidadRecurrente() {
    }

    public CampaniaNecesidadRecurrente(Periodo periodo, String descripcion, Boolean activo, List<NecesidadBase> necesidadesBase, EntidadBeneficiaria entidadBeneficiaria) {
        if(periodo==null) throw new UnprocessableEntityException();
        if(descripcion==null) throw new UnprocessableEntityException();
        if(entidadBeneficiaria==null) throw new UnprocessableEntityException();
        this.periodo = periodo;
        this.campanias = new ArrayList<>();
        this.descripcion = descripcion;
        this.activo = activo;
        this.necesidadesBase = necesidadesBase;
        this.entidadBeneficiaria = entidadBeneficiaria;

        crearSiguientePeriodoSiEsNecesario();
    }


    public UUID getUuid() {
        return this.uuid;
    }

    public Periodo getPeriodo() {
        return periodo;
    }

    public List<CampaniaNecesidadPeriodo> getCampanias() {
        return campanias;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Boolean getActivo() {
        return activo;
    }

    public List<NecesidadBase> getNecesidadesBase() {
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

    public void setCampanias(List<CampaniaNecesidadPeriodo> campanias) {
        this.campanias = campanias;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public void setNecesidadesBase(List<NecesidadBase> necesidadesBase) {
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
        CampaniaNecesidadPeriodo nuevaCampania = new CampaniaNecesidadPeriodo(entidadBeneficiaria, descripcion, this.siguienteFechaInicio(), this, necesidadesEfectivas, true);
        nuevaCampania.getNecesidades().forEach(nec -> nec.setCampania(nuevaCampania));
        this.agregarCampania(nuevaCampania);
        entidadBeneficiaria.crearCampaniaNecesidad(nuevaCampania);
    }

    private LocalDate siguienteFechaInicio(){
        if (campanias.isEmpty()) return LocalDate.now();

        CampaniaNecesidadPeriodo ultimaCampania = campanias.getLast();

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
