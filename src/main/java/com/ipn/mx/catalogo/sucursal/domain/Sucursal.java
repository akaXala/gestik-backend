package com.ipn.mx.catalogo.sucursal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(name = "sucursales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sucursal implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sucursal")
    private Integer idSucursal;

    @Column(name = "nombre", nullable = false, length = 120, unique = true)
    private String nombre;

    @Column(name = "prefijo_folio", nullable = false, length = 2, unique = true, updatable = false)
    private String prefijoFolio;

    /** Contador del folio: lo actualiza un trigger de la BD; la app nunca lo escribe. */
    @Column(name = "folio_ultimo", nullable = false, insertable = false, updatable = false)
    private Integer folioUltimo;

    @Column(name = "activo_sucursal", nullable = false)
    private Boolean activoSucursal;
}
