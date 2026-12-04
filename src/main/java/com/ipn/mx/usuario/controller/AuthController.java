package com.ipn.mx.usuario.controller;

import com.ipn.mx.usuario.dto.UsuarioDTO;
import com.ipn.mx.usuario.service.UsuarioService;
import com.ipn.mx.utilerias.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/gestik")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Sesión del usuario que se autentica con HTTP Basic.")
public class AuthController {

    private final UsuarioService service;

    // GET http://localhost:8080/api/v1/gestik/auth/me
    @GetMapping("/auth/me")
    @Operation(summary = "Consultar mi usuario",
            description = "Devuelve el usuario y el rol de las credenciales enviadas. Sirve para comprobar el acceso.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario autenticado",
                    content = @Content(schema = @Schema(implementation = UsuarioDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<UsuarioDTO> read(Authentication autenticacion) {
        return ResponseEntity.ok(service.findByNombre(autenticacion.getName()));
    }
}
