package com.ipn.mx.cliente.controller;

import com.ipn.mx.cliente.dto.ClienteDTO;
import com.ipn.mx.cliente.dto.CreateOrUpdateClienteDTO;
import com.ipn.mx.cliente.service.ClienteService;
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
@Tag(name = "Clientes", description = "Clientes de GESTIK; sus domicilios están en el grupo Direcciones.")
public class ClienteController {

    private final ClienteService service;

    // GET http://localhost:8080/api/v1/gestik/clientes
    // GET http://localhost:8080/api/v1/gestik/clientes?telefono=5512345678
    @GetMapping("/clientes")
    @Operation(summary = "Listar o buscar clientes",
            description = "Devuelve los clientes activos ordenados por id. Con `telefono` solo los que tienen "
                    + "exactamente ese número; sin coincidencias da 200 con [].")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de clientes",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ClienteDTO.class)))),
            @ApiResponse(responseCode = "400", description = "El teléfono no tiene 10 dígitos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<ClienteDTO>> readAll(
            @Parameter(description = "Teléfono de 10 dígitos por el que se busca (opcional)", example = "5512345678")
            @RequestParam(required = false) String telefono) {
        return ResponseEntity.ok(service.findAll(telefono));
    }

    // GET http://localhost:8080/api/v1/gestik/clientes/1
    @GetMapping("/clientes/{id}")
    @Operation(summary = "Consultar un cliente por id", description = "Un cliente inexistente o inactivo responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente encontrado",
                    content = @Content(schema = @Schema(implementation = ClienteDTO.class))),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El cliente no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ClienteDTO> read(
            @Parameter(description = "Identificador del cliente", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // POST http://localhost:8080/api/v1/gestik/clientes
    @PostMapping("/clientes")
    @Operation(summary = "Crear un cliente",
            description = "`empresa` y `correo` son opcionales. El teléfono puede repetirse entre clientes.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente creado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<ClienteDTO>> create(@Valid @RequestBody CreateOrUpdateClienteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse<>("Cliente creado correctamente", service.save(dto)));
    }

    // PUT http://localhost:8080/api/v1/gestik/clientes/1
    @PutMapping("/clientes/{id}")
    @Operation(summary = "Actualizar un cliente",
            description = "Reemplaza todos los datos: un opcional omitido queda nulo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente actualizado",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, id no numérico o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El cliente no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<ClienteDTO>> update(
            @Parameter(description = "Identificador del cliente", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CreateOrUpdateClienteDTO dto) {
        return ResponseEntity.ok(new MensajeResponse<>("Cliente actualizado correctamente", service.update(id, dto)));
    }

    // DELETE http://localhost:8080/api/v1/gestik/clientes/1
    @DeleteMapping("/clientes/{id}")
    @Operation(summary = "Eliminar un cliente",
            description = "Borrado lógico. Sus órdenes y entregas se conservan; sus direcciones dejan de ser accesibles.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cliente eliminado"),
            @ApiResponse(responseCode = "400", description = "El id no es un número",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El cliente no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador del cliente", example = "1") @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
