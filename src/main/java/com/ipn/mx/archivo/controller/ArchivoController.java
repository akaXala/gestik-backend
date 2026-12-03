package com.ipn.mx.archivo.controller;

import com.ipn.mx.archivo.dto.ArchivoDTO;
import com.ipn.mx.archivo.dto.ArchivoDescargaDTO;
import com.ipn.mx.archivo.service.ArchivoService;
import com.ipn.mx.utilerias.dto.ErrorResponse;
import com.ipn.mx.utilerias.dto.MensajeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/gestik")
@RequiredArgsConstructor
@Tag(name = "Archivos", description = "Comprobantes de órdenes de servicio y entregas, guardados en la base de datos.")
public class ArchivoController {

    private final ArchivoService service;

    // POST http://localhost:8080/api/v1/gestik/ordenes-servicio/1/archivos
    @PostMapping(value = "/ordenes-servicio/{id}/archivos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir un archivo a una orden de servicio",
            description = "Solo JPEG, PNG o PDF (se revisa el contenido, no la extensión), de hasta 5 MB.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Archivo guardado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Sin archivo, vacío, tipo no admitido, empleado no disponible o petición no multipart",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La orden no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El mismo archivo ya está adjunto a la orden",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "413", description = "El archivo supera los 5 MB",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<ArchivoDTO>> createEnOrden(
            @Parameter(description = "Identificador del folio", example = "1") @PathVariable Integer id,
            @Parameter(description = "Archivo JPEG, PNG o PDF") @RequestPart("archivo") MultipartFile archivo,
            @Parameter(description = "Empleado que lo sube (opcional)", example = "1")
            @RequestParam(required = false) Integer idEmpleado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new MensajeResponse<>("Archivo guardado correctamente",
                service.subirAOrden(id, archivo, idEmpleado)));
    }

    // GET http://localhost:8080/api/v1/gestik/ordenes-servicio/1/archivos
    @GetMapping("/ordenes-servicio/{id}/archivos")
    @Operation(summary = "Listar los archivos de una orden de servicio", description = "Solo metadatos, sin el contenido.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Archivos activos",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ArchivoDTO.class)))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La orden no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<ArchivoDTO>> readAllDeOrden(
            @Parameter(description = "Identificador del folio", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.listarDeOrden(id));
    }

    // POST http://localhost:8080/api/v1/gestik/entregas/1/archivos
    @PostMapping(value = "/entregas/{id}/archivos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir un archivo a una entrega",
            description = "Solo JPEG, PNG o PDF (se revisa el contenido, no la extensión), de hasta 5 MB.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Archivo guardado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Sin archivo, vacío, tipo no admitido, empleado no disponible o petición no multipart",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La entrega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El mismo archivo ya está adjunto a la entrega",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "413", description = "El archivo supera los 5 MB",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<ArchivoDTO>> createEnEntrega(
            @Parameter(description = "Identificador del folio", example = "1") @PathVariable Integer id,
            @Parameter(description = "Archivo JPEG, PNG o PDF") @RequestPart("archivo") MultipartFile archivo,
            @Parameter(description = "Empleado que lo sube (opcional)", example = "1")
            @RequestParam(required = false) Integer idEmpleado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new MensajeResponse<>("Archivo guardado correctamente",
                service.subirAEntrega(id, archivo, idEmpleado)));
    }

    // GET http://localhost:8080/api/v1/gestik/entregas/1/archivos
    @GetMapping("/entregas/{id}/archivos")
    @Operation(summary = "Listar los archivos de una entrega", description = "Solo metadatos, sin el contenido.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Archivos activos",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ArchivoDTO.class)))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La entrega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<ArchivoDTO>> readAllDeEntrega(
            @Parameter(description = "Identificador del folio", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.listarDeEntrega(id));
    }

    // GET http://localhost:8080/api/v1/gestik/archivos/1
    @GetMapping("/archivos/{id}")
    @Operation(summary = "Descargar un archivo",
            description = "Devuelve el contenido original con su tipo y nombre.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contenido del archivo", content = {
                    @Content(mediaType = "image/jpeg", schema = @Schema(type = "string", format = "binary")),
                    @Content(mediaType = "image/png", schema = @Schema(type = "string", format = "binary")),
                    @Content(mediaType = "application/pdf", schema = @Schema(type = "string", format = "binary"))}),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El archivo no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<byte[]> read(
            @Parameter(description = "Identificador del archivo", example = "1") @PathVariable Integer id) {
        ArchivoDescargaDTO archivo = service.descargar(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(archivo.tipoMime()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename(archivo.nombre(), StandardCharsets.UTF_8).build().toString())
                // El navegador no debe reinterpretar como otra cosa un archivo subido por un tercero
                .header("X-Content-Type-Options", "nosniff")
                .body(archivo.contenido());
    }

    // DELETE http://localhost:8080/api/v1/gestik/archivos/1
    @DeleteMapping("/archivos/{id}")
    @Operation(summary = "Eliminar un archivo", description = "Borrado lógico.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Archivo eliminado"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El archivo no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del archivo", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
