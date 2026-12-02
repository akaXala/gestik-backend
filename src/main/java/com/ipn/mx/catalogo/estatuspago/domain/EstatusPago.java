package com.ipn.mx.catalogo.estatuspago.domain;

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
@Table(name = "estatus_pago")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstatusPago implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estatus_pago")
    private Integer idEstatusPago;

    @Column(name = "nombre", nullable = false, length = 30, unique = true)
    private String nombre;
}
