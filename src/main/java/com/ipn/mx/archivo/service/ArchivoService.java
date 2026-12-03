package com.ipn.mx.archivo.service;

import com.ipn.mx.archivo.dto.ArchivoDTO;
import com.ipn.mx.archivo.dto.ArchivoDescargaDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Comprobantes de órdenes y entregas. Un folio inexistente o eliminado responde como no encontrado. */
public interface ArchivoService {

    /** Valida, procesa y guarda el archivo; {@code idEmpleado} es opcional. */
    ArchivoDTO subirAOrden(Integer idOrden, MultipartFile archivo, Integer idEmpleado);

    ArchivoDTO subirAEntrega(Integer idEntrega, MultipartFile archivo, Integer idEmpleado);

    /** Metadatos de los archivos activos, sin contenido. */
    List<ArchivoDTO> listarDeOrden(Integer idOrden);

    List<ArchivoDTO> listarDeEntrega(Integer idEntrega);

    ArchivoDescargaDTO descargar(Integer id);

    /** Borrado lógico. */
    void delete(Integer id);
}
