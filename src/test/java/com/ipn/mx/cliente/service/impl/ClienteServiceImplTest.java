package com.ipn.mx.cliente.service.impl;

import com.ipn.mx.cliente.domain.Cliente;
import com.ipn.mx.cliente.dto.CreateOrUpdateClienteDTO;
import com.ipn.mx.cliente.repository.ClienteRepository;
import com.ipn.mx.historial.dto.CambioDTO;
import com.ipn.mx.historial.service.HistorialService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock private ClienteRepository repository;
    @Mock private HistorialService historial;
    @InjectMocks private ClienteServiceImpl service;

    @BeforeEach
    void clienteGuardado() {
        when(repository.findById(5)).thenReturn(Optional.of(Cliente.builder().idCliente(5).nombre("Carlos")
                .telefono("5512345678").activoCliente(true).build()));
        when(repository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void laCorreccionSeAnotaConLosCamposQueCambiaron() {
        service.update(5, new CreateOrUpdateClienteDTO("Carlos Ramírez", null, "5512345678", "c@example.com"));

        verify(historial).registrarCliente(5, List.of(new CambioDTO("Nombre", "Carlos", "Carlos Ramírez"),
                new CambioDTO("Correo", null, "c@example.com")));
    }

    @Test
    void sinCambiosLaListaVaVaciaYElHistorialNoAnotaNada() {
        service.update(5, new CreateOrUpdateClienteDTO("Carlos", "", "5512345678", null));

        verify(historial).registrarCliente(5, List.of());
    }
}
