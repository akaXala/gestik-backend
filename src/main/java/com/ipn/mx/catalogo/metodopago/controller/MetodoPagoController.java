package com.ipn.mx.catalogo.metodopago.controller;

import com.ipn.mx.catalogo.metodopago.dto.CreateOrUpdateMetodoPagoDTO;
import com.ipn.mx.catalogo.metodopago.dto.MetodoPagoDTO;
import com.ipn.mx.catalogo.metodopago.service.MetodoPagoService;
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
@Tag(name = "Métodos de pago", description = "Formas de pago aceptadas (efectivo, transferencia, tarjetas).")
public class MetodoPagoController {

    private final MetodoPagoService service;

    // GET http://localhost:8080/api/v1/gestik/metodos-pago
    @GetMapping("/metodos-pago")
    @Operation(summary = "Listar métodos de pago", description = "Devuelve solo los registros activos. Una lista vacía es 200 con [].")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de métodos de pago",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = MetodoPagoDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<MetodoPagoDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/metodos-pago/1
    @GetMapping("/metodos-pago/{id}")
    @Operation(summary = "Consultar el método de pago por id", description = "Un registro inexistente o inactivo responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El método de pago encontrado",
                    content = @Content(schema = @Schema(implementation = MetodoPagoDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El método de pago no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MetodoPagoDTO> read(
            @Parameter(description = "Identificador de el método de pago", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/metodos-pago
    @PostMapping("/metodos-pago")
    @Operation(summary = "Crear el método de pago", description = "Un nombre que ya existe responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "El método de pago creado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe un registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<MetodoPagoDTO>> create(@Valid @RequestBody CreateOrUpdateMetodoPagoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Método de pago creado correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/metodos-pago/1
    @PutMapping("/metodos-pago/{id}")
    @Operation(summary = "Actualizar el método de pago", description = "Un nombre que pertenece a otro registro responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El método de pago actualizado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El método de pago no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe otro registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<MetodoPagoDTO>> update(
            @Parameter(description = "Identificador de el método de pago", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateMetodoPagoDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Método de pago actualizado correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/metodos-pago/1
    @DeleteMapping("/metodos-pago/{id}")
    @Operation(summary = "Eliminar el método de pago", description = "Borrado lógico: el registro queda inactivo y deja de aparecer en los listados.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "El método de pago eliminado"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El método de pago no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador de el método de pago", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
