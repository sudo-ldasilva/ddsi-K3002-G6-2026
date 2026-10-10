package com.ddsi.donaciones.mapper;

import com.ddsi.donaciones.domain.Donacion.*;
import com.ddsi.donaciones.domain.Donante.*;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.*;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.errors.CiudadNotFoundException;
import com.ddsi.donaciones.errors.DireccionNotFoundException;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import com.ddsi.donaciones.repository.CategoriaRepository;
import com.ddsi.donaciones.repository.CiudadRepository;
import com.ddsi.donaciones.repository.DireccionRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class Mapper {

    private final CategoriaRepository categoriaRepository;
    private final CiudadRepository ciudadRepository;
    private final DireccionRepository direccionRepository;

    public Mapper(CategoriaRepository categoriaRepository, CiudadRepository ciudadRepository, DireccionRepository direccionRepository) {
        this.categoriaRepository = categoriaRepository;
        this.ciudadRepository = ciudadRepository;
        this.direccionRepository = direccionRepository;
    }

    //BienDonado
    public BienDonadoDTO toDTO(BienDonado bienDonado) {
        return switch (bienDonado){
            case null -> null;
            case BienDonadoPerecedero bienDonadoPerecedero -> new BienDonadoDTO(bienDonadoPerecedero.getCantidad(), bienDonadoPerecedero.getBien().getId(),
                    bienDonadoPerecedero.getFechaVencimiento(), null);
            case BienDonadoUsable bienDonadoUsable -> new BienDonadoDTO(bienDonadoUsable.getCantidad(), bienDonadoUsable.getBien().getId(),
                    null, bienDonadoUsable.getEsUsado());
            default -> new BienDonadoDTO(bienDonado.getCantidad(), bienDonado.getBien().getId(), null, null);
        };
    }

    //Bien
    public BienDTO toDTO(Bien bien) {
        if(bien == null) return null;
        return new BienDTO(bien.getId(), bien.getDescripcion(), bien.getFoto(), bien.getSubcategoria().getId(), bien.getPeso(), bien.getVolumen(), bien.getActivo());
    }


    //CampañaNecesidad
    public CampaniaNecesidadDTO toDTO(CampaniaNecesidadExtraordinaria campaniaNecesidad) {
        if(campaniaNecesidad == null) return null;
        return new CampaniaNecesidadDTO(campaniaNecesidad.getUuid(), "Extraordinaria", campaniaNecesidad.getNecesidades()
                .stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campaniaNecesidad.getDescripcion(), campaniaNecesidad.getFechaInicio(), campaniaNecesidad.getSituacionExcepcional(),
                campaniaNecesidad.getEntidadBeneficiaria().getTelefono(), null, campaniaNecesidad.isActivo());
    }

    public CampaniaNecesidadDTO toDTO(CampaniaNecesidadPeriodo campaniaNecesidad) {
        if(campaniaNecesidad == null) return null;
        return new CampaniaNecesidadDTO(campaniaNecesidad.getUuid(), "Periodo", campaniaNecesidad.getNecesidades()
                .stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campaniaNecesidad.getDescripcion(), campaniaNecesidad.getFechaInicio(), null,
                campaniaNecesidad.getEntidadBeneficiaria().getTelefono(), campaniaNecesidad.getCampaniaRecurrente().getUUID(),
                campaniaNecesidad.isActivo());
    }

    public CampaniaNecesidadDTO toDTO(CampaniaNecesidad campaniaNecesidad) {
        if(campaniaNecesidad == null) return null;
        if(campaniaNecesidad instanceof CampaniaNecesidadExtraordinaria campaniaExtraordinaria) { //Hace el casteo si es una campaña extraordinaria
            return this.toDTO(campaniaExtraordinaria);
        }
        return this.toDTO((CampaniaNecesidadPeriodo) campaniaNecesidad);
    }

    //CampañaNecesidadRecurrente
    public CampaniaNecesidadRecurrenteDTO toDTO(CampaniaNecesidadRecurrente campania) {
        if(campania == null) return null;
        return new CampaniaNecesidadRecurrenteDTO(campania.getUUID(), campania.getPeriodo(),
                campania.getCampanias().stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campania.getDescripcion(), campania.getActivo(),
                campania.getNecesidadesBase().stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campania.getEntidadBeneficiaria().getTelefono());
    }

    //Categoria
    public CategoriaDTO toDTO(Categoria categoria) {
        if(categoria == null) return null;
        return new CategoriaDTO(categoria.getId() ,categoria.getNombre(), categoria.getSubcategorias().stream().
                map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                categoria.getEsPerecedero(), categoria.getEsUsable());
    }

    public Categoria toEntity(CategoriaDTO dto) {
        if(dto == null) return null;
        Categoria cat = new Categoria(dto.getNombre(), null, dto.getEsPerecedero(), dto.getEsUsable());
        cat.setSubcategorias(dto.getSubcategorias().stream()
                .map(s -> new Subcategoria(s.getId(), s.getNombre(), s.getUnidadDeConteo(), cat))
                .collect(Collectors.toCollection(ArrayList::new)));
        return cat;
    }

    //Direccion
    public DireccionDTO toDTO(Direccion direccion) {
        if(direccion == null) return null;
        return new DireccionDTO(direccion.getUUID(), direccion.getCallePrincipal(), direccion.getCalleEntre1(), direccion.getCalleEntre2(), direccion.getAltura(),
                direccion.getNroDepartamento(), direccion.getCiudad().getId());
    }

    public Direccion toEntity(DireccionDTO dto) {
        if(dto == null) return null;
        return new Direccion(dto.getCallePrincipal(), dto.getCalleEntre1(), dto.getCalleEntre2(), dto.getAltura(), dto.getNroDepartamento(),
                ciudadRepository.findById(dto.getCiudad_id()).orElseThrow(CiudadNotFoundException::new));
    }

    //Donacion
    public DonacionDTO toDTO(Donacion donacion) {
        if(donacion == null) return null;
        return new DonacionDTO(
            donacion.getUUID(),
            donacion.getDireccionDeposito().getUUID(),
            donacion.getDonante().getMail(),
            donacion.getDescripcion(),
            donacion.getBienes().stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
            donacion.getFecha()
        );
    }

    //DonacionIndependiente
    public DonacionIndependienteDTO toDTO(DonacionIndependiente donacionIndependiente) {
        if(donacionIndependiente == null) return null;
        UUID ni;
        if(donacionIndependiente.getNecesidad()==null){
            ni = null;
        } else {
            ni = donacionIndependiente.getNecesidad().getUuid();
        }
        return new DonacionIndependienteDTO(donacionIndependiente.getUUID(),
                this.toDTO(donacionIndependiente.getSubcategoria()), donacionIndependiente.getDonacion().getDonante().getMail(),
                donacionIndependiente.getBienes().size(), donacionIndependiente.getEstadoActual().getEstado(),
                donacionIndependiente.getFechaCreacion(), donacionIndependiente.getComprobante(), ni, this.toDTO(donacionIndependiente.getDonacion()));
    }

    //Donante
    public DonanteDTO toDTO(Donante donante) {
        if(donante == null) return null;
        if(donante instanceof PersonaJuridica personaJuridica){ //Hace aca el casteo a persona juridica si lo es
            return this.toDTO(personaJuridica);
        }
        return this.toDTO((PersonaHumana) donante);
    }

    public Donante toEntity(DonanteDTO dto) {
        if(dto == null) return null;
        if(dto.getTipo().equals("Humana")){
            return this.toEntity((PersonaHumanaDTO) dto);
        }
        return this.toEntity((PersonaJuridicaDTO) dto);
    }

    //EntidadBeneficiaria
    public EntidadBeneficiariaDTO toDTO(EntidadBeneficiaria entidadBeneficiaria) {
        if(entidadBeneficiaria == null) return null;
        return new EntidadBeneficiariaDTO(
            entidadBeneficiaria.getRazonSocial(),
            entidadBeneficiaria.getTipo(),
            entidadBeneficiaria.getTelefono(),
            entidadBeneficiaria.getDireccion().getUUID(),
            entidadBeneficiaria.getRepresentantes()
        );
    }
    public EntidadBeneficiaria toEntity(EntidadBeneficiariaDTO ebDto) {
        if (ebDto == null) return null;
        return new EntidadBeneficiaria(ebDto.getRazonSocial(),
            ebDto.getTipo(),
            ebDto.getTelefono(),
            direccionRepository.findById(ebDto.getDireccion()).orElseThrow(() -> new DireccionNotFoundException()),
            ebDto.getRepresentantes()
        );
    }

    //NecesidadBase
    public NecesidadBaseDTO toDTO(NecesidadBase necesidadBase) {
        if(necesidadBase == null) return null;
        return new NecesidadBaseDTO(necesidadBase.getSubcategoria().getNombre(), necesidadBase.getCantidadNecesaria());
    }


    //NecesidadIndividual
    public NecesidadIndividualDTO toDTO(NecesidadIndividual necesidadIndividual) {
        if(necesidadIndividual == null) return null;
        return new NecesidadIndividualDTO(necesidadIndividual.getUuid(), necesidadIndividual.getSubcategoria().getNombre(),
                necesidadIndividual.getCantidadNecesaria(), necesidadIndividual.getCampania().getUuid(),
                necesidadIndividual.getDonaciones().stream().map(DonacionIndependiente::getUUID).
                collect(Collectors.toCollection(ArrayList::new)));
    }

    //PersonaHumana
    public PersonaHumanaDTO toDTO(PersonaHumana personaHumana) {
        if(personaHumana == null) return null;
        return new PersonaHumanaDTO(
            personaHumana.getId(),
            personaHumana.getMail(),
            personaHumana.getDocumento(),
            personaHumana.getNombreYApellido(),
            personaHumana.getEdad(),
            personaHumana.getGenero(),
            personaHumana.getDireccion().getUUID(),
            personaHumana.getMedioPredeterminado(),
            personaHumana.getMediosDeContacto()
        );
    }

    public PersonaHumana toEntity(PersonaHumanaDTO dto) {
        if(dto == null) return null;
        return new PersonaHumana(
            dto.getMail(),
            dto.getDocumento(),
            dto.getNombreYApellido(),
            dto.getEdad(),
            dto.getGenero(),
            direccionRepository.findById(dto.getDireccion()).orElseThrow(() -> new DireccionNotFoundException()),
            dto.getMediosDeContacto()
               .stream()
               .filter(c -> c.equals(dto.getMedioPredeterminado())).findFirst().orElseThrow(UnprocessableEntityException::new),
            dto.getMediosDeContacto()
        );
    }

    //PersonaJuridica
    public PersonaJuridicaDTO toDTO(PersonaJuridica personaJuridica) {
        if(personaJuridica == null) return null;
        return new PersonaJuridicaDTO(personaJuridica.getId(), personaJuridica.getMail(), personaJuridica.getDocumento(), personaJuridica.getRazonSocial(),
                personaJuridica.getTipo(), personaJuridica.getRubro(), personaJuridica.getMediosDeContacto(),
                personaJuridica.getRepresentantes());
    }

    public PersonaJuridica toEntity(PersonaJuridicaDTO dto) {
        if(dto == null) return null;
        return new PersonaJuridica(dto.getMail(), dto.getDocumento(), dto.getRazonSocial(), dto.getTipoPersonaJuridica(), dto.getRubro(),
                dto.getRepresentantes(), dto.getMediosDeContacto());
    }

    //Ranking
    public RankingDTO toDTO(Ranking ranking) {
        if(ranking == null) return null;
        return new RankingDTO(ranking.getAlgoritmo(), ranking.getCampanias().stream().map(this::toDTO)
                .collect(Collectors.toCollection(ArrayList::new)));
    }

    // Subcategoria
    public SubcategoriaDTO toDTO(Subcategoria subcategoria) {
        if(subcategoria == null) return null;
        return new SubcategoriaDTO(subcategoria.getId() ,subcategoria.getNombre(), subcategoria.getUnidadDeConteo(), subcategoria.getCategoria().getNombre());
    }

    public Subcategoria toEntity(SubcategoriaDTO dto) {
        if(dto == null) return null;
        Categoria cat = categoriaRepository.findByNombre(dto.getCategoria()).orElse(null);
        if (cat == null) {
            throw new CategoriaNotFoundException();
        }
        return new Subcategoria(dto.getId(), dto.getNombre(), dto.getUnidadDeConteo(), cat);
    }
}
