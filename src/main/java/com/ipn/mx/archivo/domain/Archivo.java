package com.ipn.mx.archivo.domain;

import com.ipn.mx.empleado.domain.Empleado;
import com.ipn.mx.entrega.domain.FormatoEntrega;
import com.ipn.mx.ordenservicio.domain.OrdenServicio;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Comprobante de una orden o de una entrega. Una vez subido solo cambia {@code activoArchivo}. */
@Entity
@Table(name = "archivos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Archivo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_archivo")
    private Integer idArchivo;

    @Column(name = "nombre_original", nullable = false, length = 255, updatable = false)
    private String nombreOriginal;

    @Column(name = "tipo_mime", nullable = false, length = 100, updatable = false)
    private String tipoMime;

    @Column(name = "tamano_bytes", nullable = false, updatable = false)
    private Long tamanoBytes;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "hash_sha256", nullable = false, length = 64, updatable = false)
    private String hashSha256;

    // Nunca @Lob: en PostgreSQL se mapearía a oid
    @Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "contenido", nullable = false, updatable = false)
    private byte[] contenido;

    @Column(name = "fecha_subida", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaSubida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_orden", updatable = false)
    private OrdenServicio orden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_entrega", updatable = false)
    private FormatoEntrega entrega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", updatable = false)
    private Empleado empleado;

    @Column(name = "activo_archivo", nullable = false)
    private Boolean activoArchivo;
}
