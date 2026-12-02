package com.ipn.mx;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Comprueba que el contexto arranca (sin BD) con toda la configuración de la fundación. */
@SpringBootTest
@ActiveProfiles("test")
class GestikApplicationTests {

    @Test
    void contextLoads() {
    }

}
