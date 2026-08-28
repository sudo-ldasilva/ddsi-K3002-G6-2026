package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.dto.CampaniaNecesidadRecurrenteDTO;
import com.ddsi.donaciones.dto.NecesidadBaseDTO;

public class CampaniaNecesidadRecurrente {
    private UUID uuid;
    private Periodo periodo;
    private ArrayList<CampaniaNecesidadPeriodo> campanias;
    private String descripcion;
    private boolean activo;
    private ArrayList<NecesidadBase> necesidadesBase;
    private EntidadBeneficiaria entidadBeneficiaria;

    public CampaniaNecesidadRecurrente(CampaniaNecesidadRecurrenteDTO dto, EntidadBeneficiaria eb) throws Exception {
        ArrayList<NecesidadBase> necesidades = new ArrayList<>();

        for (NecesidadBaseDTO nb : dto.getNecesidadesBase()) {
            necesidades.add(new NecesidadBase(nb));
        }

        this.campanias = null;
        this(
            dto.getPeriodo(),
            dto.getDescripcion(),
            dto.getActivo(),
            necesidades,
            eb
        );
    }

    public CampaniaNecesidadRecurrente(Periodo periodo, String descripcion, boolean activo, ArrayList<NecesidadBase> necesidadesBase, EntidadBeneficiaria entidadBeneficiaria) /* throws Exception */ {
        // if(periodo==null) throw new Exception();
        // if(descripcion==null) throw new Exception();
        // if(necesidadesBase.size()==0) throw new Exception();
        // if(entidadBeneficiaria==null) throw new Exception();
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
    public void setPeriodo(Periodo periodo) {
        this.periodo = periodo;
    }

    public ArrayList<CampaniaNecesidadPeriodo> getCampanias() {
        return campanias;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void agregarCampania(CampaniaNecesidadPeriodo campania) {
        this.campanias.add(campania);
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public void crearSiguientePeriodoSiEsNecesario(){
        if (!activo || !this.seCumplioUltimoPeriodo()) return;

        ArrayList<NecesidadIndividual> necesidadesEfectivas = necesidadesBase.stream().map(nec -> new NecesidadIndividual(nec.getBien(), nec.getCantidadNecesaria(), null)).collect(Collectors.toCollection(ArrayList::new));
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

    /*
    private void asignarFinal(Periodo periodo){
        switch(periodo){
            case ANUAL:
                this.fechaFinal = inicio.plusYears(1);
                break;
            case CUATRIMESTRAL:
                this.fechaFinal = inicio.plusMonths(4);
                break;
            case MENSUAL:
                this.fechaFinal= inicio.plusMonths(1);
                break;
            case SEMANAL:
                this.fechaFinal = inicio.plusWeeks(1);
                break;
        }
    }
    public void alargarCampaña() {
        switch (periodo) {
            case ANUAL:
                this.fechaFinal = fechaFinal.plusYears(1);
                break;
            case CUATRIMESTRAL:
                this.fechaFinal = fechaFinal.plusMonths(4);
                break;
            case MENSUAL:
                this.fechaFinal = fechaFinal.plusMonths(1);
                break;
            case SEMANAL:
                this.fechaFinal = fechaFinal.plusWeeks(1);
                break;
        }
    }
    public void resetearCampaña(){
        for (NecesidadIndividual necesidad : necesidades) {
            necesidad.reiniciar();
        }
        this.inicio = LocalDate.now();
        asignarFinal(periodo);
    }
     */

    public CampaniaNecesidadRecurrenteDTO toDto() {
    // public CampaniaNecesidadRecurrenteDTO(UUID uuid, Periodo periodo, ArrayList<CampaniaNecesidadDTO> campanias, String descripcion, boolean activo, ArrayList<NecesidadBaseDTO> necesidadesBase) /* throws Exception */ {
        return new CampaniaNecesidadRecurrenteDTO(
            uuid,
            periodo,
            campanias.stream().map(c -> c.toDTO()).collect(Collectors.toCollection(ArrayList::new)),
            descripcion,
            activo,
            necesidadesBase.stream().map(nb -> nb.toDto()).collect(Collectors.toCollection(ArrayList::new))
        );
    }
}
