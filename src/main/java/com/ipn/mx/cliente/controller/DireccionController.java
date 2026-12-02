package com.ipn.mx.cliente.controller;

import com.ipn.mx.cliente.dto.CreateOrUpdateDireccionDTO;
import com.ipn.mx.cliente.dto.DireccionDTO;
import com.ipn.mx.cliente.service.DireccionService;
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
@Tag(name = "Direcciones", description = "Domicilios de un cliente; siempre se manejan a través de su dueño.")
public class DireccionController {

    private final DireccionService service;

    // GET http://localhost:8080/api/v1/gestik/clientes/1/direcciones
    @GetMapping("/clientes/{id}/direcciones")
    @Operation(summary = "Listar las direcciones de un cliente",
            description = "Direcciones activas ordenadas por id; sin ninguna da 200 con [].")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de direcciones",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = DireccionDTO.class)))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El cliente no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<DireccionDTO>> readAll(
            @Parameter(description = "Identificador del cliente", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findAll(id));
    }

    // GET http://localhost:8080/api/v1/gestik/clientes/1/direcciones/1
    @GetMapping("/clientes/{id}/direcciones/{idDireccion}")
    @Operation(summary = "Consultar una dirección",
            description = "La dirección de otro cliente, inexistente o inactiva responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dirección encontrada",
                    content = @Content(schema = @Schema(implementation = DireccionDTO.class))),
            @ApiResponse(responseCode = "400", description = "Un id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El cliente no existe o la dirección no es suya",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<DireccionDTO> read(
            @Parameter(description = "Identificador del cliente", example = "1") @PathVariable Integer id,
            @Parameter(description = "Identificador de una dirección de ese cliente", example = "1")
            @PathVariable Integer idDireccion) {
        return ResponseEntity.ok(service.findById(id, idDireccion));
    }

    // POST http://localhost:8080/api/v1/gestik/clientes/1/direcciones
    @PostMapping("/clientes/{id}/direcciones")
    @Operation(summary = "Agregar una dirección",
            description = "El dueño es el cliente de la ruta; `referencias` es opcional.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Dirección creada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El cliente no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<DireccionDTO>> create(
            @Parameter(description = "Identificador del cliente", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateDireccionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Dirección creada correctamente", service.save(id, dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/clientes/1/direcciones/1
    @PutMapping("/clientes/{id}/direcciones/{idDireccion}")
    @Operation(summary = "Actualizar una dirección", description = "Reemplaza los datos; el dueño no cambia.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dirección actualizada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El cliente no existe o la dirección no es suya",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<DireccionDTO>> update(
            @Parameter(description = "Identificador del cliente", example = "1") @PathVariable Integer id,
            @Parameter(description = "Identificador de una dirección de ese cliente", example = "1")
            @PathVariable Integer idDireccion,
            @Valid @RequestBody CreateOrUpdateDireccionDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Dirección actualizada correctamente",
                service.update(id, idDireccion, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/clientes/1/direcciones/1
    @DeleteMapping("/clientes/{id}/direcciones/{idDireccion}")
    @Operation(summary = "Eliminar una dirección",
            description = "Borrado lógico. Las órdenes y entregas que la usan no se afectan.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Dirección eliminada"),
            @ApiResponse(responseCode = "400", description = "Un id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El cliente no existe o la dirección no es suya",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del cliente", example = "1") @PathVariable Integer id,
            @Parameter(description = "Identificador de una dirección de ese cliente", example = "1")
            @PathVariable Integer idDireccion) {
        service.delete(id, idDireccion);
        return ResponseEntity.noContent().build();
    }
}
