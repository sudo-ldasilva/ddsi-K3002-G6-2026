package com.ddsi.donaciones.domain.Donante;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"tipoDocumento", "numeroDocumento"})})
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TipoDocumento tipoDocumento;

    @Column(length = 20)
    private String numeroDocumento;


    public Documento() {
    }

    public Documento(TipoDocumento tipoDocumento, String numeroDocumento) {
        if(tipoDocumento==null) throw new UnprocessableEntityException();
        if(numeroDocumento==null) throw new UnprocessableEntityException();
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
    }


    public long getId() {
        return id;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public TipoDocumento getTipoDocumento() { return tipoDocumento; }


    public void setId(long id) {
        this.id = id;
    }

    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

}
