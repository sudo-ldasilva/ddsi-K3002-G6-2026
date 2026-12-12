package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table
public class ComprobanteRecepcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false, length = 15)
    private String camion;

    @ElementCollection
    @CollectionTable(
            name = "foto_comprobante",
            joinColumns = @JoinColumn(name = "comprobante_id")
    )
    @Column(name = "url")
    private List<String> fotos = new ArrayList<>();

    public ComprobanteRecepcion() {
    }

    public ComprobanteRecepcion(LocalDateTime fechaHora, String camion) {
        if(fechaHora==null) throw new UnprocessableEntityException();
        if(camion==null) throw new UnprocessableEntityException();
        this.fechaHora = fechaHora;
        this.camion = camion;
    }


    public ComprobanteRecepcion(LocalDateTime fechaHora, String camion, List<String> fotos) {
        this(fechaHora, camion);
        if (fotos != null) fotos.stream().filter(f -> f != null && !f.isBlank()).forEach(this.fotos::add);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getCamion() {
        return camion;
    }

    public List<String> getFotos() {
        return this.fotos;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public void setCamion(String camion) {
        this.camion = camion;
    }

    public void setFotos(List<String> fotos) {
        this.fotos = fotos;
    }


    public String toString() {
        return "En el momento " + fechaHora.toString() + " se ha entregado la donación mediante el camión " + camion;
    }

    public void cargarFoto(String image) {
        fotos.add(image);
    }

    public void eliminarFoto(String image) {
        fotos.remove(image);
    }

}
