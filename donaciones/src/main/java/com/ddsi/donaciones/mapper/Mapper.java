package com.ddsi.donaciones.mapper;

import com.ddsi.donaciones.domain.Donacion.*;
import com.ddsi.donaciones.domain.Donante.*;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.*;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.dto.*;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class Mapper {

    //BienDonado
    public BienDonadoDTO toDTO(BienDonado bienDonado) {
        return switch (bienDonado){
            case null -> null;
            case BienDonadoPerecedero bienDonadoPerecedero -> new BienDonadoDTO(
                bienDonadoPerecedero.getCantidad(),
                bienDonado.getFoto(),
                bienDonadoPerecedero.getBien().getId(),
                bienDonadoPerecedero.getFechaVencimiento(),
                null
            );

            case BienDonadoUsable bienDonadoUsable -> new BienDonadoDTO(
                bienDonadoUsable.getCantidad(),
                bienDonado.getFoto(),
                bienDonadoUsable.getBien().getId(),
                null,
                bienDonadoUsable.getEsUsado()
            );

            default -> new BienDonadoDTO(
                bienDonado.getCantidad(),
                bienDonado.getFoto(),
                bienDonado.getBien().getId(),
                null,
                null
            );
        };
    }

    //Bien
    public BienResponseDTO toDTO(Bien bien) {
        if(bien == null) return null;
        return new BienResponseDTO(bien.getId(), bien.getDescripcion(), bien.getSubcategoria().getId(), bien.getPeso(), bien.getVolumen());
    }


    //CampañaNecesidad
    public CampaniaNecesidadResponseDTO toDTO(CampaniaNecesidadExtraordinaria campaniaNecesidad) {
        if(campaniaNecesidad == null) return null;
        return new CampaniaNecesidadResponseDTO(campaniaNecesidad.getUuid(), "Extraordinaria", campaniaNecesidad.getNecesidades()
                .stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campaniaNecesidad.getDescripcion(), campaniaNecesidad.getFechaInicio(), campaniaNecesidad.getSituacionExcepcional(),
                campaniaNecesidad.getEntidadBeneficiaria().getUuid(), null);
    }

    public CampaniaNecesidadResponseDTO toDTO(CampaniaNecesidadPeriodo campaniaNecesidad) {
        if(campaniaNecesidad == null) return null;
        return new CampaniaNecesidadResponseDTO(campaniaNecesidad.getUuid(), "Periodo", campaniaNecesidad.getNecesidades()
                .stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campaniaNecesidad.getDescripcion(), campaniaNecesidad.getFechaInicio(), null,
                campaniaNecesidad.getEntidadBeneficiaria().getUuid(), campaniaNecesidad.getCampaniaRecurrente().getUuid());
    }

    public CampaniaNecesidadResponseDTO toDTO(CampaniaNecesidad campaniaNecesidad) {
        if(campaniaNecesidad == null) return null;
        if(campaniaNecesidad instanceof CampaniaNecesidadExtraordinaria campaniaExtraordinaria) { //Hace el casteo si es una campaña extraordinaria
            return this.toDTO(campaniaExtraordinaria);
        }
        return this.toDTO((CampaniaNecesidadPeriodo) campaniaNecesidad);
    }

    //CampañaNecesidadRecurrente
    public CampaniaNecesidadRecurrenteResponseDTO toDTO(CampaniaNecesidadRecurrente campania) {
        if(campania == null) return null;
        return new CampaniaNecesidadRecurrenteResponseDTO(campania.getUuid(), campania.getPeriodo(),
                campania.getCampanias().stream().map(CampaniaNecesidad::getUuid).collect(Collectors.toCollection(ArrayList::new)),
                campania.getDescripcion(), campania.getActivo(),
                campania.getNecesidadesBase().stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campania.getEntidadBeneficiaria().getUuid());
    }

    //Categoria
    public CategoriaResponseDTO toDTO(Categoria categoria) {
        if(categoria == null) return null;
        return new CategoriaResponseDTO(categoria.getId() ,categoria.getNombre(), categoria.getEsPerecedero(), categoria.getEsUsable());
    }

    //Contacto
    public ContactoResponseDTO toDTO(Contacto contacto) {
        if(contacto == null) return null;
        return new ContactoResponseDTO(contacto.getId(), contacto.getDireccion(), contacto.getTipoContacto().toString());
    }

    //Direccion
    public DireccionResponseDTO toDTO(Direccion direccion) {
        if(direccion == null) return null;
        // latitud/longitud son float primitivos: 0,0 significa que la dirección nunca se geolocalizó
        boolean geolocalizada = direccion.getLatitud() != 0 || direccion.getLongitud() != 0;
        return new DireccionResponseDTO(
            direccion.getUuid(),
            direccion.getCallePrincipal(),
            direccion.getCalleEntre1(),
            direccion.getCalleEntre2(),
            direccion.getAltura(),
            direccion.getNroDepartamento(),
            direccion.getCiudad().getId(),
            geolocalizada ? direccion.getLatitud() : null,
            geolocalizada ? direccion.getLongitud() : null
        );
    }

    //Donacion
    public DonacionResponseDTO toDTO(Donacion donacion) {
        if(donacion == null) return null;
        return new DonacionResponseDTO(
            donacion.getUuid(),
            donacion.getDireccionDeposito().getUuid(),
            donacion.getDonante().getId(),
            donacion.getDescripcion(),
            donacion.getBienes().stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
            donacion.getFecha(),
            donacion.getFueSegmentada()
        );
    }

    //DonacionIndependiente
    public DonacionIndependienteIncentivosDTO toDTOIncentivos(DonacionIndependiente donacionIndependiente) {
        if(donacionIndependiente == null) return null;
        return new DonacionIndependienteIncentivosDTO(
            donacionIndependiente.getUuid(),
            donacionIndependiente.getSubcategoria().getCategoria().getId(),
            donacionIndependiente.getDonacion().getDonante().getId(),
            donacionIndependiente.cantidadTotal(),
            donacionIndependiente.getFechaCreacion()
        );
    }

    public DonacionIndependienteDTO toDTO(DonacionIndependiente donacionIndependiente) {
        if(donacionIndependiente == null) return null;
        UUID ni;
        if(donacionIndependiente.getNecesidad()==null){
            ni = null;
        } else {
            ni = donacionIndependiente.getNecesidad().getUuid();
        }
        return new DonacionIndependienteDTO(
            donacionIndependiente.getUuid(),
            donacionIndependiente.getSubcategoria().getId(),
            donacionIndependiente.getDonacion().getDonante().getId(),
            donacionIndependiente.cantidadTotal(),
            donacionIndependiente.getEstadoActual().getEstado(),
            donacionIndependiente.getFechaCreacion(),
            donacionIndependiente.getComprobante(),
            ni,
            donacionIndependiente.getDonacion().getUuid(),
            donacionIndependiente.getBienes().stream().map(b -> b.getId()).toList(),
            // Fotos de los bienes donados (links cargados desde el back); se muestran en las donaciones entregadas
            donacionIndependiente.getBienes().stream().map(b -> b.getFoto())
                    .filter(f -> f != null && !f.isBlank()).map(String::trim).toList(),
            donacionIndependiente.getHistorialEstados().stream()
                    .map(e -> new DonacionIndependienteDTO.CambioDeEstadoDTO(e.getEstado(), e.getFechaInicio()))
                    .toList()
        );
    }

    //Donante
    public DonanteResponseDTO toDTO(Donante donante) {
        if(donante == null) return null;
        if(donante instanceof PersonaJuridica personaJuridica){ //Hace aca el casteo a persona juridica si lo es
            return this.toDTO(personaJuridica);
        }
        return this.toDTO((PersonaHumana) donante);
    }

    //EntidadBeneficiaria
    public EntidadBeneficiariaResponseDTO toDTO(EntidadBeneficiaria entidadBeneficiaria) {
        if(entidadBeneficiaria == null) return null;
        return new EntidadBeneficiariaResponseDTO(
            entidadBeneficiaria.getUuid(),
            entidadBeneficiaria.getRazonSocial(),
            entidadBeneficiaria.getTipo(),
            entidadBeneficiaria.getTelefono(),
            entidadBeneficiaria.getDireccion().getUuid(),
            entidadBeneficiaria.getRepresentantes()
        );
    }

    //NecesidadBase
    public NecesidadBaseDTO toDTO(NecesidadBase necesidadBase) {
        if(necesidadBase == null) return null;
        return new NecesidadBaseDTO(necesidadBase.getSubcategoria().getId(), necesidadBase.getCantidadNecesaria());
    }


    //NecesidadIndividual
    public NecesidadIndividualResponseDTO toDTO(NecesidadIndividual necesidadIndividual) {
        if(necesidadIndividual == null) return null;
        return new NecesidadIndividualResponseDTO(necesidadIndividual.getUuid(), necesidadIndividual.getSubcategoria().getId(),
                necesidadIndividual.getCantidadNecesaria(),
                necesidadIndividual.getDonaciones().stream().map(DonacionIndependiente::getUuid).
                collect(Collectors.toCollection(ArrayList::new)));
    }

    //PersonaHumana
    public PersonaHumanaResponseDTO toDTO(PersonaHumana personaHumana) {
        if(personaHumana == null) return null;
        PersonaHumanaResponseDTO dto = new PersonaHumanaResponseDTO(
            personaHumana.getId(),
            personaHumana.getMail(),
            personaHumana.getDocumento(),
            personaHumana.getNombreYApellido(),
            personaHumana.getEdad(),
            personaHumana.getGenero(),
            (personaHumana.getDireccion() != null) ? personaHumana.getDireccion().getUuid() : null,
            this.toDTO(personaHumana.getMedioPredeterminado()),
            personaHumana.getMediosDeContacto().stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new))
        );
        dto.conDonanteDesde(personaHumana.getFechaAlta());
        return dto;
    }

    //PersonaJuridica
    public PersonaJuridicaResponseDTO toDTO(PersonaJuridica personaJuridica) {
        if(personaJuridica == null) return null;
        PersonaJuridicaResponseDTO dto = new PersonaJuridicaResponseDTO(
            personaJuridica.getId(),
            personaJuridica.getMail(),
            personaJuridica.getDocumento(),
            personaJuridica.getRazonSocial(),
            personaJuridica.getTipo(),
            personaJuridica.getRubro(),
            personaJuridica.getMediosDeContacto().stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
            personaJuridica.getRepresentantes()
        );
        dto.conDonanteDesde(personaJuridica.getFechaAlta());
        return dto;
    }

    //Ranking
    public RankingDTO toDTO(Ranking ranking) {
        if(ranking == null) return null;
        return new RankingDTO(ranking.getAlgoritmo(), ranking.getCampanias().stream().map(this::toDTO)
                .collect(Collectors.toCollection(ArrayList::new)));
    }

    // Subcategoria
    public SubcategoriaResponseDTO toDTO(Subcategoria subcategoria) {
        if(subcategoria == null) return null;
        return new SubcategoriaResponseDTO(subcategoria.getId(), subcategoria.getNombre(), subcategoria.getUnidadDeConteo(), subcategoria.getCategoria().getId());
    }

}
