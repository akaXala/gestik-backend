package com.ipn.mx.historial.service;

import com.ipn.mx.cliente.dto.ClienteDTO;
import com.ipn.mx.entrega.domain.TipoEntrega;
import com.ipn.mx.entrega.dto.DetalleDTO;
import com.ipn.mx.entrega.dto.EntregaDTO;
import com.ipn.mx.historial.dto.CambioDTO;
import com.ipn.mx.ordenservicio.dto.MaterialDTO;
import com.ipn.mx.ordenservicio.dto.OrdenServicioDTO;
import com.ipn.mx.ordenservicio.dto.PantallaDTO;
import com.ipn.mx.ordenservicio.dto.SoporteDTO;
import com.ipn.mx.ordenservicio.dto.TecnicoDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ComparadorFolioTest {

    private static OrdenServicioDTO orden(int idFila, LocalDate instalacion, int cantidad, String anticipo,
                                          String total, String ivaServicio) {
        return new OrdenServicioDTO(1, "TX-0016", LocalDate.of(2026, 12, 10), instalacion, LocalTime.of(10, 0),
                "Llamar antes", new BigDecimal(ivaServicio), new BigDecimal("0.16"), new BigDecimal("1499.99"),
                new BigDecimal("192.00"), new BigDecimal(total), new BigDecimal(anticipo), BigDecimal.ZERO,
                5, "Carlos Ramírez", 8, "Av. Hidalgo 120, Col. Centro, Texcoco, C.P. 56100", 1, "Mostrador",
                2, "Ana Martínez", 3, "Sin pagar", 1, "Efectivo", null, null,
                List.of(new PantallaDTO(idFila, "32-43", new BigDecimal("1000"), BigDecimal.ZERO, BigDecimal.ZERO,
                        BigDecimal.ZERO, new BigDecimal("1000"))),
                List.of(new MaterialDTO(idFila, 1, "NB-X200", cantidad, new BigDecimal("199.99"), null)),
                List.of(new SoporteDTO(idFila, "Fijo", 1, new BigDecimal("300"), null)),
                List.of(new TecnicoDTO(3, "Roberto Hernández")), "Pendiente");
    }

    private static EntregaDTO entrega(TipoEntrega tipo, String direccion, String sucursal, String envio) {
        return new EntregaDTO(1, "TX-0018", LocalDate.of(2026, 12, 10), tipo, LocalDate.of(2026, 12, 21), null,
                new BigDecimal("399.98"), BigDecimal.ZERO, new BigDecimal(envio), new BigDecimal("0.16"),
                BigDecimal.ZERO, new BigDecimal("579.98"), BigDecimal.ZERO, BigDecimal.ZERO, 5, "Carlos Ramírez",
                2, "Ana Martínez", 1, "Mostrador", 1, "Sucursal Texcoco", null, sucursal, null, direccion,
                1, "Efectivo", 3, "Sin pagar",
                List.of(new DetalleDTO(1, 1, "NB-X200", 2, new BigDecimal("199.99"), null)), "Pendiente");
    }

    @Test
    void lasFilasConOtrosIdsPeroIgualContenidoNoSonCambio() {
        LocalDate dia = LocalDate.of(2026, 12, 20);
        assertThat(ComparadorFolio.orden(orden(1, dia, 1, "0", "1691.99", "0.16"),
                orden(9, dia, 1, "0.00", "1691.99", "0.1600"))).isEmpty();
    }

    @Test
    void devuelveSoloLosCamposQueCambiaronComoTextoLegible() {
        List<CambioDTO> cambios = ComparadorFolio.orden(
                orden(1, LocalDate.of(2026, 12, 20), 1, "0", "1691.99", "0.16"),
                orden(2, LocalDate.of(2026, 12, 27), 2, "500", "2155.98", "0"));

        assertThat(cambios).containsExactly(
                new CambioDTO("Fecha de instalación", "2026-12-20", "2026-12-27"),
                new CambioDTO("IVA de servicio", "16 %", "0 %"),
                new CambioDTO("Anticipo", "0.00", "500.00"),
                new CambioDTO("Materiales", "1 × NB-X200 a $199.99", "2 × NB-X200 a $199.99"),
                new CambioDTO("Total", "1691.99", "2155.98"));
    }

    @Test
    void enLaEntregaCompruebaTipoDireccionYSucursal() {
        List<CambioDTO> cambios = ComparadorFolio.entrega(
                entrega(TipoEntrega.Domicilio, "Calle 5, Col. Centro, Texcoco, C.P. 56100", null, "100"),
                entrega(TipoEntrega.Sucursal, null, "Sucursal Texcoco", "0"));

        assertThat(cambios).containsExactly(
                new CambioDTO("Tipo de entrega", "A domicilio", "En sucursal"),
                new CambioDTO("Dirección", "Calle 5, Col. Centro, Texcoco, C.P. 56100", null),
                new CambioDTO("Sucursal de entrega", null, "Sucursal Texcoco"),
                new CambioDTO("Costo de envío", "100.00", "0.00"));
    }

    @Test
    void losTecnicosSoloCambianSiLaListaEsDistinta() {
        assertThat(ComparadorFolio.tecnicos(List.of("Roberto Hernández"), List.of("Roberto Hernández"))).isEmpty();
        assertThat(ComparadorFolio.tecnicos(List.of("Roberto Hernández"), List.of("Juan Pérez", "Roberto Hernández")))
                .containsExactly(new CambioDTO("Técnicos", "Roberto Hernández", "Juan Pérez\nRoberto Hernández"));
        assertThat(ComparadorFolio.tecnicos(List.of(), List.of("Juan Pérez")))
                .containsExactly(new CambioDTO("Técnicos", null, "Juan Pérez"));
    }

    @Test
    void enElClienteUnDatoVacioEsIgualANull() {
        ClienteDTO antes = new ClienteDTO(5, "Carlos", "", "5512345678", null);
        assertThat(ComparadorFolio.cliente(antes, new ClienteDTO(5, "Carlos", null, "5512345678", " "))).isEmpty();
        assertThat(ComparadorFolio.cliente(antes, new ClienteDTO(5, "Carlos Ramírez", null, "5512345678", "c@example.com")))
                .containsExactly(new CambioDTO("Nombre", "Carlos", "Carlos Ramírez"),
                        new CambioDTO("Correo", null, "c@example.com"));
    }
}
