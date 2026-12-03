package com.ipn.mx.archivo.repository;

import com.ipn.mx.archivo.domain.Archivo;
import com.ipn.mx.archivo.dto.ArchivoDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ArchivoRepository extends JpaRepository<Archivo, Integer> {

    // Los listados construyen el DTO en la consulta para no traer los bytes de «contenido»
    String METADATOS = "select new com.ipn.mx.archivo.dto.ArchivoDTO(a.idArchivo, a.nombreOriginal, a.tipoMime, "
            + "a.tamanoBytes, a.hashSha256, a.fechaSubida, o.idOrden, f.idEntrega, e.idEmpleado, e.nombre) "
            + "from Archivo a left join a.orden o left join a.entrega f left join a.empleado e "
            + "where a.activoArchivo = true and ";

    @Query(METADATOS + "o.idOrden = ?1 order by a.idArchivo")
    List<ArchivoDTO> listarDeOrden(Integer idOrden);

    @Query(METADATOS + "f.idEntrega = ?1 order by a.idArchivo")
    List<ArchivoDTO> listarDeEntrega(Integer idEntrega);

    boolean existsByOrdenIdOrdenAndHashSha256AndActivoArchivoTrue(Integer idOrden, String hashSha256);

    boolean existsByEntregaIdEntregaAndHashSha256AndActivoArchivoTrue(Integer idEntrega, String hashSha256);
}
