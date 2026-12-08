package com.ddsi.frontend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;

/**
 * Sube las fotos (recepción de entregas y cualquier otra imagen) a Catbox y devuelve el link público.
 * Los servicios guardan solo ese link (logística: PUT /entregas/{uuid}/foto), igual que las fotos de los bienes
 * que se cargan desde el back: así una imagen no depende del disco del frontend y sobrevive a reconstrucciones.
 * API de Catbox: POST multipart a frontend.fotos.catbox.url con reqtype=fileupload, fileToUpload y userhash
 * opcional (si se configura, las fotos quedan asociadas a esa cuenta de Catbox).
 */
@Service
public class AlmacenFotos {

    /** Formatos que los navegadores muestran (HEIC de iPhone, por ejemplo, no se ve en una página web). */
    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp");

    private final RestClient catbox;
    private final String userhash;

    @Autowired
    public AlmacenFotos(@Value("${frontend.fotos.catbox.url:https://catbox.moe/user/api.php}") String url,
                        @Value("${frontend.fotos.catbox.userhash:}") String userhash,
                        @Value("${frontend.fotos.catbox.timeout:60s}") Duration timeout) {
        this(RestClient.builder().baseUrl(url).requestFactory(fabrica(timeout)), userhash);
    }

    /** Para tests: permite enlazar el builder a un servidor simulado. */
    AlmacenFotos(RestClient.Builder builder, String userhash) {
        this.catbox = builder.build();
        this.userhash = userhash == null ? "" : userhash.trim();
    }

    private static SimpleClientHttpRequestFactory fabrica(Duration timeout) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(10));
        fabrica.setReadTimeout(timeout);
        return fabrica;
    }

    /**
     * Sube la foto a Catbox y devuelve su link (https://files.catbox.moe/...). Solo acepta JPG, PNG o WEBP.
     *
     * @throws IllegalArgumentException si el formato no se puede mostrar en una página
     * @throws IOException              si no se pudo leer el archivo o Catbox no devolvió un link
     * @throws RestClientException      si Catbox no respondió o devolvió un error
     */
    public String guardar(MultipartFile foto) throws IOException {
        String extension = validar(foto);
        byte[] bytes = foto.getBytes();
        String nombre = "foto" + extension;
        ByteArrayResource archivo = new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return nombre; // Catbox toma la extensión del link del nombre del archivo
            }
        };
        MultiValueMap<String, Object> partes = new LinkedMultiValueMap<>();
        partes.add("reqtype", "fileupload");
        if (!userhash.isEmpty()) partes.add("userhash", userhash);
        partes.add("fileToUpload", archivo);

        String respuesta = catbox.post().contentType(MediaType.MULTIPART_FORM_DATA).body(partes)
                .retrieve().body(String.class);
        String link = respuesta == null ? "" : respuesta.trim();
        if (!link.startsWith("https://") && !link.startsWith("http://")) {
            throw new IOException("Catbox no devolvió un link: " + (link.length() > 200 ? link.substring(0, 200) : link));
        }
        return link;
    }

    /** Verifica que la foto tenga un formato que el navegador pueda mostrar y devuelve su extensión. */
    public static String validar(MultipartFile foto) {
        String extension = foto == null ? null : extension(foto);
        if (extension == null) {
            throw new IllegalArgumentException("La foto tiene que ser JPG, PNG o WEBP");
        }
        return extension;
    }

    /** Link listo para usar en un &lt;img&gt;: sin espacios ni comillas sobrantes; null si no hay foto. */
    public static String paraMostrar(String url) {
        if (url == null) return null;
        String limpia = url.trim().replace("\"", "");
        return limpia.isEmpty() ? null : limpia;
    }

    private static String extension(MultipartFile foto) {
        String tipo = foto.getContentType() == null ? "" : foto.getContentType().toLowerCase(Locale.ROOT);
        if (EXTENSIONES.containsKey(tipo)) return EXTENSIONES.get(tipo);
        String original = foto.getOriginalFilename() == null ? "" : foto.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (original.endsWith(".jpg") || original.endsWith(".jpeg")) return ".jpg";
        if (original.endsWith(".png")) return ".png";
        if (original.endsWith(".webp")) return ".webp";
        return null;
    }
}
