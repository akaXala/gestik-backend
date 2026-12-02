package com.ipn.mx.catalogo.rol.controller;

import com.ipn.mx.catalogo.rol.dto.CreateOrUpdateRolDTO;
import com.ipn.mx.catalogo.rol.dto.RolDTO;
import com.ipn.mx.catalogo.rol.service.RolService;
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
@Tag(name = "Roles", description = "Roles de los usuarios del sistema (administrador, técnico, vendedor).")
public class RolController {

    private final RolService service;

    // GET http://localhost:8080/api/v1/gestik/roles
    @GetMapping("/roles")
    @Operation(summary = "Listar roles", description = "Devuelve solo los registros activos. Una lista vacía es 200 con [].")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de roles",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = RolDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<RolDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/roles/1
    @GetMapping("/roles/{id}")
    @Operation(summary = "Consultar el rol por id", description = "Un registro inexistente o inactivo responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El rol encontrado",
                    content = @Content(schema = @Schema(implementation = RolDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El rol no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<RolDTO> read(
            @Parameter(description = "Identificador de el rol", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/roles
    @PostMapping("/roles")
    @Operation(summary = "Crear el rol", description = "Un nombre que ya existe responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "El rol creado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe un registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<RolDTO>> create(@Valid @RequestBody CreateOrUpdateRolDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Rol creado correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/roles/1
    @PutMapping("/roles/{id}")
    @Operation(summary = "Actualizar el rol", description = "Un nombre que pertenece a otro registro responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El rol actualizado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El rol no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe otro registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<RolDTO>> update(
            @Parameter(description = "Identificador de el rol", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateRolDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Rol actualizado correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/roles/1
    @DeleteMapping("/roles/{id}")
    @Operation(summary = "Eliminar el rol", description = "Borrado lógico: el registro queda inactivo y deja de aparecer en los listados.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "El rol eliminado"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El rol no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador de el rol", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
