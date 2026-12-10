package com.ipn.mx.usuario.controller;

import com.ipn.mx.usuario.dto.CreateUsuarioDTO;
import com.ipn.mx.usuario.dto.DisponibilidadDTO;
import com.ipn.mx.usuario.dto.UpdateUsuarioDTO;
import com.ipn.mx.usuario.dto.UsuarioDTO;
import com.ipn.mx.usuario.service.UsuarioService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/gestik")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Cuentas de acceso con su rol. La contraseña nunca se devuelve.")
public class UsuarioController {

    private final UsuarioService service;

    // GET http://localhost:8080/api/v1/gestik/usuarios
    @GetMapping("/usuarios")
    @Operation(summary = "Listar usuarios", description = "Devuelve los usuarios activos ordenados por id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuarios",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = UsuarioDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<UsuarioDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/usuarios/disponible?nombreUsuario=jperezp
    @GetMapping("/usuarios/disponible")
    @Operation(summary = "Consultar si un nombre de usuario está disponible",
            description = "Responde false si ya lo usa un usuario, activo o dado de baja (el alta respondería 409). "
                    + "No lo reserva.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Disponibilidad del nombre",
                    content = @Content(schema = @Schema(implementation = DisponibilidadDTO.class))),
            @ApiResponse(responseCode = "400", description = "Falta el nombre de usuario",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<DisponibilidadDTO> disponible(
            @Parameter(description = "Nombre de usuario a consultar", example = "jperezp")
            @RequestParam(required = false) String nombreUsuario) {
        return ResponseEntity.ok(service.disponible(nombreUsuario));
    }

    // GET http://localhost:8080/api/v1/gestik/usuarios/1
    @GetMapping("/usuarios/{id}")
    @Operation(summary = "Consultar un usuario por id", description = "Un usuario inexistente o inactivo responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado",
                    content = @Content(schema = @Schema(implementation = UsuarioDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El usuario no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<UsuarioDTO> read(
            @Parameter(description = "Identificador del usuario", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/usuarios
    @PostMapping("/usuarios")
    @Operation(summary = "Crear un usuario",
            description = "La contraseña se guarda cifrada con BCrypt. El rol debe estar activo; "
                    + "un nombre de usuario que ya existe responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, rol inexistente o inactivo, o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe un usuario con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<UsuarioDTO>> create(@Valid @RequestBody CreateUsuarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Usuario creado correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/usuarios/1
    @PutMapping("/usuarios/{id}")
    @Operation(summary = "Actualizar un usuario",
            description = "Cambia nombre y rol. La contraseña es opcional: si se omite se conserva la actual.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario actualizado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico, rol inexistente o inactivo, o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El usuario no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe otro usuario con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<UsuarioDTO>> update(
            @Parameter(description = "Identificador del usuario", example = "1") @PathVariable Integer id,
            @Valid @RequestBody UpdateUsuarioDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Usuario actualizado correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/usuarios/1
    @DeleteMapping("/usuarios/{id}")
    @Operation(summary = "Eliminar un usuario",
            description = "Borrado lógico. El empleado que lo tenía sigue activo y queda sin usuario.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El usuario no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del usuario", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
