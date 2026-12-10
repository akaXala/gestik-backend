package com.ipn.mx.historial.domain;

import com.ipn.mx.historial.dto.CambioDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CambiosConverterTest {

    private final CambiosConverter converter = new CambiosConverter();

    @Test
    void ida_y_vuelta_conserva_acentos_saltos_de_linea_y_nulos() {
        List<CambioDTO> cambios = List.of(new CambioDTO("Técnicos", null, "Juan Pérez\nRoberto Hernández"));
        String json = converter.convertToDatabaseColumn(cambios);
        assertThat(converter.convertToEntityAttribute(json)).isEqualTo(cambios);
        assertThat(converter.convertToDatabaseColumn(null)).isEqualTo("[]");
    }
}
