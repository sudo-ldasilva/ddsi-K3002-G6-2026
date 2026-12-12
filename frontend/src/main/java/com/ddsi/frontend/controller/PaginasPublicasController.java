package com.ddsi.frontend.controller;

import com.ddsi.frontend.model.Acceso;
import com.ddsi.frontend.model.DonacionEntregada;
import com.ddsi.frontend.model.ResultadoDonaciones;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.PosicionRanking;
import com.ddsi.frontend.service.DepositosService;
import com.ddsi.frontend.service.DonacionesPublicasService;
import com.ddsi.frontend.service.RankingDonantesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Páginas públicas que comparten la barra superior y el footer. */
@Controller
public class PaginasPublicasController {

    private static final List<Acceso> ACCESOS = List.of(
            new Acceso("fotos", "Acceso público", "Ver fotos de donaciones entregadas",
                    "Consultá las entregas registradas sin iniciar sesión.", "Ver entregas", "/donaciones-entregadas"),
            new Acceso("mapa", "Acceso público", "Ubicar entregas en el mapa",
                    "Explorá las entregas por zona y consultá el detalle de cada marcador.", "Abrir mapa", "/mapa-de-donaciones"),
            new Acceso("cuenta", "Donantes y beneficiarias", "Inicio de sesión",
                    "Ingresá con tu cuenta de Google para donar, cargar una necesidad o seguir un traslado.", "Ingresar a la plataforma", "/iniciar-sesion"),
            new Acceso("legal", "Documentación", "Información legal y de privacidad",
                    "Leé cómo usamos los datos y cuáles son las condiciones del servicio.", "Consultar documentos", "/informacion-legal")
    );

    private static final Logger log = LoggerFactory.getLogger(PaginasPublicasController.class);

    private final DonacionesPublicasService donacionesService;
    private final DepositosService depositosService;
    private final RankingDonantesService rankingService;
    private final DatosPanel datos;

    public PaginasPublicasController(DonacionesPublicasService donacionesService, DepositosService depositosService,
                                     RankingDonantesService rankingService, DatosPanel datos) {
        this.donacionesService = donacionesService;
        this.depositosService = depositosService;
        this.rankingService = rankingService;
        this.datos = datos;
    }

    /** "Quiero donar": aviso, mapa de depósitos y cómo sigue después de elegir uno. */
    @GetMapping("/quiero-donar")
    public String quieroDonar(Model model) {
        depositosService.cargarEn(model);
        return "quiero-donar";
    }

    // ---------- Contenido de "Requisitos" ----------

    /** Preguntas frecuentes: {pregunta, respuesta}. */
    private static final List<List<String>> PREGUNTAS_FRECUENTES = List.of(
            List.of("¿Puedo donar dinero?",
                    "No. Las donaciones son solo físicas, de bienes materiales."),
            List.of("¿Dónde entrego mis bienes?",
                    "Los llevás en persona al depósito de la organización."),
            List.of("¿Necesito tener usuario antes de ir?",
                    "No. Si no tenés usuario, una persona administradora te registra en el depósito y te enviamos un email de bienvenida."),
            List.of("¿Qué datos tengo que llevar?",
                    "Tu documento y la lista de lo que querés donar. Si donás en nombre de una organización, los datos de la organización."),
            List.of("¿Qué pasa con la fecha de vencimiento?",
                    "En alimentos perecederos tenés que informarla. Los vencidos no se pueden aceptar."),
            List.of("¿Tengo que decir si el bien es nuevo o usado?",
                    "Sí, en mobiliario y vestimenta."),
            List.of("¿Cómo sé a dónde fue mi donación?",
                    "Iniciando sesión podés seguir el estado de tu donación y ver qué entidad la recibió."),
            List.of("¿Puedo donar varias cosas juntas?",
                    "Sí. Se registran en una sola carga y el sistema las separa automáticamente por subcategoría."));

    /** Pasos de "¿Cómo donar?". */
    private static final List<String> PASOS_PARA_DONAR = List.of(
            "Juntá lo que querés donar y revisá qué se acepta.",
            "Acercate al depósito con tus bienes y tu documento.",
            "Una persona administradora te registra (si todavía no tenés usuario) y carga tu donación.",
            "Iniciá sesión con los datos que te enviamos por email y seguí tu donación hasta que llegue a la entidad.");

    /** Objetos comunes que se pueden donar: {título, descripción, ícono}. */
    private static final List<List<String>> OBJETOS_COMUNES = List.of(
            List.of("Alimentos", "Fideos secos, arroz, legumbres secas, aceite vegetal, tomate en tetra-pack y harina.", "alimentos"),
            List.of("Vestimenta", "Camperas de abrigo, remeras, pantalones, ropa infantil y calzado en buen estado.", "vestimenta"),
            List.of("Mobiliario", "Sillas, mesas, bancos escolares y estantes.", "mobiliario"),
            List.of("Abrigo y descanso", "Colchones, frazadas y almohadas.", "abrigo"),
            List.of("Higiene y limpieza", "Papel higiénico, jabón y productos de limpieza cerrados.", "higiene"),
            List.of("Escolar y juguetes", "Útiles escolares, libros y juguetes en buen estado.", "escolar"));

    /** "Requisitos": preguntas frecuentes, pasos para donar y objetos comunes. */
    @GetMapping("/requisitos")
    public String requisitos(Model model) {
        model.addAttribute("preguntas", PREGUNTAS_FRECUENTES);
        model.addAttribute("pasos", PASOS_PARA_DONAR);
        model.addAttribute("objetos", OBJETOS_COMUNES);
        return "requisitos";
    }

