package com.ipn.mx.historial.service;

import com.ipn.mx.cliente.dto.ClienteDTO;
import com.ipn.mx.cliente.dto.DireccionDTO;
import com.ipn.mx.cliente.mapper.DireccionMapper;
import com.ipn.mx.entrega.domain.TipoEntrega;
import com.ipn.mx.entrega.dto.EntregaDTO;
import com.ipn.mx.historial.dto.CambioDTO;
import com.ipn.mx.ordenservicio.dto.OrdenServicioDTO;
import com.ipn.mx.ordenservicio.dto.PantallaDTO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Compara dos fotos de un folio (o de un cliente o dirección) y devuelve solo los campos que cambiaron,
 * como texto legible (RN-16-01 y 02). Los ids de las filas hijas no se comparan: si el contenido es el mismo,
 * no hay cambio (RN-16-03).
 */
public final class ComparadorFolio {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final String DIRECCION = "Dirección";
    private static final String CLIENTE = "Cliente";
    private static final String OBSERVACIONES = "Observaciones";
    private static final String ANTICIPO = "Anticipo";
    private static final String TOTAL = "Total";
    private static final String MEDIO = "Medio de contacto";
    private static final String METODO = "Método de pago";
    private static final String ESTATUS = "Estatus de pago";

    private record Campo<T>(String etiqueta, Function<T, String> valor) {
    }

    private static final List<Campo<OrdenServicioDTO>> ORDEN = List.of(
            new Campo<>("Fecha de instalación", o -> fecha(o.fechaInstalacion())),
            new Campo<>("Hora de instalación", o -> hora(o.horaInstalacion())),
            new Campo<>(CLIENTE, o -> texto(o.nombreCliente())),
            new Campo<>(DIRECCION, o -> texto(o.direccion())),
            new Campo<>(MEDIO, o -> texto(o.medioContacto())),
            new Campo<>("Responsable", o -> texto(o.nombreEmpleado())),
            new Campo<>(ESTATUS, o -> texto(o.estatusPago())),
            new Campo<>(METODO, o -> texto(o.metodoPago())),
            new Campo<>("Disponibilidad de soporte", o -> texto(o.disponibilidad())),
            new Campo<>(OBSERVACIONES, o -> texto(o.observaciones())),
            new Campo<>("IVA de servicio", o -> tasa(o.ivaServicioTasa())),
            new Campo<>("IVA de material", o -> tasa(o.ivaMaterialTasa())),
            new Campo<>(ANTICIPO, o -> importe(o.anticipo())),
            new Campo<>("Pantallas", o -> lista(o.pantallas(), ComparadorFolio::pantalla)),
            new Campo<>("Materiales", o -> lista(o.materiales(),
                    m -> renglon(m.cantidad(), m.descripcion(), m.precioUnitario()))),
            new Campo<>("Soportes", o -> lista(o.soportes(),
                    s -> renglon(s.cantidad(), s.descripcion(), s.precioUnitario()))),
            new Campo<>(TOTAL, o -> importe(o.total())));

    private static final List<Campo<EntregaDTO>> ENTREGA = List.of(
            new Campo<>("Tipo de entrega", e -> tipo(e.tipoEntrega())),
            new Campo<>("Fecha de entrega", e -> fecha(e.fechaEntrega())),
            new Campo<>(CLIENTE, e -> texto(e.nombreCliente())),
            new Campo<>(DIRECCION, e -> texto(e.direccion())),
            new Campo<>("Sucursal de entrega", e -> texto(e.sucursalEntrega())),
            new Campo<>("Vendedor", e -> texto(e.nombreVendedor())),
            new Campo<>(MEDIO, e -> texto(e.medioContacto())),
            new Campo<>(METODO, e -> texto(e.metodoPago())),
            new Campo<>(ESTATUS, e -> texto(e.estatusPago())),
            new Campo<>(OBSERVACIONES, e -> texto(e.observaciones())),
            new Campo<>("Descuento", e -> importe(e.descuento())),
            new Campo<>("Costo de envío", e -> importe(e.costoEnvio())),
            new Campo<>(ANTICIPO, e -> importe(e.anticipo())),
            new Campo<>("Productos", e -> lista(e.detalle(),
                    d -> renglon(d.cantidad(), d.descripcion(), d.precioUnitario()))),
            new Campo<>(TOTAL, e -> importe(e.total())));

    private static final List<Campo<ClienteDTO>> DATOS_CLIENTE = List.of(
            new Campo<>("Nombre", c -> texto(c.nombre())),
            new Campo<>("Empresa", c -> texto(c.empresa())),
            new Campo<>("Teléfono", c -> texto(c.telefono())),
            new Campo<>("Correo", c -> texto(c.correo())));

    private static final List<Campo<DireccionDTO>> DATOS_DIRECCION = List.of(
            new Campo<>(DIRECCION, DireccionMapper::textoDireccion),
            new Campo<>("Referencias", d -> texto(d.referencias())));

    private ComparadorFolio() {
    }

    public static List<CambioDTO> orden(OrdenServicioDTO antes, OrdenServicioDTO despues) {
        return comparar(ORDEN, antes, despues);
    }

    public static List<CambioDTO> entrega(EntregaDTO antes, EntregaDTO despues) {
        return comparar(ENTREGA, antes, despues);
    }

    public static List<CambioDTO> cliente(ClienteDTO antes, ClienteDTO despues) {
        return comparar(DATOS_CLIENTE, antes, despues);
    }

    public static List<CambioDTO> direccion(DireccionDTO antes, DireccionDTO despues) {
        return comparar(DATOS_DIRECCION, antes, despues);
    }

    /** Técnicos por nombre, en el orden de la BD. */
    public static List<CambioDTO> tecnicos(List<String> antes, List<String> despues) {
        CambioDTO cambio = new CambioDTO("Técnicos", lista(antes, Function.identity()), lista(despues, Function.identity()));
        return Objects.equals(cambio.antes(), cambio.despues()) ? List.of() : List.of(cambio);
    }

    private static <T> List<CambioDTO> comparar(List<Campo<T>> campos, T antes, T despues) {
        return campos.stream()
                .map(c -> new CambioDTO(c.etiqueta(), c.valor().apply(antes), c.valor().apply(despues)))
                .filter(c -> !Objects.equals(c.antes(), c.despues()))
                .toList();
    }

    private static String texto(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }

    private static String fecha(LocalDate f) {
        return f == null ? null : f.toString();
    }

    private static String hora(LocalTime h) {
        return h == null ? null : h.format(HORA);
    }

    private static String importe(BigDecimal n) {
        return n == null ? null : n.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String tasa(BigDecimal t) {
        return t == null ? null : t.movePointRight(2).stripTrailingZeros().toPlainString() + " %";
    }

    private static String tipo(TipoEntrega t) {
        if (t == null) {
            return null;
        }
        return switch (t) {
            case Domicilio -> "A domicilio";
            case Envio -> "Envío";
            case Sucursal -> "En sucursal";
        };
    }

    private static String pantalla(PantallaDTO p) {
        return p.tamanoPantallas() + ": muro firme " + importe(p.muroFirme()) + ", plafón falso "
                + importe(p.plafonFalso()) + ", techo " + importe(p.techo()) + ", desmontaje " + importe(p.desmontaje());
    }

    private static String renglon(Integer cantidad, String descripcion, BigDecimal precio) {
        return cantidad + " × " + descripcion + " a $" + importe(precio);
    }

    private static <T> String lista(List<T> elementos, Function<T, String> renglon) {
        return elementos == null || elementos.isEmpty() ? null
                : String.join("\n", elementos.stream().map(renglon).toList());
    }
}
