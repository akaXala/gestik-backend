package com.ipn.mx.historial.domain;

import com.ipn.mx.historial.dto.CambioDTO;
import com.ipn.mx.usuario.domain.Usuario;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnTransformer;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/** Entrada del historial de una orden o de una entrega. Una vez guardada no se modifica. */
@Entity
@Table(name = "historial_folio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialFolio implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Integer idHistorial;

    @Column(name = "id_orden", updatable = false)
    private Integer idOrden;

    @Column(name = "id_entrega", updatable = false)
    private Integer idEntrega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false, updatable = false)
    private Usuario usuario;

    @Column(name = "fecha", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fecha;

    @Column(name = "accion", nullable = false, length = 20, updatable = false)
    private String accion;

    @Convert(converter = CambiosConverter.class)
    @ColumnTransformer(write = "?::jsonb")
    @Column(name = "cambios", nullable = false, updatable = false)
    private List<CambioDTO> cambios;
}
