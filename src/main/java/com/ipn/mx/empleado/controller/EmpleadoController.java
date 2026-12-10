package com.ipn.mx.empleado.controller;

import com.ipn.mx.empleado.dto.CreateOrUpdateEmpleadoDTO;
import com.ipn.mx.empleado.dto.EmpleadoDTO;
import com.ipn.mx.empleado.service.EmpleadoService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/gestik")
@RequiredArgsConstructor
@Tag(name = "Empleados", description = "Personal de GESTIK: responsables, vendedores e instaladores.")
public class EmpleadoController {

    private final EmpleadoService service;

    // GET http://localhost:8080/api/v1/gestik/empleados
    @GetMapping("/empleados")
    @Operation(summary = "Listar empleados", description = "Devuelve los empleados activos ordenados por id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de empleados",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EmpleadoDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<EmpleadoDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/empleados/inactivos
    @GetMapping("/empleados/inactivos")
    @Operation(summary = "Listar empleados dados de baja",
            description = "Devuelve los empleados inactivos ordenados por id, con el rol que tenía su usuario. "
                    + "Solo el administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de empleados inactivos",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EmpleadoDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<EmpleadoDTO>> readInactivos() {
        return ResponseEntity.ok(service.findInactivos());
    }

    // PATCH http://localhost:8080/api/v1/gestik/empleados/1/reactivar
    @PatchMapping("/empleados/{id}/reactivar")
    @Operation(summary = "Restaurar un empleado dado de baja",
            description = "Lo vuelve a dejar activo junto con su usuario, que conserva contraseña y rol. "
                    + "Si ya estaba activo no cambia nada. Solo el administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empleado restaurado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número o la sucursal del empleado está inactiva",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El empleado no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<EmpleadoDTO>> reactivar(
            @Parameter(description = "Identificador del empleado", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(new MensajeResponse<>("Empleado restaurado correctamente", service.reactivar(id)));
    }

    // GET http://localhost:8080/api/v1/gestik/empleados/1
    @GetMapping("/empleados/{id}")
    @Operation(summary = "Consultar un empleado por id", description = "Un empleado inexistente o inactivo responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empleado encontrado",
                    content = @Content(schema = @Schema(implementation = EmpleadoDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El empleado no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EmpleadoDTO> read(
            @Parameter(description = "Identificador del empleado", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/empleados
    @PostMapping("/empleados")
    @Operation(summary = "Crear un empleado",
            description = "La sucursal debe estar activa. `idUsuario` es opcional y debe ser un usuario activo "
                    + "que no pertenezca a otro empleado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Empleado creado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, sucursal o usuario no disponibles, o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El usuario se asignó a otro empleado al mismo tiempo",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<EmpleadoDTO>> create(@Valid @RequestBody CreateOrUpdateEmpleadoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Empleado creado correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/empleados/1
    @PutMapping("/empleados/{id}")
    @Operation(summary = "Actualizar un empleado",
            description = "Reemplaza todos los datos: si se omite `idUsuario`, el empleado queda sin usuario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empleado actualizado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico, sucursal o usuario no disponibles, o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El empleado no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El usuario se asignó a otro empleado al mismo tiempo",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<EmpleadoDTO>> update(
            @Parameter(description = "Identificador del empleado", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateEmpleadoDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Empleado actualizado correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/empleados/1
    @DeleteMapping("/empleados/{id}")
    @Operation(summary = "Eliminar un empleado",
            description = "Borrado lógico del empleado y de su usuario, si tiene.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Empleado eliminado"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El empleado no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del empleado", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
