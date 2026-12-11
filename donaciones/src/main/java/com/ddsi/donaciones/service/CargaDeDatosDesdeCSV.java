package com.ddsi.donaciones.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import jakarta.transaction.Transactional;
import com.ddsi.donaciones.repository.DonanteRepository;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.dto.ContactoIncentivosDTO;
import com.ddsi.donaciones.dto.DonanteIncentivosDTO;
import com.ddsi.donaciones.dto.DonanteIncentivosPutDTO;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import com.ddsi.donaciones.errors.ErrorConexionConIncentivosException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
@Service
public class CargaDeDatosDesdeCSV implements CargaDeDatos {

    private final DonanteRepository repository;
    private final IncentivosService incentivosService;

    @PersistenceContext
    private EntityManager em;

    public CargaDeDatosDesdeCSV(DonanteRepository repository, IncentivosService incentivosService) {
        this.repository = repository;
        this.incentivosService = incentivosService;
    }

    @Override
    @Transactional // todo o nada: si algo falla se revierte el archivo entero
    public ResultadoCarga cargarDonantes(String origen) {
        return procesar(origen, true, null);
    }

    @Override
    @Transactional
    public ResultadoCarga cargarDonantes(String origen, ProgresoCarga progreso) {
        return procesar(origen, true, progreso);
    }

    @Override
    public ResultadoCarga validarDatos(String origen) {
        return procesar(origen, false, null);
    }

    @Override
    public ResultadoCarga validarDatos(String origen, ProgresoCarga progreso) {
        return procesar(origen, false, progreso);
    }

    private ResultadoCarga procesar(String origen, boolean persistir, ProgresoCarga progreso) {
        List<Map<String, String>> filas = leerCSV(origen);

        // El avance se informa en filas del archivo (0..total), no en pasos internos: así "X de Y" coincide con
        // la cantidad de filas que cargó la persona. Leer y validar las filas es instantáneo; lo que tarda es
        // guardar cada donante (y avisar a incentivos), así que el avance se mide sobre esa etapa.
        int totalFilas = filas.size();
        avisar(progreso, 0, totalFilas);

        // Un mismo email puede venir varias veces en el archivo: se queda la última fila.
        Map<String, Donante> porEmail = new LinkedHashMap<>();
        List<String> errores = new ArrayList<>();
        int repetidos = 0;
        int nroLinea = 1; // la línea 1 es el encabezado

        for (Map<String, String> fila : filas) {
            nroLinea++;
            try {
                Donante donante = construirDonante(fila);
                if (porEmail.put(donante.getMail(), donante) != null) {
                    repetidos++;
                }
            } catch (RuntimeException e) {
                errores.add("Línea " + nroLinea + ": "
                        + (e.getMessage() != null ? e.getMessage() : "datos inválidos"));
            }
        }

        Map<String, Donante> existentes = repository.findAll().stream()
                .collect(Collectors.toMap(Donante::getMail, d -> d));

        int nuevos = 0;
        int actualizados = 0;
        List<ResultadoCarga.DonanteCargado> cargados = new ArrayList<>();
        int unicos = porEmail.size();
        int guardados = 0;
        for (Donante d : porEmail.values()) {
            Donante existente = existentes.get(d.getMail());
            if (existente != null) {
                actualizados++;
                if (persistir) actualizarYNotificar(existente, d, errores);
                cargados.add(new ResultadoCarga.DonanteCargado(existente.getId(), existente.getMail(), nombreDe(existente), false));
            } else {
                nuevos++;
                if (persistir) {
                    em.persist(d); // IDENTITY: los ids de los contactos ya existen tras el persist
                    notificarAlta(d, errores);
                }
                cargados.add(new ResultadoCarga.DonanteCargado(d.getId(), d.getMail(), nombreDe(d), true));
            }
            guardados++;
            if (persistir && guardados % 250 == 0) em.flush();
            // Las filas repetidas o con error no se guardan: se dan por procesadas en proporción, así el avance
            // es lineal y termina exactamente en el total de filas.
            avisar(progreso, (int) ((long) guardados * totalFilas / unicos), totalFilas);
        }

        avisar(progreso, totalFilas, totalFilas);
        return new ResultadoCarga(filas.size(), nuevos, actualizados, repetidos, errores, cargados);
    }

    private void notificarAlta(Donante d, List<String> errores) {
        try {
            incentivosService.enviarDonante(new DonanteIncentivosDTO(d.getId(), nombreDe(d)));
            for (Contacto c : d.getMediosDeContacto()) {
                enviarContacto(d.getId(), c);
            }
        } catch (ErrorConexionConIncentivosException e) {
            errores.add("Donante " + d.getMail() + ": no se pudo avisar el alta a incentivos");
        }
    }

    private void actualizarYNotificar(Donante existente, Donante nuevo, List<String> errores) {
        String nombreAntes = nombreDe(existente);
        Set<Long> idsAntes = existente.getMediosDeContacto().stream()
                .map(Contacto::getId).collect(Collectors.toSet());

        actualizar(existente, nuevo);

        // los contactos nuevos recién tienen id después del flush
        if (existente.getMediosDeContacto().stream().anyMatch(c -> c.getId() == null)) em.flush();

        Set<Long> idsDespues = existente.getMediosDeContacto().stream()
                .map(Contacto::getId).collect(Collectors.toSet());
        String nombreDespues = nombreDe(existente);

        try {
            if (!Objects.equals(nombreAntes, nombreDespues)) {
                incentivosService.actualizarDonante(existente.getId(), new DonanteIncentivosPutDTO(nombreDespues));
            }
            for (Long id : idsAntes) {
                if (!idsDespues.contains(id)) incentivosService.eliminarContacto(id);
            }
            for (Contacto c : existente.getMediosDeContacto()) {
                if (!idsAntes.contains(c.getId())) enviarContacto(existente.getId(), c);
            }
        } catch (ErrorConexionConIncentivosException e) {
            errores.add("Donante " + existente.getMail() + ": no se pudo sincronizar la modificación con incentivos");
        }
    }

