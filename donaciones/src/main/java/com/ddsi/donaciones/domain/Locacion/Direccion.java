package com.ddsi.donaciones.domain.Locacion;

import java.util.UUID;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(
        name = "direccion",
        indexes = {
                @Index(
                        name = "idx_direccion_nombre",
                        columnList = "calle_principal, altura, nro_departamento, id_ciudad"
                )
        }
)
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID uuid;

    @Column(length=25)
    @NotBlank
    private String callePrincipal;

    @Column(length=25)
    private String calleEntre1;

    @Column(length=25)
    private String calleEntre2;

    @Column(length=10)
    private String altura;

    @Column(length=10)
    private String nroDepartamento;

    @Column
    private float latitud;

    @Column
    private float longitud;

    @ManyToOne
    @JoinColumn(name = "ID_Ciudad")
    private Ciudad ciudad;

    public Direccion() {
    }

    public Direccion(String callePrincipal, String calleEntre1, String calleEntre2, String altura, String nroDepartamento, Ciudad ciudad) {
        if(callePrincipal==null) throw new UnprocessableEntityException();
        if(altura==null) throw new UnprocessableEntityException();
        if(ciudad==null) throw new UnprocessableEntityException();
        this.callePrincipal = callePrincipal;
        this.calleEntre1 = calleEntre1;
        this.calleEntre2 = calleEntre2;
        this.altura = altura;
        this.nroDepartamento = nroDepartamento;
        this.ciudad = ciudad;
    }

    //GETTERS
    public UUID getUUID() {
        return this.uuid;
    }

    public String getCallePrincipal() {
        return callePrincipal;
    }

    public String getCalleEntre1() {
        return calleEntre1;
    }

    public String getCalleEntre2() {
        return calleEntre2;
    }

    public String getAltura() {
        return altura;
    }

    public String getNroDepartamento() {
        return nroDepartamento;
    }

    public Ciudad getCiudad() {
        return ciudad;
    }

    //SETTERS
    public void setCallePrincipal(String callePrincipal) {
        this.callePrincipal = callePrincipal;
    }

    public void setCalleEntre1(String calleEntre1) {
        this.calleEntre1 = calleEntre1;
    }

    public void setCalleEntre2(String calleEntre2) {
        this.calleEntre2 = calleEntre2;
    }

    public void setAltura(String altura) {
        this.altura = altura;
    }

    public void setNroDepartamento(String nroDepartamento) {
        this.nroDepartamento = nroDepartamento;
    }

    public void setCiudad(Ciudad ciudad) {
        this.ciudad = ciudad;
    }

    public void setLatitud(float latitud) {
        this.latitud = latitud;
    }

    public void setLongitud(float longitud) {
        this.longitud = longitud;
    }

    public float getLatitud() {
        return latitud;
    }

    public float getLongitud() {
        return longitud;
    }

    //OTROS
    // public String direccion(){
    //     String direccion = this.callePrincipal;
    //
    //     if (altura != null)
    //         direccion += " " + this.altura;
    //     else
    //         direccion += " (Entre " + this.calleEntre1 + " y " + this.calleEntre2 + ")";
    //
    //     if (nroDepartamento != null)
    //         direccion += " (Departamento " + nroDepartamento + ")";
    //
    //     return direccion;
    // }

    // public String direccionCompleta(){
    //     return this.direccion() + ", " + this.ciudad.ubicacionCompleta();
    // }

    public String getDireccionCompleta() {
        return callePrincipal + " " + altura + ", " + ciudad.getNombre() + ", " + ciudad.getProvincia().getPais().getNombre();
    }

}
