package com.ddsi.frontend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Catbox simulado: los tests no suben nada a internet. */
class AlmacenFotosTest {

    private static final String API = "https://catbox.moe/user/api.php";

    private RestClient.Builder builder;
    private MockRestServiceServer catbox;

    @BeforeEach
    void setUp() {
        builder = RestClient.builder().baseUrl(API);
        catbox = MockRestServiceServer.bindTo(builder).build();
    }

    private static MockMultipartFile jpg() {
        return new MockMultipartFile("foto", "IMG_1.JPEG", "image/jpeg", new byte[]{1, 2, 3});
    }

    @Test
    void subeLaFotoACatboxYDevuelveElLink() throws Exception {
        AlmacenFotos almacen = new AlmacenFotos(builder, "");
        catbox.expect(requestTo(API)).andExpect(method(HttpMethod.POST))
                .andExpect(header("Content-Type", containsString("multipart/form-data")))
                .andExpect(content().string(allOf(
                        containsString("name=\"reqtype\""), containsString("fileupload"),
                        containsString("name=\"fileToUpload\"; filename=\"foto.jpg\""),
                        not(containsString("name=\"userhash\"")))))
                .andRespond(withSuccess("https://files.catbox.moe/abc123.jpg\n", MediaType.TEXT_PLAIN));

        assertEquals("https://files.catbox.moe/abc123.jpg", almacen.guardar(jpg()));
        catbox.verify();
    }

    @Test
    void mandaElUserhashSiEstaConfigurado() throws Exception {
        AlmacenFotos almacen = new AlmacenFotos(builder, " hash123 ");
        catbox.expect(requestTo(API))
                .andExpect(content().string(allOf(containsString("name=\"userhash\""), containsString("hash123"))))
                .andRespond(withSuccess("https://files.catbox.moe/x.png", MediaType.TEXT_PLAIN));

        almacen.guardar(new MockMultipartFile("foto", "a.png", "image/png", new byte[]{1}));
        catbox.verify();
    }

    @Test
    void fallaSiCatboxNoDevuelveUnLinkOResponseConError() {
        AlmacenFotos almacen = new AlmacenFotos(builder, "");
        catbox.expect(requestTo(API)).andRespond(withSuccess("File type not allowed", MediaType.TEXT_PLAIN));
        assertThrows(IOException.class, () -> almacen.guardar(jpg()));

        catbox.reset();
        catbox.expect(requestTo(API)).andRespond(withStatus(HttpStatus.PRECONDITION_FAILED));
        assertThrows(RestClientException.class, () -> almacen.guardar(jpg()));
    }

    @Test
    void rechazaFormatosQueElNavegadorNoMuestraSinSubirlos() {
        AlmacenFotos almacen = new AlmacenFotos(builder, "");
        assertThrows(IllegalArgumentException.class, () ->
                almacen.guardar(new MockMultipartFile("foto", "f.heic", "image/heic", new byte[]{1})));
        catbox.verify(); // no hubo ninguna llamada
    }

    @Test
    void paraMostrarLimpiaElLink() {
        assertEquals("https://files.catbox.moe/a.jpg", AlmacenFotos.paraMostrar(" \"https://files.catbox.moe/a.jpg\" "));
        assertNull(AlmacenFotos.paraMostrar(null));
        assertNull(AlmacenFotos.paraMostrar("  "));
    }
}