    private void enviarContacto(UUID idDonante, Contacto c) {
        incentivosService.enviarContacto(idDonante,
                new ContactoIncentivosDTO(c.getId(), c.getDireccion(), c.getTipoContacto().toString()));
    }

    private String nombreDe(Donante d) {
        if (d instanceof PersonaHumana h) return h.getNombreYApellido();
        if (d instanceof PersonaJuridica j) return j.getRazonSocial();
        return d.getMail();
    }

    private void avisar(ProgresoCarga progreso, int procesadas, int total) {
        if (progreso != null) progreso.actualizar(procesadas, total);
    }

    // si ya existe el mail se actualizan sólo los datos que trae el CSV (documento, nombre y teléfono)
    private void actualizar(Donante existente, Donante nuevo) {
        existente.getDocumento().setTipoDocumento(nuevo.getDocumento().getTipoDocumento());
        existente.getDocumento().setNumeroDocumento(nuevo.getDocumento().getNumeroDocumento());

        if (existente instanceof PersonaHumana h && nuevo instanceof PersonaHumana n) {
            h.setNombreYApellido(n.getNombreYApellido());
        } else if (existente instanceof PersonaJuridica j && nuevo instanceof PersonaJuridica n) {
            j.setRazonSocial(n.getRazonSocial());
        }

        List<Contacto> telefonosNuevos = nuevo.getMediosDeContacto().stream()
                .filter(c -> c.getTipoContacto() == TipoContacto.TELEFONO)
                .toList();

        if (!telefonosNuevos.isEmpty()) { // si el CSV no trae teléfono, se conserva el que ya tenía
            existente.getMediosDeContacto().stream()
                    .filter(c -> c.getTipoContacto() == TipoContacto.TELEFONO)
                    .filter(c -> !telefonosNuevos.contains(c))
                    .filter(c -> !(existente instanceof PersonaHumana h && c.equals(h.getMedioPredeterminado())))
                    .toList()
                    .forEach(existente::eliminarContacto);
        }

        nuevo.getMediosDeContacto().forEach(existente::agregarContacto);
    }

    private Donante construirDonante(Map<String, String> fila) {
        String tipoPersona = fila.getOrDefault("TipoPersona", "").trim().toUpperCase();
        String tipoDocStr  = fila.getOrDefault("TipoDoc", "").trim().toUpperCase();
        String nroDoc      = fila.getOrDefault("Documento", "").trim();
        String nombre      = fila.getOrDefault("Nombre/Razón Social", "").trim();
        String mail        = fila.getOrDefault("Email", "").trim().toLowerCase();
        String telefono    = fila.getOrDefault("Teléfono", "").trim();

        if (mail.isEmpty()) throw new IllegalArgumentException("falta el Email");
        if (nroDoc.isEmpty()) throw new IllegalArgumentException("falta el Documento");
        if (nombre.isEmpty()) throw new IllegalArgumentException("falta el Nombre/Razón Social");

        Documento documento = new Documento(parsearTipoDocumento(tipoDocStr), nroDoc);

        // Los constructores de dominio exigen que el contacto de mail ya esté en la lista
        Contacto cMail = new Contacto(mail, TipoContacto.MAIL);
        List<Contacto> contactos = new ArrayList<>(List.of(cMail));
        if (!telefono.isEmpty()) contactos.add(new Contacto(telefono, TipoContacto.TELEFONO));

        return switch (tipoPersona) {
            case "HUMANA" -> new PersonaHumana(mail, documento, nombre, null , Genero.OTRO,
                    null, cMail, contactos);
            case "JURIDICA" -> new PersonaJuridica(mail, documento, nombre,
                    null, null, new ArrayList<>(), contactos);
            default -> throw new IllegalArgumentException("tipo de persona desconocido: '" + tipoPersona + "'");
        };
    }

    private TipoDocumento parsearTipoDocumento(String valor) {
        try {
            return TipoDocumento.valueOf(valor);
        } catch (IllegalArgumentException e) {
            return TipoDocumento.OTRO;
        }
    }

    private List<Map<String, String>> leerCSV(String path) {
        List<Map<String, String>> filas = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(Path.of(path), StandardCharsets.UTF_8)) {
            String headerLine = br.readLine();
            if (headerLine == null) throw new UnprocessableEntityException("El archivo CSV está vacío: " + path);

            headerLine = headerLine.replace("\uFEFF", ""); // eliminar BOM UTF-8

            String delimitador = headerLine.contains(";") ? ";" : ",";
            String[] headers   = headerLine.split(delimitador, -1);

            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] valores = linea.split(delimitador, -1);
                Map<String, String> fila = new HashMap<>();
                for (int i = 0; i < headers.length; i++) {
                    fila.put(headers[i].trim(), i < valores.length ? valores[i].trim() : "");
                }
                filas.add(fila);
            }
        } catch (NoSuchFileException e) {
            throw new UnprocessableEntityException("No se encontró el archivo: " + path); //TODO definir como resolver estas excepciones
        } catch (IOException e) {
            throw new UncheckedIOException("Error leyendo el CSV: " + path, e);
        }

        return filas;
    }
}
