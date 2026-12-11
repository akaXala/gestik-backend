package com.ipn.mx.utilerias;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EstatusFolioTest {

    @Test
    void laBajaPesaMasQueLosComprobantes() {
        assertThat(EstatusFolio.de(true, false)).isEqualTo("Pendiente");
        assertThat(EstatusFolio.de(true, true)).isEqualTo("Completada");
        assertThat(EstatusFolio.de(false, true)).isEqualTo("Cancelada");
        assertThat(EstatusFolio.de(null, false)).isEqualTo("Cancelada");
    }
}
