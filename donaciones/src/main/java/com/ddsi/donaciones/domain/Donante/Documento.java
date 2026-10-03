package com.ddsi.donaciones.domain.Donante;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"tipoDocumento", "documento"})})
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Enumerated(EnumType.STRING)
    private TipoDocumento tipoDocumento;

    @Column
    private String documento;


    public Documento() {
    }

    public Documento(TipoDocumento tipoDocumento, String documento) {
        if(tipoDocumento==null) throw new RuntimeException();
        if(documento==null) throw new RuntimeException();
        this.tipoDocumento = tipoDocumento;
        this.documento = documento;
    }


    public long getId() {
        return id;
    }

    public String getDocumento() {
        return documento;
    }

    public TipoDocumento getTipoDocumento() { return tipoDocumento; }


    public void setId(long id) {
        this.id = id;
    }

    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

}