    /** "Depósitos": página pública informativa con mapa y buscador por nombre o dirección. */
    @GetMapping("/depositos")
    public String depositos(Model model) {
        depositosService.cargarEn(model);
        return "depositos";
    }

    @GetMapping("/")
    public String inicio(Model model) {
        ResultadoDonaciones resultado = donacionesService.donacionesEntregadas();
        List<DonacionEntregada> donaciones = resultado.donaciones();
        model.addAttribute("destacadas", donaciones.subList(0, Math.min(4, donaciones.size())));
        model.addAttribute("totalEntregadas", donaciones.size());
        model.addAttribute("entregasNoDisponibles", resultado.servicioNoDisponible());
        model.addAttribute("accesos", ACCESOS);
        return "index";
    }

    @GetMapping("/donaciones-entregadas")
    public String donacionesEntregadas(Model model) {
        ResultadoDonaciones resultado = donacionesService.donacionesEntregadas();
        model.addAttribute("donaciones", resultado.donaciones());
        model.addAttribute("entregasNoDisponibles", resultado.servicioNoDisponible());
        return "donaciones-entregadas";
    }

    @GetMapping("/mapa-de-donaciones")
    public String mapaDeDonaciones(Model model) {
        ResultadoDonaciones resultado = donacionesService.donacionesEntregadas();
        model.addAttribute("donaciones", resultado.donaciones());
        model.addAttribute("donacionesMapa", resultado.donaciones().stream().map(DonacionEntregada::paraMapa).toList());
        model.addAttribute("entregasNoDisponibles", resultado.servicioNoDisponible());
        return "mapa-de-donaciones";
    }

    @GetMapping("/informacion-legal")
    public String informacionLegal() {
        return "informacion-legal";
    }

    // ---------- Ranking de donantes (público; lo calcula el servicio de incentivos) ----------

    /** Posición del podio (el diseño muestra 2º, 1º, 3º). */
    public static class Podio {
        public final int posicion;
        public final PosicionRanking entrada;

        Podio(int posicion, PosicionRanking entrada) {
            this.posicion = posicion;
            this.entrada = entrada;
        }
    }

    /** Opción del selector de mes: número (lo que viaja en ?mes=), nombre y si ese mes ya cerró en el año elegido. */
    public static class OpcionMes {
        public final int numero;
        public final String nombre;
        public final boolean cerrado;

        OpcionMes(int numero, String nombre, boolean cerrado) {
            this.numero = numero;
            this.nombre = nombre;
            this.cerrado = cerrado;
        }
    }

    /**
     * ?anio=2026&mes=11. Sin parámetros muestra el último mes cerrado.
     * Solo hay ranking de meses anteriores al actual: si se elige el mes en curso o uno futuro se avisa y no se consulta.
     */
    @GetMapping("/ranking-donantes")
    public String rankingDonantes(@RequestParam(required = false) Integer anio,
                                  @RequestParam(required = false) Integer mes, Model model) {
        YearMonth ultimoCerrado = rankingService.ultimoMesCerrado();
        List<Integer> anios = rankingService.aniosDisponibles();
        int anioElegido = anio != null && anios.contains(anio) ? anio : ultimoCerrado.getYear();
        int mesElegido = mes != null && mes >= 1 && mes <= 12 ? mes : ultimoCerrado.getMonthValue();
        YearMonth pedido = YearMonth.of(anioElegido, mesElegido);

        List<PosicionRanking> entradas = List.of();
        if (!rankingService.estaCerrado(pedido)) {
            model.addAttribute("error", RankingDonantesService.nombre(pedido) + " todavía no terminó: solo hay ranking de meses ya cerrados (hasta "
                    + RankingDonantesService.nombre(ultimoCerrado) + ").");
        } else {
            try {
                entradas = rankingService.ranking(pedido);
            } catch (HttpClientErrorException.BadRequest e) {
                model.addAttribute("error", "El servicio de incentivos no aceptó el mes elegido. Elegí un mes ya cerrado.");
            } catch (RestClientException e) {
                log.warn("No se pudo obtener el ranking de donantes de incentivos: {}", e.getMessage());
                model.addAttribute("datosDeDemostracion", true);
                entradas = datos.rankings.getOrDefault(RankingDonantesService.nombre(pedido), datos.rankings.values().iterator().next());
            }
        }

        List<OpcionMes> meses = new ArrayList<>();
        for (int m = 1; m <= 12; m++)
            meses.add(new OpcionMes(m, RankingDonantesService.nombreMes(m), rankingService.estaCerrado(YearMonth.of(anioElegido, m))));

        List<Podio> podio = new ArrayList<>();
        if (entradas.size() > 1) podio.add(new Podio(2, entradas.get(1)));
        if (!entradas.isEmpty()) podio.add(new Podio(1, entradas.get(0)));
        if (entradas.size() > 2) podio.add(new Podio(3, entradas.get(2)));
        model.addAttribute("anios", anios);
        model.addAttribute("meses", meses);
        model.addAttribute("anio", anioElegido);
        model.addAttribute("mes", mesElegido);
        model.addAttribute("mesNombre", RankingDonantesService.nombre(pedido));
        model.addAttribute("entradas", entradas);
        model.addAttribute("podio", podio);
        return "ranking-donantes";
    }
}