package com.ipn.mx.historial.controller;

import com.ipn.mx.historial.dto.HistorialDTO;
import com.ipn.mx.historial.service.HistorialService;
import com.ipn.mx.utilerias.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/gestik")
@RequiredArgsConstructor
@Tag(name = "Historial", description = "Quién cambió qué y cuándo en cada orden de servicio y entrega. Solo lectura.")
public class HistorialController {

    private final HistorialService service;

    // GET http://localhost:8080/api/v1/gestik/ordenes-servicio/1/historial
    @GetMapping("/ordenes-servicio/{id}/historial")
    @Operation(summary = "Historial de una orden de servicio",
            description = "Altas, ediciones, cambios de técnicos y correcciones del cliente o la dirección, "
                    + "de la más reciente a la más antigua, con el valor anterior y el nuevo de cada campo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entradas del historial (vacío si no hay cambios registrados)",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = HistorialDTO.class)))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La orden no existe o está cancelada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<HistorialDTO>> readDeOrden(
            @Parameter(description = "Identificador de la orden", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findByOrden(id));
    }

    // GET http://localhost:8080/api/v1/gestik/entregas/1/historial
    @GetMapping("/entregas/{id}/historial")
    @Operation(summary = "Historial de una entrega",
            description = "Altas, ediciones y correcciones del cliente o la dirección, "
                    + "de la más reciente a la más antigua, con el valor anterior y el nuevo de cada campo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entradas del historial (vacío si no hay cambios registrados)",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = HistorialDTO.class)))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La entrega no existe o está cancelada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<HistorialDTO>> readDeEntrega(
            @Parameter(description = "Identificador de la entrega", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findByEntrega(id));
    }
}
