package com.ddsi.donaciones.broker;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;


@Component
public class RegistroInstanciasLogistica {

    private final Path archivo;

    private final LinkedHashSet<String> instancias = new LinkedHashSet<>();

    public RegistroInstanciasLogistica(LogisticaBrokerProperties props) {
        this.archivo = Path.of(props.getArchivoRegistro());
        cargar();
    }

    public synchronized void registrar(String instancia) {
        instancias.remove(instancia);
        instancias.add(instancia);
        guardar();
    }

    public synchronized List<String> conRutas() {
        List<String> lista = new ArrayList<>(instancias);
        Collections.reverse(lista);
        return lista;
    }

    public synchronized Optional<String> ultima() {
        return conRutas().stream().findFirst();
    }

    public synchronized boolean tieneRutas(String instancia) {
        return instancias.contains(instancia);
    }

    private void cargar() {
        if (!Files.exists(archivo)) {
            return;
        }

        try {
            Files.readAllLines(archivo, StandardCharsets.UTF_8).stream()
                    .map(String::trim)
                    .filter(linea -> !linea.isEmpty())
                    .forEach(instancias::add);
            System.out.println("[broker-logistica] Instancias con rutas recuperadas de " + archivo + ": " + instancias);
        } catch (IOException e) {
            System.out.println("[broker-logistica] No se pudo leer " + archivo + " (" + e.getMessage() + "), se empieza sin instancias asociadas");
        }
    }

    private void guardar() {
        try {
            Path carpeta = archivo.toAbsolutePath().getParent();
            if (carpeta != null) {
                Files.createDirectories(carpeta);
            }

            Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
            Files.write(temporal, instancias, StandardCharsets.UTF_8);
            try {
                Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.out.println("[broker-logistica] No se pudo guardar " + archivo + " (" + e.getMessage() + "). La asociación queda solo en memoria");
        }
    }
}
