package com.ddsi.donaciones.domain.Representante;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

@Entity
@Table
public class Representante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "ID_Contacto")
    private Contacto contacto;


    public Representante() {
    }

    public Representante(Contacto contacto) {
        if(contacto==null) throw new UnprocessableEntityException();
        this.contacto = contacto;
    }


    public Long getId() {
        return id;
    }

    public Contacto getContacto() {
        return contacto;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setContacto(Contacto contacto) {
        this.contacto = contacto;
    }
}
