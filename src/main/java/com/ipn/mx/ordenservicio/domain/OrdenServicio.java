package com.ipn.mx.ordenservicio.domain;

import com.ipn.mx.catalogo.disponibilidad.domain.Disponibilidad;
import com.ipn.mx.catalogo.estatuspago.domain.EstatusPago;
import com.ipn.mx.catalogo.mediocontacto.domain.MedioContacto;
import com.ipn.mx.catalogo.metodopago.domain.MetodoPago;
import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.domain.Direccion;
import com.ipn.mx.empleado.domain.Empleado;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Folio de instalación. El folio, la fecha de creación y los totales los pone la BD: aquí son de solo lectura. */
@Entity
@Table(name = "orden_servicio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenServicio implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_orden")
    private Integer idOrden;

    @Column(name = "folio", nullable = false, length = 7, unique = true, insertable = false, updatable = false)
    private String folio;

    @Column(name = "fecha_creacion", nullable = false, insertable = false, updatable = false)
    private LocalDate fechaCreacion;

    @Column(name = "fecha_instalacion", nullable = false)
    private LocalDate fechaInstalacion;

    @Column(name = "hora_instalacion", nullable = false)
    private LocalTime horaInstalacion;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Column(name = "activo_orden", nullable = false)
    private Boolean activoOrden;

    @Column(name = "iva_servicio_tasa", nullable = false, precision = 5, scale = 4)
    private BigDecimal ivaServicioTasa;

    @Column(name = "iva_material_tasa", nullable = false, precision = 5, scale = 4)
    private BigDecimal ivaMaterialTasa;

    @Column(name = "subtotal", nullable = false, insertable = false, updatable = false)
    private BigDecimal subtotal;

    @Column(name = "iva", nullable = false, insertable = false, updatable = false)
    private BigDecimal iva;

    @Column(name = "total", nullable = false, insertable = false, updatable = false)
    private BigDecimal total;

    @Column(name = "anticipo", nullable = false, precision = 12, scale = 2)
    private BigDecimal anticipo;

    @Column(name = "saldo", insertable = false, updatable = false)
    private BigDecimal saldo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_direccion", nullable = false)
    private Direccion direccion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_medio_contacto", nullable = false)
    private MedioContacto medioContacto;

    /** Responsable; su sucursal decide el prefijo del folio. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_estatus_pago", nullable = false)
    private EstatusPago estatusPago;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_metodo", nullable = false)
    private MetodoPago metodoPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_disponibilidad")
    private Disponibilidad disponibilidad;

    @Builder.Default
    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("idPantalla")
    private List<OrdenServicioPantalla> pantallas = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("idMaterial")
    private List<OrdenServicioMaterial> materiales = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("idSoporte")
    private List<OrdenServicioSoporte> soportes = new ArrayList<>();

    @Builder.Default
    @ManyToMany
    @JoinTable(name = "asignar_tecnico",
            joinColumns = @JoinColumn(name = "id_orden"),
            inverseJoinColumns = @JoinColumn(name = "id_empleado"))
    @OrderBy("idEmpleado")
    private Set<Empleado> tecnicos = new LinkedHashSet<>();
}
