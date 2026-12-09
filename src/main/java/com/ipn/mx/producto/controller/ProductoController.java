package com.ipn.mx.producto.controller;

import com.ipn.mx.producto.dto.CreateOrUpdateProductoDTO;
import com.ipn.mx.producto.dto.ProductoDTO;
import com.ipn.mx.producto.service.ProductoService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/gestik")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Catálogo de productos (soportes e instalaciones) con su precio y categoría.")
public class ProductoController {

    private final ProductoService service;

    // GET http://localhost:8080/api/v1/gestik/productos
    // GET http://localhost:8080/api/v1/gestik/productos?categoria=2
    @GetMapping("/productos")
    @Operation(summary = "Listar productos",
            description = "Devuelve los productos activos ordenados por id. Con `categoria` solo los de esa categoría; "
                    + "una categoría sin productos da 200 con [] y una categoría que no existe da 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de productos",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductoDTO.class)))),
            @ApiResponse(responseCode = "400", description = "El parámetro `categoria` no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La categoría indicada no existe o está inactiva",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<ProductoDTO>> readAll(
            @Parameter(description = "Identificador de la categoría por la que se filtra (opcional)", example = "2")
            @RequestParam(required = false) Integer categoria) {
        return ResponseEntity.ok(service.findAll(categoria));
    }

    // GET http://localhost:8080/api/v1/gestik/productos/inactivos
    @GetMapping("/productos/inactivos")
    @Operation(summary = "Listar productos dados de baja",
            description = "Devuelve los productos inactivos ordenados por id. Solo el administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de productos inactivos",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductoDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<ProductoDTO>> readInactivos() {
        return ResponseEntity.ok(service.findInactivos());
    }

    // PATCH http://localhost:8080/api/v1/gestik/productos/1/reactivar
    @PatchMapping("/productos/{id}/reactivar")
    @Operation(summary = "Restaurar un producto dado de baja",
            description = "Vuelve a dejarlo activo. Si ya estaba activo no cambia nada. Solo el administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto restaurado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número o la categoría del producto está inactiva",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El producto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<ProductoDTO>> reactivar(
            @Parameter(description = "Identificador del producto", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(new MensajeResponse<>("Producto restaurado correctamente", service.reactivar(id)));
    }

    // GET http://localhost:8080/api/v1/gestik/productos/1
    @GetMapping("/productos/{id}")
    @Operation(summary = "Consultar un producto por id", description = "Un producto inexistente o inactivo responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado",
                    content = @Content(schema = @Schema(implementation = ProductoDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El producto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ProductoDTO> read(
            @Parameter(description = "Identificador del producto", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/productos
    @PostMapping("/productos")
    @Operation(summary = "Crear un producto",
            description = "La categoría debe existir y estar activa (400 si no). Un nombre que ya existe responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, categoría inexistente o inactiva, o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe un producto con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<ProductoDTO>> create(@Valid @RequestBody CreateOrUpdateProductoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Producto creado correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/productos/1
    @PutMapping("/productos/{id}")
    @Operation(summary = "Actualizar un producto",
            description = "Cambia nombre, precio y categoría. La categoría debe estar activa; un nombre de otro producto responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico, categoría inexistente o inactiva, o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El producto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe otro producto con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<ProductoDTO>> update(
            @Parameter(description = "Identificador del producto", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateProductoDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Producto actualizado correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/productos/1
    @DeleteMapping("/productos/{id}")
    @Operation(summary = "Eliminar un producto",
            description = "Borrado lógico: el producto queda inactivo y deja de aparecer en los listados. "
                    + "Las órdenes y entregas que ya lo usan no se afectan.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El producto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del producto", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
