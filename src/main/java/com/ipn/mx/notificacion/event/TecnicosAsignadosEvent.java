package com.ipn.mx.notificacion.event;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Técnicos asignados a una orden, con los datos de la visita ya resueltos. */
public record TecnicosAsignadosEvent(List<Tecnico> tecnicos, String folio, LocalDate fecha, LocalTime hora,
                                     String direccion, String nombreCliente, String telefonoCliente,
                                     String observaciones) {

    public record Tecnico(String nombre, String correo) {
    }
}
