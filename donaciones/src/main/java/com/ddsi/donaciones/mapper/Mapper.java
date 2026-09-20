package com.ddsi.donaciones.mapper;

import com.ddsi.donaciones.domain.Donacion.*;
import com.ddsi.donaciones.domain.Donante.*;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.*;
import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.errors.CategoriaNotFoundException;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import com.ddsi.donaciones.repository.CategoriaRepository;
import com.ddsi.donaciones.repository.DonanteRepository;
import com.ddsi.donaciones.repository.EntidadBeneficiariaRepository;
import com.ddsi.donaciones.service.GestorDonantes;
import com.ddsi.donaciones.service.GestorEntidadesBeneficiarias;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class Mapper {

    private final CategoriaRepository categoriaRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final DonanteRepository donanteRepository;
    private final CampaniaNecesidadRepository  campaniaNecesidadRepository;

    public Mapper(CategoriaRepository categoriaRepository, EntidadBeneficiariaRepository entidadBeneficiariaRepository, DonanteRepository donanteRepository,  CampaniaNecesidadRepository campaniaNecesidadRepository) {
        this.categoriaRepository = categoriaRepository;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.donanteRepository = donanteRepository;
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
    }

    //BienDonado
    public BienDonadoDTO toDTO(BienDonado bienDonado) {
        return new BienDonadoDTO(bienDonado.getCantidad(), this.toDTO(bienDonado.getBien()));
    }

    public BienDonado toEntity(BienDonadoDTO dto) {
        return new BienDonado(dto.getCantidad(), this.toEntity(dto.getBien()));
    }

    //Bien
    public BienDTO toDTO(Bien bien) {
        return new BienDTO(bien.getDescripcion(), bien.getFoto(), this.toDTO(bien.getSubcategoria()), bien.getPeso(), bien.getVolumen());
    }

    public Bien toEntity(BienDTO dto) {
        return new Bien(dto.getDescripcion(), dto.getFoto(), this.toEntity(dto.getSubcategoria()), dto.getPeso(), dto.getVolumen());
    }

    //CampañaNecesidad
    public CampaniaNecesidadDTO toDTO(CampaniaNecesidadExtraordinaria campaniaNecesidad) {
        return new CampaniaNecesidadDTO(campaniaNecesidad.getUuid(), "Extraordinaria", campaniaNecesidad.getNecesidades()
                .stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campaniaNecesidad.getDescripcion(), campaniaNecesidad.getFechaInicio(), campaniaNecesidad.getSituacionExcepcional(),
                campaniaNecesidad.getEntidadBeneficiaria().getTelefono(), null);
    }

    public CampaniaNecesidadDTO toDTO(CampaniaNecesidadPeriodo campaniaNecesidad) {
        return new CampaniaNecesidadDTO(campaniaNecesidad.getUuid(), "Periodo", campaniaNecesidad.getNecesidades()
                .stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campaniaNecesidad.getDescripcion(), campaniaNecesidad.getFechaInicio(), null,
                campaniaNecesidad.getEntidadBeneficiaria().getTelefono(), campaniaNecesidad.getCampaniaRecurrente().getUUID());
    }

    public CampaniaNecesidadDTO toDTO(CampaniaNecesidad campaniaNecesidad) {
        if(campaniaNecesidad instanceof CampaniaNecesidadExtraordinaria campaniaExtraordinaria) { //Hace el casteo si es una campaña extraordinaria
            return this.toDTO(campaniaExtraordinaria);
        }
        return this.toDTO((CampaniaNecesidadPeriodo) campaniaNecesidad);
    }

    public CampaniaNecesidadExtraordinaria toCampaniaNecesidadExtraordinaria(CampaniaNecesidadDTO dto){
        return new CampaniaNecesidadExtraordinaria(entidadBeneficiariaRepository.getEntidadBeneficiariaByTelefono(dto.getTelefonoEntidadBeneficiaria()),
                dto.getDescripcion(), dto.getNecesidades().stream().map(this::toEntity)
                .collect(Collectors.toCollection(ArrayList::new)), dto.getSituacionExcepcional(), dto.getFechaInicio());
    }

    public CampaniaNecesidadPeriodo toCampaniaNecesidadPeriodo(CampaniaNecesidadDTO dto) {
        EntidadBeneficiaria eb = entidadBeneficiariaRepository.getEntidadBeneficiariaByTelefono(dto.getTelefonoEntidadBeneficiaria());

        return new CampaniaNecesidadPeriodo(eb, dto.getDescripcion(), dto.getFechaInicio(), eb.getCampañaRecurrente(dto.getCampaniaRecurrente()),
                dto.getNecesidades().stream().map(this::toEntity).collect(Collectors.toCollection(ArrayList::new)));
    }

    public CampaniaNecesidad toCampaniaNecesidad(CampaniaNecesidadDTO dto) {
        if(dto.getTipo().equals("Periodo")){
            return this.toCampaniaNecesidadPeriodo(dto);
        }
        return this.toCampaniaNecesidadExtraordinaria(dto);

    }

    //CampañaNecesidadRecurrente
    public CampaniaNecesidadRecurrenteDTO toDTO(CampaniaNecesidadRecurrente campania) {
        return new CampaniaNecesidadRecurrenteDTO(campania.getUUID(), campania.getPeriodo(),
                campania.getCampanias().stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campania.getDescripcion(), campania.getActivo(),
                campania.getNecesidadesBase().stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                campania.getEntidadBeneficiaria().getTelefono());
    }

    public CampaniaNecesidadRecurrente toEntity(CampaniaNecesidadRecurrenteDTO dto) {
        return new CampaniaNecesidadRecurrente(dto.getPeriodo(), dto.getDescripcion(), dto.getActivo(),
                dto.getNecesidadesBase().stream().map(this::toEntity).collect(Collectors.toCollection(ArrayList::new)),
                entidadBeneficiariaRepository.getEntidadBeneficiariaByTelefono(dto.getTelefonoEntidadBeneficiaria()));
    }

    //Categoria
    public CategoriaDTO toDTO(Categoria categoria) {
        return new CategoriaDTO(categoria.getNombre(), categoria.getSubcategorias().stream().
                map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                categoria.esPerecedero(), categoria.esUsable());
    }

    public Categoria toEntity(CategoriaDTO dto) {
        Categoria cat = new Categoria(dto.getNombre(), null, dto.getEsPerecedero(), dto.getEsUsable());
        cat.setSubcategorias(dto.getSubcategorias().stream()
                .map(s -> new Subcategoria(s.getNombre(), s.getUnidadDeConteo(), cat))
                .collect(Collectors.toCollection(ArrayList::new)));
        return cat;
    }

    //Donacion
    public DonacionDTO toDTO(Donacion donacion) {
        return new DonacionDTO(donacion.getDireccionDeposito(), donacion.getDonante().getMail(), donacion.getDescripcion(),
                donacion.getBienes().stream().map(this::toDTO).collect(Collectors.toCollection(ArrayList::new)),
                donacion.getFecha());
    }

    public Donacion toEntity(DonacionDTO dto) {
        return new Donacion(dto.getDireccionDeposito(), donanteRepository.getDonanteByMail(dto.getDonante()),
                dto.getDescripcion(), dto.getBienes().stream().map(this::toEntity)
                .collect(Collectors.toCollection(ArrayList::new)), dto.getFecha());
    }

    //DonacionIndependiente
    public DonacionIndependienteDTO toDTO(DonacionIndependiente donacionIndependiente) {
        NecesidadIndividualDTO ni;
        if(donacionIndependiente.getNecesidad() == null){
            ni = null;
        } else {
            ni = this.toDTO(donacionIndependiente.getNecesidad());
        }

        return new DonacionIndependienteDTO(donacionIndependiente.getUUID(),
                this.toDTO(donacionIndependiente.getSubcategoria()), donacionIndependiente.getDonacion().getDonante().getMail(),
                donacionIndependiente.getBienes().size(), donacionIndependiente.getEstadoActual().getEstado(),
                donacionIndependiente.getFecha(), donacionIndependiente.getComprobante(), ni, this.toDTO(donacionIndependiente.getDonacion()));
    }

    public DonacionIndependiente toEntity(DonacionIndependienteDTO dto) {
        NecesidadIndividual ni;
        if(dto.getNecesidad() == null){
            ni = null;
        } else {
            ni = this.toEntity(dto.getNecesidad());
        }
        return new DonacionIndependiente(this.toEntity(dto.getSubcategoria()), ni, this.toEntity(dto.getDonacion()));
    }

    //Donante
    public DonanteDTO toDTO(Donante donante) {
        if(donante instanceof PersonaJuridica personaJuridica){ //Hace aca el casteo a persona juridica si lo es
            return this.toDTO(personaJuridica);
        }
        return this.toDTO((PersonaHumana) donante);
    }

    public Donante toEntity(DonanteDTO dto) {
        if(dto.getTipo().equals("Humana")){
            return this.toEntity((PersonaHumanaDTO) dto);
        }
        return this.toEntity((PersonaJuridicaDTO) dto);
    }

    //EntidadBeneficiaria
    public EntidadBeneficiariaDTO toDTO(EntidadBeneficiaria entidadBeneficiaria) {
        return new EntidadBeneficiariaDTO(entidadBeneficiaria.getRazonSocial(), entidadBeneficiaria.getTipo(), entidadBeneficiaria.getTelefono(),
                entidadBeneficiaria.getDireccion(), entidadBeneficiaria.getRepresentantes());
    }

    public EntidadBeneficiaria toEntity(EntidadBeneficiariaDTO dto) {
        return new EntidadBeneficiaria(dto.getRazonSocial(), dto.getTipo(), dto.getTelefono(), dto.getDireccion(),
                dto.getRepresentantes());
    }

    //NecesidadBase
    public NecesidadBaseDTO toDTO(NecesidadBase necesidadBase) {
        return new NecesidadBaseDTO(this.toDTO(necesidadBase.getSubcategoria()), necesidadBase.getCantidadNecesaria());
    }

    public NecesidadBase toEntity(NecesidadBaseDTO dto) {
        return new NecesidadBase(this.toEntity(dto.getSubcategoria()), dto.getCantidadNecesaria());
    }


    //NecesidadIndividual
    public NecesidadIndividualDTO toDTO(NecesidadIndividual necesidadIndividual) {
        return new NecesidadIndividualDTO(necesidadIndividual.getUuid(), this.toDTO(necesidadIndividual.getSubcategoria()),
                necesidadIndividual.getCantidadNecesaria(), necesidadIndividual.getCampania().getUuid(),
                necesidadIndividual.getDonaciones().stream().map(this::toDTO).
                collect(Collectors.toCollection(ArrayList::new)));
    }

    public NecesidadIndividual toEntity(NecesidadIndividualDTO dto) {
        return new NecesidadIndividual(this.toEntity(dto.getSubcategoria()), dto.getCantidadNecesaria(), campaniaNecesidadRepository.getCampaniaNecesidad(dto.getCampaniaUUID()));
    }

    //PersonaHumana
    public PersonaHumanaDTO toDTO(PersonaHumana personaHumana) {
        return new PersonaHumanaDTO(personaHumana.getMail(), personaHumana.getDocumento(), personaHumana.getNombreYApellido(),
                personaHumana.getEdad(), personaHumana.getGenero(), personaHumana.getDireccion(), personaHumana.getMedioPredeterminado(),
                personaHumana.getMediosDeContacto());
    }

    public PersonaHumana toEntity(PersonaHumanaDTO dto) {
        return new PersonaHumana(dto.getMail(), dto.getDocumento(), dto.getNombreYApellido(), dto.getEdad(), dto.getGenero(),
                dto.getDireccion(),  dto.getMedioPredeterminado(), dto.getMediosDeContacto());
    }

    //PersonaJuridica
    public PersonaJuridicaDTO toDTO(PersonaJuridica personaJuridica) {
        return new PersonaJuridicaDTO(personaJuridica.getMail(), personaJuridica.getDocumento(), personaJuridica.getRazonSocial(),
                personaJuridica.getTipo(), personaJuridica.getRubro(), personaJuridica.getMediosDeContacto(),
                personaJuridica.getRepresentantes());
    }

    public PersonaJuridica toEntity(PersonaJuridicaDTO dto) {
        return new PersonaJuridica(dto.getMail(), dto.getDocumento(), dto.getRazonSocial(), dto.getTipoPersonaJuridica(), dto.getRubro(),
                dto.getRepresentantes(), dto.getMediosDeContacto());
    }

    //Ranking
    public RankingDTO toDTO(Ranking ranking) {
        return new RankingDTO(ranking.getAlgoritmo(), ranking.getCampañas().stream().map(this::toDTO)
                .collect(Collectors.toCollection(ArrayList::new)));
    }

    //Subcategoria
    public SubcategoriaDTO toDTO(Subcategoria subcategoria) {
        return new SubcategoriaDTO(subcategoria.getNombre(), subcategoria.getUnidadDeConteo(), subcategoria.getCategoria().getNombre());
    }

    public Subcategoria toEntity(SubcategoriaDTO dto) {
        Categoria cat = categoriaRepository.buscarCategoria(dto.getCategoria());
        if (cat == null) {
            throw new CategoriaNotFoundException();
        }
        return new Subcategoria(dto.getNombre(), dto.getUnidadDeConteo(), cat);
    }
}
