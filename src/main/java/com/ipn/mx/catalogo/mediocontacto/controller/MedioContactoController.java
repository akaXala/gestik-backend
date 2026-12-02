package com.ipn.mx.catalogo.mediocontacto.controller;

import com.ipn.mx.catalogo.mediocontacto.dto.CreateOrUpdateMedioContactoDTO;
import com.ipn.mx.catalogo.mediocontacto.dto.MedioContactoDTO;
import com.ipn.mx.catalogo.mediocontacto.service.MedioContactoService;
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
@Tag(name = "Medios de contacto", description = "Medios por los que llega un cliente (mostrador, WhatsApp, teléfono, Facebook).")
public class MedioContactoController {

    private final MedioContactoService service;

    // GET http://localhost:8080/api/v1/gestik/medios-contacto
    @GetMapping("/medios-contacto")
    @Operation(summary = "Listar medios de contacto", description = "Devuelve solo los registros activos. Una lista vacía es 200 con [].")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de medios de contacto",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = MedioContactoDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<MedioContactoDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/medios-contacto/1
    @GetMapping("/medios-contacto/{id}")
    @Operation(summary = "Consultar el medio de contacto por id", description = "Un registro inexistente o inactivo responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El medio de contacto encontrado",
                    content = @Content(schema = @Schema(implementation = MedioContactoDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El medio de contacto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MedioContactoDTO> read(
            @Parameter(description = "Identificador de el medio de contacto", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/medios-contacto
    @PostMapping("/medios-contacto")
    @Operation(summary = "Crear el medio de contacto", description = "Un nombre que ya existe responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "El medio de contacto creado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe un registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<MedioContactoDTO>> create(@Valid @RequestBody CreateOrUpdateMedioContactoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Medio de contacto creado correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/medios-contacto/1
    @PutMapping("/medios-contacto/{id}")
    @Operation(summary = "Actualizar el medio de contacto", description = "Un nombre que pertenece a otro registro responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El medio de contacto actualizado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El medio de contacto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe otro registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<MedioContactoDTO>> update(
            @Parameter(description = "Identificador de el medio de contacto", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateMedioContactoDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Medio de contacto actualizado correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/medios-contacto/1
    @DeleteMapping("/medios-contacto/{id}")
    @Operation(summary = "Eliminar el medio de contacto", description = "Borrado lógico: el registro queda inactivo y deja de aparecer en los listados.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "El medio de contacto eliminado"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El medio de contacto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador de el medio de contacto", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
