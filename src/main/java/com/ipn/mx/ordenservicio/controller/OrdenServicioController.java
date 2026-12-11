package com.ipn.mx.ordenservicio.controller;

import com.ipn.mx.ordenservicio.dto.AsignarTecnicosDTO;
import com.ipn.mx.ordenservicio.dto.CreateOrUpdateOrdenServicioDTO;
import com.ipn.mx.ordenservicio.dto.OrdenServicioDTO;
import com.ipn.mx.ordenservicio.service.OrdenServicioService;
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
@Tag(name = "Órdenes de servicio", description = "Folios de instalación de pantallas con materiales, soportes y técnicos.")
public class OrdenServicioController {

    private final OrdenServicioService service;

    // GET http://localhost:8080/api/v1/gestik/ordenes-servicio
    @GetMapping("/ordenes-servicio")
    @Operation(summary = "Listar órdenes de servicio", description = "Devuelve las órdenes activas ordenadas por id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de órdenes",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = OrdenServicioDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<OrdenServicioDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/ordenes-servicio/canceladas
    @GetMapping("/ordenes-servicio/canceladas")
    @Operation(summary = "Listar órdenes canceladas",
            description = "Devuelve las órdenes dadas de baja, de la más reciente a la más antigua, con estatus "
                    + "Cancelada. Solo el administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de órdenes canceladas",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = OrdenServicioDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<OrdenServicioDTO>> readCanceladas() {
        return ResponseEntity.ok(service.findCanceladas());
    }

    // GET http://localhost:8080/api/v1/gestik/ordenes-servicio/1
    @GetMapping("/ordenes-servicio/{id}")
    @Operation(summary = "Consultar una orden por id", description = "Una orden inexistente o eliminada responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden encontrada",
                    content = @Content(schema = @Schema(implementation = OrdenServicioDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La orden no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<OrdenServicioDTO> read(
            @Parameter(description = "Identificador de la orden", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/ordenes-servicio
    @PostMapping("/ordenes-servicio")
    @Operation(summary = "Crear una orden de servicio",
            description = "La base de datos asigna el folio según la sucursal del responsable y calcula los totales. "
                    + "La dirección debe ser del cliente y el anticipo no puede superar el total.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Orden creada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, regla de negocio incumplida o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "La operación viola una restricción de la base de datos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<OrdenServicioDTO>> create(
            @Valid @RequestBody CreateOrUpdateOrdenServicioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Orden de servicio creada correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/ordenes-servicio/1
    @PutMapping("/ordenes-servicio/{id}")
    @Operation(summary = "Actualizar una orden de servicio",
            description = "Reemplaza la cabecera y las listas de pantallas, materiales y soportes (una lista omitida "
                    + "borra sus filas). El folio, la fecha de creación y los técnicos no cambian; el responsable solo "
                    + "puede ser de la sucursal del folio.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden actualizada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico, regla de negocio incumplida o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La orden no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "La operación viola una restricción de la base de datos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<OrdenServicioDTO>> update(
            @Parameter(description = "Identificador de la orden", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateOrdenServicioDTO dto) {
        return ResponseEntity.ok(
                new MensajeResponse<>("Orden de servicio actualizada correctamente", service.update(id, dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/ordenes-servicio/1/tecnicos
    @PutMapping("/ordenes-servicio/{id}/tecnicos")
    @Operation(summary = "Asignar técnicos a una orden",
            description = "Reemplaza la lista completa con empleados activos de cualquier sucursal; vacía quita todos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Técnicos asignados",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico, empleado no disponible o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La orden no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "La operación viola una restricción de la base de datos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<OrdenServicioDTO>> asignarTecnicos(
            @Parameter(description = "Identificador de la orden", example = "1") @PathVariable Integer id,
            @Valid @RequestBody AsignarTecnicosDTO dto) {
        return ResponseEntity.ok(
                new MensajeResponse<>("Técnicos asignados correctamente", service.asignarTecnicos(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/ordenes-servicio/1
    @DeleteMapping("/ordenes-servicio/{id}")
    @Operation(summary = "Eliminar una orden de servicio",
            description = "Borrado lógico: conserva sus filas y el folio no se reutiliza.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Orden eliminada"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La orden no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador de la orden", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
