package com.ipn.mx.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EjemplosErrorCustomizerTest {

    private static MediaType conEsquema(String ref) {
        return new MediaType().schema(new Schema<>().$ref(ref));
    }

    private static ApiResponse respuesta(MediaType tipo) {
        return new ApiResponse().content(new Content().addMediaType("*/*", tipo));
    }

    @Test
    void cadaErrorRecibeUnEjemploDeSuCodigoYSuRuta() {
        MediaType error400Get = conEsquema("#/components/schemas/ErrorResponse");
        MediaType error404Get = conEsquema("#/components/schemas/ErrorResponse");
        MediaType error400Post = conEsquema("#/components/schemas/ErrorResponse");
        MediaType ok200 = conEsquema("#/components/schemas/SucursalDTO");

        Operation get = new Operation().responses(new ApiResponses()
                .addApiResponse("200", respuesta(ok200))
                .addApiResponse("400", respuesta(error400Get))
                .addApiResponse("404", respuesta(error404Get)));
        Operation post = new Operation().requestBody(new RequestBody())
                .responses(new ApiResponses().addApiResponse("400", respuesta(error400Post)));
        OpenAPI api = new OpenAPI().paths(new Paths()
                .addPathItem("/api/v1/gestik/sucursales/{id}", new PathItem().get(get))
                .addPathItem("/api/v1/gestik/sucursales", new PathItem().post(post)));

        new EjemplosErrorCustomizer().customise(api);

        Map<?, ?> ejemplo400Get = (Map<?, ?>) error400Get.getExample();
        assertEquals(400, ejemplo400Get.get("estatus"));
        assertEquals("El parámetro 'id' tiene un valor inválido", ejemplo400Get.get("mensaje"));
        assertEquals("/api/v1/gestik/sucursales/5", ejemplo400Get.get("ruta"));

        Map<?, ?> ejemplo404 = (Map<?, ?>) error404Get.getExample();
        assertEquals(404, ejemplo404.get("estatus"));
        assertEquals("Not Found", ejemplo404.get("error"));

        Map<?, ?> ejemplo400Post = (Map<?, ?>) error400Post.getExample();
        assertEquals("Datos inválidos", ejemplo400Post.get("mensaje"));
        assertEquals("/api/v1/gestik/sucursales", ejemplo400Post.get("ruta"));

        assertNull(ok200.getExample());
    }
}
