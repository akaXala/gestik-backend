package com.ipn.mx.ordenservicio.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "orden_servicio_pantalla")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenServicioPantalla implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pantalla")
    private Integer idPantalla;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_orden", nullable = false, updatable = false)
    private OrdenServicio orden;

    @Column(name = "tamano_pantallas", nullable = false, length = 10)
    private String tamanoPantallas;

    @Column(name = "muro_firme", nullable = false, precision = 10, scale = 2)
    private BigDecimal muroFirme;

    @Column(name = "plafon_falso", nullable = false, precision = 10, scale = 2)
    private BigDecimal plafonFalso;

    @Column(name = "techo", nullable = false, precision = 10, scale = 2)
    private BigDecimal techo;

    @Column(name = "desmontaje", nullable = false, precision = 10, scale = 2)
    private BigDecimal desmontaje;

    /** Columna generada por la BD. */
    @Column(name = "total", insertable = false, updatable = false)
    private BigDecimal total;
}
