package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ddsi.donaciones.dto.DonacionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.Bien;
import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.BienPerecedero;
import com.ddsi.donaciones.domain.Donacion.Categoria;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadExtraordinaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadPeriodo;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadRecurrente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadBase;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.Periodo;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Locacion.Pais;
import com.ddsi.donaciones.domain.Locacion.Provincia;
import com.ddsi.donaciones.errors.EntidadBeneficiariaNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.service.AlgoritmoPrioridadSubatendidos;
import com.ddsi.donaciones.service.CargaDeDatosDesdeCSV;
import com.ddsi.donaciones.service.GeneracionDeCampaniasDelPeriodoScheduler;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.GestorDonantes;
import com.ddsi.donaciones.service.GestorEntidadesBeneficiarias;
import com.ddsi.donaciones.service.AlgoritmoSeleccion;
import com.ddsi.donaciones.service.Rankeador;
import com.ddsi.donaciones.service.AlgoritmoCompatibilidadSemantica;

@SpringBootTest
class DonacionesApplicationTests {
    // PersonaHumana donantePostCarga;
    // PersonaHumana donantePrevioACarga;
    // int donantePosicionCSV;
    // EntidadBeneficiaria pepito;
    // EntidadBeneficiaria pepita;
    // Donante donante;
    // Subcategoria mesa;
    // Bien mesaBien;
    // Donacion donacion;
    // NecesidadIndividual necesidadPepita;
    // CampaniaNecesidadExtraordinaria campañaPepita;
    // NecesidadIndividual necesidadPepito;
    // CampaniaNecesidadExtraordinaria campañaPepito;
    //
    // @Autowired
    // Mapper mapper;
    //
    // @Autowired
    // GestorDonantes gestorDonantes;
    // @Autowired
    // GestorDonaciones gestorDonaciones;
    // @Autowired
    // GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;
    //
    // @BeforeEach
    // public void limpiarDonantes() {
    //     gestorDonantes.dropDonantes();
    //     gestorDonaciones.dropDonaciones();
    //     gestorEntidadesBeneficiarias.dropEntidadesBeneficiarias();
    //
    //     donantePostCarga = new PersonaHumana(
    //             "agustinaálvarez4201@contacto.ar",
    //             new Documento(TipoDocumento.DNI, "35489439"),
    //             "Agustina Álvarez",
    //             89,
    //             Genero.NOBINARIO,
    //             new Direccion(
    //                     "Sarasa",
    //                     "Chamuyo",
    //                     "Verso",
    //                     "-5000",
    //                     "4B",
    //                     new Ciudad(
    //                             "CABA",
    //                             new Provincia(
    //                                     "CABA",
    //                                     new Pais(
    //                                             "Argentina"
    //                                     )
    //                             )
    //                     )
    //             ),
    //             new Contacto("+54 11 4491-1851", "mail"),
    //             new ArrayList<>()
    //     );
    //
    //     donantePrevioACarga = new PersonaHumana(
    //             "agustinaálvarez4201@contacto.ar",
    //             new Documento(TipoDocumento.LIBRETA_CIVICA, "123456"),
    //             "Roberto Gonzalez Del Monte Carlo",
    //             89,
    //             Genero.NOBINARIO,
    //             new Direccion(
    //                     "Sarasa",
    //                     "Chamuyo",
    //                     "Verso",
    //                     "-5000",
    //                     "4B",
    //                     new Ciudad(
    //                             "CABA",
    //                             new Provincia(
    //                                     "CABA",
    //                                     new Pais(
    //                                             "Argentina"
    //                                     )
    //                             )
    //                     )
    //             ),
    //             new Contacto("+5495353456", "mail"),
    //             new ArrayList<>()
    //     );
    //     donantePosicionCSV = 4621;
    //
    //     pepito = new EntidadBeneficiaria(
    //             "Pepito S.R.L.",
    //             "algo",
    //             "11 11112222",
    //             new Direccion(
    //                     "Saraza",
    //                     "Vegetta",
    //                     "Willyrex",
    //                     "777",
    //                     "S06",
    //                     new Ciudad(
    //                             "CABA",
    //                             new Provincia(
    //                                     "CABA",
    //                                     new Pais("Argentina")
    //                             )
    //                     )
    //             ),
    //             new ArrayList<>()
    //     );
    //
    //     pepita = new EntidadBeneficiaria(
    //             "Pepita S.R.L.",
    //             "alga",
    //             "11 11112223",
    //             new Direccion(
    //                     "Saraza",
    //                     "Vegetta",
    //                     "Willyrexa",
    //                     "777",
    //                     "S06",
    //                     new Ciudad(
    //                             "CABA",
    //                             new Provincia(
    //                                     "CABA",
    //                                     new Pais("Argentina")
    //                             )
    //                     )
    //             ),
    //             new ArrayList<>()
    //     );
    //
    //     donante = new PersonaHumana(
    //             "stonko@mail.com",
    //             new Documento(
    //                     TipoDocumento.DNI,
    //                     "0606456"
    //             ),
    //             "Luciano Stonko",
    //             102,
    //             Genero.NOBINARIO,
    //             new Direccion(
    //                     "Sarasa",
    //                     "Chamuyo",
    //                     "Verso",
    //                     "5000",
    //                     "4B",
    //                     new Ciudad(
    //                             "CABA",
    //                             new Provincia(
    //                                     "CABA",
    //                                     new Pais(
    //                                             "Argentina"
    //                                     )
    //                             )
    //                     )
    //             ),
    //             new Contacto(
    //                     "549155548487",
    //                     "telefono"
    //             ),
    //             new ArrayList<>()
    //     );
    //     mesa = new Subcategoria("Mesa", "unidad", new Categoria("Mueble", new ArrayList<>(), false, false));
    //     mesaBien = new Bien("Mesa xd", "", mesa, 10, 1);
    //     donacion = new Donacion(
    //             new Direccion(
    //                     "Ohm",
    //                     "Ampere",
    //                     "Volt",
    //                     "2500",
    //                     "4B",
    //                     new Ciudad(
    //                             "CABA",
    //                             new Provincia(
    //                                     "CABA",
    //                                     new Pais(
    //                                             "Argentina"
    //                                     )
    //                             )
    //                     )
    //             ),
    //             donante,
    //             "Tocá madera",
    //             new ArrayList<BienDonado>(Arrays.asList(new BienDonado(10, mesaBien))),
    //             LocalDate.now()
    //     );
    //
    // // protected CampaniaNecesidad(EntidadBeneficiaria entidadBeneficiaria, String descripcion, ArrayList<NecesidadIndividual> necesidades, LocalDate fechaInicio) {
    //     necesidadPepita = new NecesidadIndividual(mesa, 10, null);
    //     campañaPepita = new CampaniaNecesidadExtraordinaria(pepita, "ayuda", new ArrayList<>(Arrays.asList(necesidadPepita)), "Tengo hambre", LocalDate.of(2026, 8, 20));
    //     necesidadPepita.setCampania(campañaPepita);
    //     necesidadPepito = new NecesidadIndividual(mesa, 10, null);
    //     campañaPepito = new CampaniaNecesidadExtraordinaria(pepito, "ayuda", new ArrayList<>(Arrays.asList(necesidadPepito)), "Tengo sueño", LocalDate.of(2026, 8, 10));
    //     necesidadPepito.setCampania(campañaPepito);
    // }
    //
    // @Test
    // public void cargarDonanteTemplate() {
    //     gestorDonantes.registrarDonanteSinNotificar(mapper.toDTO(donantePrevioACarga));
    //
    //     ArrayList<Donante> ds = new ArrayList<>();
    //     ds.add(donantePrevioACarga);
    //     assertEquals(gestorDonantes.getDonantes(), ds);
    // }
    //
    // public void compararDonantePostCarga(Donante d) {
    //     assertInstanceOf(PersonaHumana.class, d);
    //     assertEquals(donantePostCarga.getDocumento().getDocumento(), d.getDocumento().getDocumento());
    //     assertEquals(donantePostCarga.getDocumento().getTipoDocumento(), d.getDocumento().getTipoDocumento());
    //     assertEquals(donantePostCarga.getNombreYApellido(), ((PersonaHumana)d).getNombreYApellido());
    //     assertEquals(donantePostCarga.getMail(), d.getMail());
    //     assertTrue(d.tieneContacto(donantePostCarga.getMediosDeContacto().get(0)));
    // }
    //
    // @Test
    // void cargaCSV() throws Exception {
    //     cargarDonanteTemplate();
    //
    //     File path = new File("../donantes_import_20000_UTF8_BOM.csv");
    //     CargaDeDatosDesdeCSV carga = new CargaDeDatosDesdeCSV();
    //
    //     ArrayList<Donante> donantes = carga.cargarDonantes(gestorDonantes.getDonantes().stream().map(d -> mapper.toEntity(d)).collect(Collectors.toCollection(ArrayList::new)), path.getAbsolutePath());
    //
    //     assertEquals(19986, donantes.size(), "No se cargaron la cantidad correcta de donantes");
    //     compararDonantePostCarga(donantes.get(0));
    // }
    //
    // @Test
    // void segmentacionDonaciones(){
    //     gestorDonantes.registrarDonanteSinNotificar(mapper.toDTO(donantePrevioACarga));
    //     Direccion direccionDeposito = new Direccion("Saraza", "Vegetta", "Willyrex", "777", "S06",
    //             new Ciudad("CABA", new Provincia("CABA", new Pais("Argentina"))));
    //     ArrayList<BienDonado> bienesDonados = new ArrayList<>();
    //     Subcategoria mesa = new Subcategoria("Mesa", "unidad", new Categoria("Mueble", new ArrayList<>(), false, false));
    //     Subcategoria tomate = new Subcategoria("Tomate", "Kilogramo", new Categoria("Comida", new ArrayList<>(), true, false));
    //     bienesDonados.add(new BienDonado(2, new Bien("Mesa xd", "", mesa, 10, 1)));
    //     bienesDonados.add(new BienDonado(2, new Bien("Mesa xD", "", mesa, 10, 1)));
    //     bienesDonados.add(new BienDonado(1, new BienPerecedero("Tomate", "", tomate, LocalDate.of(2027, 8, 22), 20, 2)));
    //     bienesDonados.add(new BienDonado(1, new BienPerecedero("Tomate", "", tomate, LocalDate.of(2027, 8, 21), 20, 2)));
    //     gestorDonaciones.donar(new DonacionDTO(direccionDeposito, gestorDonantes.getDonantes().getFirst().getMail(), "Hola :)", bienesDonados.stream().map(bd -> mapper.toDTO(bd)).collect(Collectors.toCollection(ArrayList::new)), LocalDate.now()));
    //     gestorDonaciones.segmentarDonaciones();
    //     ArrayList<DonacionIndependiente> donacionIndependientes = gestorDonaciones.getDonacionesIndependientes().stream().map(di -> mapper.toEntity(di)).collect(Collectors.toCollection(ArrayList::new));
    //     ArrayList<Integer> cantidadDeBienes = donacionIndependientes.stream().map(d -> d.getBienes().size()).collect(Collectors.toCollection(ArrayList::new));
    //     assertEquals(3, donacionIndependientes.size());
    //     assertTrue(cantidadDeBienes.contains(2));
    // }
    //
    // @Test
    // void ejecucionAlgoritmoPrioridadSubatendidos() throws EntidadBeneficiariaNotFoundException {
    //     gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(mapper.toDTO(pepito));
    //     gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(mapper.toDTO(pepita));
    //
    //     // Camapaña 1
    //     gestorEntidadesBeneficiarias.getEntidad(pepita.getTelefono())
    //                                 .crearCampaniaNecesidad(mapper.toDTO(campañaPepita));
    //     // Camapaña 2
    //     gestorEntidadesBeneficiarias.getEntidad(pepito.getTelefono())
    //                                 .crearCampaniaNecesidad(mapper.toDTO(campañaPepito));
    //
    //     // Setea que pepito tiene ya una donacion
    //     gestorEntidadesBeneficiarias.getEntidad(pepito.getTelefono())
    //                                 .setCantidadDeDonacionesDelCuatrimestre(1);
    //     DonacionIndependiente donacionIndependiente = new DonacionIndependiente(mesa, null, donacion);
    //     gestorDonaciones.getDonacionesIndependientes()
    //                     .add(mapper.toDTO(donacionIndependiente));
    //
    //     Rankeador rankeador = new Rankeador(new ArrayList<>(Arrays.asList(new AlgoritmoPrioridadSubatendidos())));
    //     ArrayList<Ranking> rankings = rankeador.generarRankings(mapper.toDTO(gestorDonaciones.getDonacionesIndependientes().getFirst()));
    //
    //     assertEquals(1, rankings.size());
    //     assertEquals(2, rankings.getFirst().getCampañas().size());
    //     assertEquals(campañaPepita, rankings.getFirst().getCampañas().getFirst());
    // }
    //
    // @Test
    // void ejecucionAlgoritmoCompatibilidadSemantica() throws EntidadBeneficiariaNotFoundException {
    //     gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(mapper.toDTO(pepito));
    //     gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(mapper.toDTO(pepita));
    //
    //     // Camapaña 0-9
    //     for (int i=0; i < 10; i++) {
    //         CampaniaNecesidadExtraordinaria campaña = new CampaniaNecesidadExtraordinaria(pepita, "ayuda" + i, new ArrayList<>(Arrays.asList(necesidadPepita)), "Tengo hambre", LocalDate.of(2026, 8, 20));
    //         gestorEntidadesBeneficiarias.getEntidad(pepita.getTelefono())
    //                                     .crearCampaniaNecesidad(campaña);
    //     }
    //     // Camapaña 10-19
    //     for (int i=0; i < 10; i++) {
    //         CampaniaNecesidadExtraordinaria campaña = new CampaniaNecesidadExtraordinaria(pepito, "ayuda" + i, new ArrayList<>(Arrays.asList(necesidadPepito)), "Tengo sueño", LocalDate.of(2026, 8, 10));
    //         gestorEntidadesBeneficiarias.getEntidad(pepito.getTelefono())
    //                                     .crearCampaniaNecesidad(campaña);
    //     }
    //
    //     // Setea que pepito tiene ya una donacion
    //     gestorEntidadesBeneficiarias.getEntidad(pepita.getTelefono())
    //                                 .setCantidadDeDonacionesDelCuatrimestre(1);
    //     DonacionIndependiente donacionIndependiente = new DonacionIndependiente(mesa, null, donacion);
    //     gestorDonaciones.getDonacionesIndependientes()
    //                     .add(mapper.toDTO(donacionIndependiente));
    //
    //     ArrayList<AlgoritmoSeleccion> algoritmos = new ArrayList<>();
    //     algoritmos.add(new AlgoritmoPrioridadSubatendidos());
    //     algoritmos.add(new AlgoritmoCompatibilidadSemantica());
    //     Rankeador rankeador = new Rankeador(algoritmos);
    //     ArrayList<Ranking> rankings = rankeador.generarRankings(mapper.toDTO(gestorDonaciones.getDonacionesIndependientes().getFirst()));
    //
    //     assertEquals(2, rankings.size());
    //     assertEquals(10, rankings.get(0).getCampañas().size());
    //     assertEquals(10, rankings.get(1).getCampañas().size());
    //     for (Ranking r : rankings) {
    //         if (r.getAlgoritmo() == "Prioridad Subatendidos") {
    //             for (CampaniaNecesidad campaña : r.getCampañas()) {
    //                 assertEquals(pepito.getRazonSocial(), campaña.getEntidadBeneficiaria().getRazonSocial());
    //             }
    //         } else if (r.getAlgoritmo() == "Compatibilidad Semántica") {
    //             for (CampaniaNecesidad campaña : r.getCampañas()) {
    //                 assertEquals(pepita.getRazonSocial(), campaña.getEntidadBeneficiaria().getRazonSocial());
    //             }
    //         }
    //     }
    // }
    //
    // @Test
    // void ejecucionAlgoritmoInterseccion() throws EntidadBeneficiariaNotFoundException {
    //     gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(mapper.toDTO(pepito));
    //     gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(mapper.toDTO(pepita));
    //
    //     // Camapaña 0-9
    //     for (int i=0; i < 10; i++) {
    //         CampaniaNecesidadExtraordinaria campaña = new CampaniaNecesidadExtraordinaria(pepita, "ayuda" + i, new ArrayList<>(Arrays.asList(necesidadPepita)), "Tengo hambre", LocalDate.of(2026, 8, 20));
    //         gestorEntidadesBeneficiarias.getEntidad(pepita.getTelefono())
    //                                     .crearCampaniaNecesidad(campaña);
    //     }
    //     // Camapaña 10-18 (crea solo 9 así los algoritmos toman una campaña de pepita)
    //     for (int i=0; i < 9; i++) {
    //         CampaniaNecesidadExtraordinaria campaña = new CampaniaNecesidadExtraordinaria(pepito, "ayuda" + i, new ArrayList<>(Arrays.asList(necesidadPepito)), "Tengo sueño", LocalDate.of(2026, 8, 10));
    //         gestorEntidadesBeneficiarias.getEntidad(pepito.getTelefono())
    //                                     .crearCampaniaNecesidad(campaña);
    //     }
    //
    //     // Setea que pepito tiene ya una donacion
    //     gestorEntidadesBeneficiarias.getEntidad(pepita.getTelefono())
    //                                 .setCantidadDeDonacionesDelCuatrimestre(1);
    //     DonacionIndependiente donacionIndependiente = new DonacionIndependiente(mesa, null, donacion);
    //     gestorDonaciones.getDonacionesIndependientes()
    //                     .add(mapper.toDTO(donacionIndependiente));
    //
    //     ArrayList<AlgoritmoSeleccion> algoritmos = new ArrayList<>();
    //     algoritmos.add(new AlgoritmoPrioridadSubatendidos());
    //     algoritmos.add(new AlgoritmoCompatibilidadSemantica());
    //     Rankeador rankeador = new Rankeador(algoritmos);
    //     ArrayList<Ranking> rankings = rankeador.generarRankings(mapper.toDTO(gestorDonaciones.getDonacionesIndependientes().getFirst()));
    //
    //     assertEquals(1, rankings.size());
    //     assertEquals(1, rankings.get(0).getCampañas().size());
    //     assertEquals(pepita, rankings.get(0).getCampañas().getFirst().getEntidadBeneficiaria());
    // }
    //
    // @Test
    // void campañasRecurrentesSuscripcion() {
    //     gestorEntidadesBeneficiarias.agregarEntidadBeneficiaria(mapper.toDTO(pepita));
    //
    //     CampaniaNecesidadRecurrente campaña = new CampaniaNecesidadRecurrente(
    //         Periodo.ANUAL,
    //         "Ropa nueva para papa noel",
    //         true,
    //         new ArrayList<NecesidadBase>(Arrays.asList(new NecesidadBase(necesidadPepita.getSubcategoria(), necesidadPepita.getCantidadNecesaria()))),
    //         pepita
    //     );
    //     pepita.agregarCampañaRecurrente(campaña);
    //
    //     // Simulamos que invocamos al cron (aunque no debería generar nada, debido a que checkea que ya existe una del periodo vigente)
    //     GeneracionDeCampañasDelPeriodoScheduler g = new GeneracionDeCampañasDelPeriodoScheduler();
    //     g.crearTodasLasCampañasDelPeriodo();
    //
    //     assertEquals(1, pepita.getCampañasRecurrentes().size());
    //     assertEquals(1, pepita.getNecesidades().size());
    //     assertInstanceOf(CampaniaNecesidadPeriodo.class, pepita.getNecesidades().getFirst());
    // }
}
