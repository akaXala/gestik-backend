package com.ipn.mx.producto.controller;

import com.ipn.mx.producto.dto.CreateOrUpdateCategoriaProductoDTO;
import com.ipn.mx.producto.dto.CategoriaProductoDTO;
import com.ipn.mx.producto.service.CategoriaProductoService;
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
@Tag(name = "Categorías de producto", description = "Categorías del catálogo de productos (soportes e instalaciones).")
public class CategoriaProductoController {

    private final CategoriaProductoService service;

    // GET http://localhost:8080/api/v1/gestik/categorias-producto
    @GetMapping("/categorias-producto")
    @Operation(summary = "Listar categorías de producto", description = "Devuelve solo los registros activos. Una lista vacía es 200 con [].")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de categorías de producto",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CategoriaProductoDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<CategoriaProductoDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/categorias-producto/1
    @GetMapping("/categorias-producto/{id}")
    @Operation(summary = "Consultar la categoría por id", description = "Un registro inexistente o inactivo responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "La categoría encontrada",
                    content = @Content(schema = @Schema(implementation = CategoriaProductoDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La categoría no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CategoriaProductoDTO> read(
            @Parameter(description = "Identificador de la categoría", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/categorias-producto
    @PostMapping("/categorias-producto")
    @Operation(summary = "Crear la categoría", description = "Un nombre que ya existe responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "La categoría creada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe un registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<CategoriaProductoDTO>> create(@Valid @RequestBody CreateOrUpdateCategoriaProductoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Categoría creada correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/categorias-producto/1
    @PutMapping("/categorias-producto/{id}")
    @Operation(summary = "Actualizar la categoría", description = "Un nombre que pertenece a otro registro responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "La categoría actualizada",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La categoría no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe otro registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<CategoriaProductoDTO>> update(
            @Parameter(description = "Identificador de la categoría", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateCategoriaProductoDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Categoría actualizada correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/categorias-producto/1
    @DeleteMapping("/categorias-producto/{id}")
    @Operation(summary = "Eliminar la categoría", description = "Borrado lógico: la categoría queda inactiva y deja de aparecer en los listados. No se puede dar de baja si tiene productos activos (400).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "La categoría eliminada"),
            @ApiResponse(responseCode = "400", description = "El id no es un número o la categoría tiene productos activos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La categoría no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador de la categoría", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
