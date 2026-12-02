package com.ipn.mx.catalogo.sucursal.controller;

import com.ipn.mx.catalogo.sucursal.dto.CreateSucursalDTO;
import com.ipn.mx.catalogo.sucursal.dto.UpdateSucursalDTO;
import com.ipn.mx.catalogo.sucursal.dto.SucursalDTO;
import com.ipn.mx.catalogo.sucursal.service.SucursalService;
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
@Tag(name = "Sucursales", description = "Sucursales del negocio (Texcoco TX y Plutarco PL). El prefijo del folio y el contador los maneja la BD.")
public class SucursalController {

    private final SucursalService service;

    // GET http://localhost:8080/api/v1/gestik/sucursales
    @GetMapping("/sucursales")
    @Operation(summary = "Listar sucursales", description = "Devuelve solo los registros activos. Una lista vacía es 200 con [].")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de sucursales",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = SucursalDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<SucursalDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/sucursales/1
    @GetMapping("/sucursales/{id}")
    @Operation(summary = "Consultar la sucursal por id", description = "Un registro inexistente o inactivo responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "La sucursal encontrada",
                    content = @Content(schema = @Schema(implementation = SucursalDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La sucursal no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<SucursalDTO> read(
            @Parameter(description = "Identificador de la sucursal", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/sucursales
    @PostMapping("/sucursales")
    @Operation(summary = "Crear la sucursal", description = "Un nombre que ya existe responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "La sucursal creada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe un registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<SucursalDTO>> create(@Valid @RequestBody CreateSucursalDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Sucursal creada correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/sucursales/1
    @PutMapping("/sucursales/{id}")
    @Operation(summary = "Actualizar la sucursal", description = "Un nombre que pertenece a otro registro responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "La sucursal actualizada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La sucursal no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe otro registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<SucursalDTO>> update(
            @Parameter(description = "Identificador de la sucursal", example = "1") @PathVariable Integer id,
            @Valid @RequestBody UpdateSucursalDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Sucursal actualizada correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/sucursales/1
    @DeleteMapping("/sucursales/{id}")
    @Operation(summary = "Eliminar la sucursal", description = "Borrado lógico: el registro queda inactivo y deja de aparecer en los listados.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "La sucursal eliminada"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La sucursal no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador de la sucursal", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
