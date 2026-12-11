package com.ipn.mx.entrega.controller;

import com.ipn.mx.entrega.dto.CreateOrUpdateEntregaDTO;
import com.ipn.mx.entrega.dto.EntregaDTO;
import com.ipn.mx.entrega.service.EntregaService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/gestik")
@RequiredArgsConstructor
@Tag(name = "Entregas", description = "Venta y entrega de productos a domicilio, por envío o en sucursal.")
public class EntregaController {

    private final EntregaService service;

    // GET http://localhost:8080/api/v1/gestik/entregas
    @GetMapping("/entregas")
    @Operation(summary = "Listar entregas", description = "Devuelve las entregas activas ordenadas por id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de entregas",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EntregaDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<EntregaDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/entregas/canceladas
    @GetMapping("/entregas/canceladas")
    @Operation(summary = "Listar entregas canceladas",
            description = "Devuelve las entregas dadas de baja, de la más reciente a la más antigua, con estatus "
                    + "Cancelada. Solo el administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de entregas canceladas",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EntregaDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<EntregaDTO>> readCanceladas() {
        return ResponseEntity.ok(service.findCanceladas());
    }

    // GET http://localhost:8080/api/v1/gestik/entregas/1
    @GetMapping("/entregas/{id}")
    @Operation(summary = "Consultar una entrega por id", description = "Una entrega inexistente o eliminada responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrega encontrada",
                    content = @Content(schema = @Schema(implementation = EntregaDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La entrega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EntregaDTO> read(
            @Parameter(description = "Identificador de la entrega", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/entregas
    @PostMapping("/entregas")
    @Operation(summary = "Crear una entrega",
            description = "La base de datos asigna el folio según la sucursal del vendedor y suma el detalle; la API calcula "
                    + "IVA y total. Domicilio y Envio requieren dirección del cliente; Sucursal, sucursal de entrega.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Entrega creada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, regla de negocio incumplida o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "La operación viola una restricción de la base de datos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<EntregaDTO>> create(
            @Valid @RequestBody CreateOrUpdateEntregaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Entrega creada correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/entregas/1
    @PutMapping("/entregas/{id}")
    @Operation(summary = "Actualizar una entrega",
            description = "Reemplaza cabecera y detalle. El folio y la fecha no cambian; el vendedor solo puede ser de la "
                    + "sucursal del folio.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrega actualizada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico, regla de negocio incumplida o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La entrega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "La operación viola una restricción de la base de datos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<EntregaDTO>> update(
            @Parameter(description = "Identificador de la entrega", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateEntregaDTO dto) {
        return ResponseEntity.ok(
                new MensajeResponse<>("Entrega actualizada correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/entregas/1
    @DeleteMapping("/entregas/{id}")
    @Operation(summary = "Eliminar una entrega",
            description = "Borrado lógico: conserva sus filas y el folio no se reutiliza.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Entrega eliminada"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La entrega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador de la entrega", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
