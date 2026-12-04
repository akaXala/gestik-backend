package com.ipn.mx.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pone en cada respuesta de error documentada un ejemplo acorde con su código HTTP y su ruta.
 * Sin esto Swagger mostraría en todas el mismo ejemplo fijo del esquema {@code ErrorResponse}.
 * Al ser global, también cubre los endpoints de las specs siguientes sin tocar sus controllers.
 */
@Component
public class EjemplosErrorCustomizer implements OpenApiCustomizer {

    private static final String REF_ERROR = "#/components/schemas/ErrorResponse";
    private static final String FECHA = "2026-12-02T10:15:30";

    @Override
    public void customise(OpenAPI openApi) {
        if (openApi.getPaths() == null) {
            return;
        }
        openApi.getPaths().forEach((ruta, item) -> item.readOperations().forEach(operacion -> {
            documentarSeguridad(ruta, operacion);
            documentarErrores(ruta, operacion);
        }));
    }

    /** Toda la API exige credenciales: 401 y 403 se agregan aquí para no repetirlos en cada controller. */
    private static void documentarSeguridad(String ruta, Operation operacion) {
        if (operacion.getResponses() == null) {
            return;
        }
        operacion.getResponses().addApiResponse("401", respuestaError("Credenciales ausentes o inválidas"));
        // /auth/me lo puede usar cualquier usuario autenticado
        if (!ruta.endsWith("/auth/me")) {
            operacion.getResponses().addApiResponse("403", respuestaError("El rol no tiene permiso"));
        }
    }

    private static ApiResponse respuestaError(String descripcion) {
        return new ApiResponse().description(descripcion).content(new Content()
                .addMediaType("*/*", new MediaType().schema(new Schema<>().$ref(REF_ERROR))));
    }

    /** Asigna el ejemplo a cada respuesta de la operación cuyo esquema sea {@code ErrorResponse}. */
    private static void documentarErrores(String ruta, Operation operacion) {
        if (operacion.getResponses() == null) {
            return;
        }
        boolean conCuerpo = operacion.getRequestBody() != null;
        operacion.getResponses().forEach((codigo, respuesta) -> {
            Map<String, Object> ejemplo = ejemplo(codigo, ruta, conCuerpo);
            if (ejemplo == null || respuesta.getContent() == null) {
                return;
            }
            respuesta.getContent().values().stream()
                    .filter(EjemplosErrorCustomizer::esError)
                    .forEach(tipo -> tipo.setExample(ejemplo));
        });
    }

    private static boolean esError(MediaType tipo) {
        return tipo.getSchema() != null && REF_ERROR.equals(tipo.getSchema().get$ref());
    }

    private static Map<String, Object> ejemplo(String codigo, String ruta, boolean conCuerpo) {
        // {id}, {idOrden}… → 5, para que el ejemplo parezca una ruta real
        String rutaEjemplo = ruta.replaceAll("\\{[^}]+}", "5");
        return switch (codigo) {
            case "401" -> armar(401, "Unauthorized", "Credenciales ausentes o inválidas", List.of(), rutaEjemplo);
            case "403" -> armar(403, "Forbidden", "Tu rol no tiene permiso para esta operación", List.of(),
                    rutaEjemplo);
            case "400" -> conCuerpo
                    ? armar(400, "Bad Request", "Datos inválidos",
                            List.of("El campo nombre no puede estar vacío"), rutaEjemplo)
                    : armar(400, "Bad Request", "El parámetro 'id' tiene un valor inválido", List.of(), rutaEjemplo);
            case "404" -> armar(404, "Not Found", "El registro 5 no existe", List.of(), rutaEjemplo);
            case "409" -> armar(409, "ERROR: duplicate key value violates unique constraint \"nombre_key\"",
                    "La operación viola una restricción de la base de datos", List.of(), rutaEjemplo);
            case "413" -> armar(413, "Content Too Large", "El archivo excede el tamaño máximo permitido",
                    List.of(), rutaEjemplo);
            case "500" -> armar(500, "Internal Server Error", "Ocurrió un error inesperado", List.of(), rutaEjemplo);
            default -> null;
        };
    }

    private static Map<String, Object> armar(int estatus, String error, String mensaje, List<String> errores,
                                             String ruta) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("fecha", FECHA);
        cuerpo.put("estatus", estatus);
        cuerpo.put("error", error);
        cuerpo.put("mensaje", mensaje);
        cuerpo.put("errores", errores);
        cuerpo.put("ruta", ruta);
        return cuerpo;
    }
}
