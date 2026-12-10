package com.ipn.mx.historial.domain;

import com.ipn.mx.historial.dto.CambioDTO;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/** Guarda la lista de cambios como texto JSON; la columna es JSONB por el {@code ?::jsonb} de la entidad. */
@Converter
public class CambiosConverter implements AttributeConverter<List<CambioDTO>, String> {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final TypeReference<List<CambioDTO>> TIPO = new TypeReference<>() {
    };

    @Override
    public String convertToDatabaseColumn(List<CambioDTO> cambios) {
        return JSON.writeValueAsString(cambios == null ? List.of() : cambios);
    }

    @Override
    public List<CambioDTO> convertToEntityAttribute(String json) {
        return json == null ? List.of() : JSON.readValue(json, TIPO);
    }
}
