package com.ipn.mx.notificacion.controller;

import com.ipn.mx.notificacion.dto.NotificacionPruebaDTO;
import com.ipn.mx.notificacion.service.NotificacionService;
import com.ipn.mx.utilerias.dto.ErrorResponse;
import com.ipn.mx.utilerias.dto.MensajeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/gestik")
@RequiredArgsConstructor
@Tag(name = "Notificaciones", description = "Envío de correos electrónicos")
public class NotificacionController {

    private final NotificacionService notificacionService;

    // POST http://localhost:8080/api/v1/gestik/notificaciones/prueba
    @PostMapping("/notificaciones/prueba")
    @Operation(summary = "Enviar un correo de prueba",
            description = "Pone en cola un correo HTML al destinatario indicado. El envío es asíncrono: "
                    + "202 significa que quedó en cola; el correo debe llegar a la bandeja (revisa también Spam).")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Correo en cola",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o JSON mal formado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error inesperado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<MensajeResponse<Void>> enviarPrueba(@Valid @RequestBody NotificacionPruebaDTO solicitud) {
        String mensaje = notificacionService.enviarPrueba(solicitud);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new MensajeResponse<>(mensaje, null));
    }
}
