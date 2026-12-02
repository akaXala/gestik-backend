package com.ipn.mx.catalogo.estatuspago.controller;

import com.ipn.mx.catalogo.estatuspago.dto.CreateOrUpdateEstatusPagoDTO;
import com.ipn.mx.catalogo.estatuspago.dto.EstatusPagoDTO;
import com.ipn.mx.catalogo.estatuspago.service.EstatusPagoService;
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
@Tag(name = "Estatus de pago", description = "Estatus de pago de órdenes y entregas. Atención: el cálculo del anticipo depende de 'Pagado', 'Anticipo' y 'Sin pagar'; renombrarlos o borrarlos puede romper esa lógica.")
public class EstatusPagoController {

    private final EstatusPagoService service;

    // GET http://localhost:8080/api/v1/gestik/estatus-pago
    @GetMapping("/estatus-pago")
    @Operation(summary = "Listar estatus de pago", description = "Devuelve todos los registros. Una lista vacía es 200 con [].")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de estatus de pago",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EstatusPagoDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<EstatusPagoDTO>> readAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // GET http://localhost:8080/api/v1/gestik/estatus-pago/1
    @GetMapping("/estatus-pago/{id}")
    @Operation(summary = "Consultar el estatus de pago por id", description = "Un registro inexistente responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El estatus de pago encontrado",
                    content = @Content(schema = @Schema(implementation = EstatusPagoDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El estatus de pago no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EstatusPagoDTO> read(
            @Parameter(description = "Identificador de el estatus de pago", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/estatus-pago
    @PostMapping("/estatus-pago")
    @Operation(summary = "Crear el estatus de pago", description = "Un nombre que ya existe responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "El estatus de pago creado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe un registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<EstatusPagoDTO>> create(@Valid @RequestBody CreateOrUpdateEstatusPagoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Estatus de pago creado correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/estatus-pago/1
    @PutMapping("/estatus-pago/{id}")
    @Operation(summary = "Actualizar el estatus de pago", description = "Un nombre que pertenece a otro registro responde 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El estatus de pago actualizado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El estatus de pago no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe otro registro con ese nombre",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<EstatusPagoDTO>> update(
            @Parameter(description = "Identificador de el estatus de pago", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateEstatusPagoDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Estatus de pago actualizado correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/estatus-pago/1
    @DeleteMapping("/estatus-pago/{id}")
    @Operation(summary = "Eliminar el estatus de pago", description = "Borra la fila. Si otra tabla la usa, responde 409 y no se borra.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "El estatus de pago eliminado"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El estatus de pago no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El estatus de pago está en uso y no se puede borrar",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador de el estatus de pago", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
