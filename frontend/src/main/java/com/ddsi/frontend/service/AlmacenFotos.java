package com.ddsi.frontend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

/**
 * Guarda las fotos de confirmación de recepción y las publica en /fotos-recepcion/**.
 * Logística recibe la URL de la foto (PUT /entregas/{uuid}/foto), no el archivo.
 * Carpeta: frontend.fotos.directorio. URL pública del frontend: frontend.url-publica.
 */
@Configuration
public class AlmacenFotos implements WebMvcConfigurer {

    private final Path directorio;
    private final String urlPublica;

    public AlmacenFotos(@Value("${frontend.fotos.directorio:./fotos-recepcion}") String directorio,
                        @Value("${frontend.url-publica:http://127.0.0.1:8084}") String urlPublica) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
        this.urlPublica = urlPublica.endsWith("/") ? urlPublica.substring(0, urlPublica.length() - 1) : urlPublica;
    }

    /** Guarda la foto y devuelve su URL pública. */
    public String guardar(MultipartFile foto) throws IOException {
        Files.createDirectories(directorio);
        String original = foto.getOriginalFilename() == null ? "" : foto.getOriginalFilename().toLowerCase(Locale.ROOT);
        String extension = original.endsWith(".png") ? ".png" : original.endsWith(".webp") ? ".webp" : ".jpg";
        String nombre = UUID.randomUUID() + extension;
        foto.transferTo(directorio.resolve(nombre));
        return urlPublica + "/fotos-recepcion/" + nombre;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/fotos-recepcion/**").addResourceLocations(directorio.toUri().toString());
    }
}
