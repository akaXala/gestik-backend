package com.ipn.mx.catalogo.disponibilidad.controller;

import com.ipn.mx.catalogo.disponibilidad.dto.CreateOrUpdateDisponibilidadDTO;
import com.ipn.mx.catalogo.disponibilidad.dto.DisponibilidadDTO;
import com.ipn.mx.catalogo.disponibilidad.service.DisponibilidadService;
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
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/gestik")
@RequiredArgsConstructor
@Tag(name = "Disponibilidades", description = "Disponibilidad de soportes en las órdenes de servicio.")
public class DisponibilidadController {

    private final DisponibilidadService service;

    // GET http://localhost:8080/api/v1/gestik/disponibilidades
    @GetMapping("/disponibilidades")
    @Operation(summary = "Listar disponibilidades", description = "Devuelve todos los registros. Una lista vacía es 200 con [].")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de disponibilidades",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = DisponibilidadDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<DisponibilidadDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/disponibilidades/1
    @GetMapping("/disponibilidades/{id}")
    @Operation(summary = "Consultar la disponibilidad por id", description = "Un registro inexistente responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "La disponibilidad encontrada",
                    content = @Content(schema = @Schema(implementation = DisponibilidadDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La disponibilidad no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<DisponibilidadDTO> read(
            @Parameter(description = "Identificador de la disponibilidad", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/disponibilidades
    @PostMapping("/disponibilidades")
    @Operation(summary = "Crear la disponibilidad", description = "Un nombre que ya existe responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "La disponibilidad creada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe un registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<DisponibilidadDTO>> create(@Valid @RequestBody CreateOrUpdateDisponibilidadDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Disponibilidad creada correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/disponibilidades/1
    @PutMapping("/disponibilidades/{id}")
    @Operation(summary = "Actualizar la disponibilidad", description = "Un nombre que pertenece a otro registro responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "La disponibilidad actualizada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La disponibilidad no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe otro registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<DisponibilidadDTO>> update(
            @Parameter(description = "Identificador de la disponibilidad", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateDisponibilidadDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Disponibilidad actualizada correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/disponibilidades/1
    @DeleteMapping("/disponibilidades/{id}")
    @Operation(summary = "Eliminar la disponibilidad", description = "Borra la fila. Si otra tabla la usa, responde 409 y no se borra.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "La disponibilidad eliminada"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La disponibilidad no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "La disponibilidad está en uso y no se puede borrar",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador de la disponibilidad", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
