package com.ipn.mx.cliente.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(name = "direcciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Direccion implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_direccion")
    private Integer idDireccion;

    @Column(name = "direccion", nullable = false, length = 150)
    private String direccion;

    @Column(name = "colonia", nullable = false, length = 75)
    private String colonia;

    @Column(name = "ciudad", nullable = false, length = 75)
    private String ciudad;

    @Column(name = "cp", nullable = false, length = 5)
    private String cp;

    @Column(name = "referencias", length = 250)
    private String referencias;

    @Column(name = "activo_direccion", nullable = false)
    private Boolean activoDireccion;

    // El dueño de una dirección no cambia (RN-06-03)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false, updatable = false)
    private Cliente cliente;
}
