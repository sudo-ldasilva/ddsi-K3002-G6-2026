package com.ddsi.donaciones.domain.Representante;

import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table
public class Representante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ID_Contacto", nullable = false)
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


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Representante representante = (Representante) o;

        return Objects.equals(contacto, representante.contacto);
    }
}
