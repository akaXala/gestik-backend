package com.ipn.mx.entrega.domain;

import com.ipn.mx.catalogo.estatuspago.domain.EstatusPago;
import com.ipn.mx.catalogo.mediocontacto.domain.MedioContacto;
import com.ipn.mx.catalogo.metodopago.domain.MetodoPago;
import com.ipn.mx.catalogo.sucursal.domain.Sucursal;
import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.domain.Direccion;
import com.ipn.mx.empleado.domain.Empleado;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Venta con entrega. El folio, la fecha, el subtotal y el saldo los pone la BD; IVA y total los calcula la app. */
@Entity
@Table(name = "formato_entrega")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormatoEntrega implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_entrega")
    private Integer idEntrega;

    @Column(name = "folio", nullable = false, length = 7, unique = true, insertable = false, updatable = false)
    private String folio;

    @Column(name = "fecha", nullable = false, insertable = false, updatable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "tipo_entrega", nullable = false)
    private TipoEntrega tipoEntrega;

    @Column(name = "fecha_entrega", nullable = false)
    private LocalDate fechaEntrega;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Column(name = "activo_entrega", nullable = false)
    private Boolean activoEntrega;

    @Column(name = "subtotal", nullable = false, insertable = false, updatable = false)
    private BigDecimal subtotal;

    @Column(name = "descuento", nullable = false, precision = 12, scale = 2)
    private BigDecimal descuento;

    @Column(name = "costo_envio", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoEnvio;

    @Column(name = "tasa_iva", nullable = false, precision = 5, scale = 4)
    private BigDecimal tasaIva;

    @Column(name = "iva", nullable = false, precision = 12, scale = 2)
    private BigDecimal iva;

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(name = "anticipo", nullable = false, precision = 12, scale = 2)
    private BigDecimal anticipo;

    @Column(name = "saldo", insertable = false, updatable = false)
    private BigDecimal saldo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_vendedor", nullable = false)
    private Empleado vendedor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_medio_contacto", nullable = false)
    private MedioContacto medioContacto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_sucursal_salida", nullable = false)
    private Sucursal sucursalSalida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_sucursal_entrega")
    private Sucursal sucursalEntrega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_direccion")
    private Direccion direccion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_metodo", nullable = false)
    private MetodoPago metodoPago;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_estatus_pago", nullable = false)
    private EstatusPago estatusPago;

    @Builder.Default
    @OneToMany(mappedBy = "entrega", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("idDetalle")
    private List<FormatoEntregaDetalle> detalle = new ArrayList<>();
}
