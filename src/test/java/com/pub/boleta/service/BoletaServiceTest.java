package com.pub.boleta.service;

import com.pub.boleta.client.ClienteClient;
import com.pub.boleta.client.PedidoClient;
import com.pub.boleta.model.Boleta;
import com.pub.boleta.dto.BoletaDTO;
import com.pub.boleta.repository.BoletaRepository;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de BoletaService usando JUnit 5 + Mockito.
 * Los datos de prueba se generan dinámicamente con Datafaker.
 * Los Feign Clients (PedidoClient, ClienteClient) se simulan con mocks.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BoletaService - pruebas unitarias")
class BoletaServiceTest {

    @Mock
    private BoletaRepository boletaRepository;

    @Mock
    private PedidoClient pedidoClient;

    @Mock
    private ClienteClient clienteClient;

    @InjectMocks
    private BoletaService boletaService;

    private final Faker faker = new Faker();

    private Boleta boletaDePrueba;

    @BeforeEach
    void setUp() {
        BigDecimal total = BigDecimal.valueOf(faker.number().randomDouble(2, 1000, 50000));
        BigDecimal subtotal = total.divide(BigDecimal.valueOf(1.19), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal impuesto = total.subtract(subtotal);

        boletaDePrueba = Boleta.builder()
                .idBoleta(1L)
                .idPedido(faker.number().randomNumber(3, true))
                .idCliente(faker.number().randomNumber(3, true))
                .idMesa(faker.number().randomNumber(2, true))
                .fechaEmision(LocalDateTime.now())
                .subtotal(subtotal)
                .impuesto(impuesto)
                .total(total)
                .metodoPago("EFECTIVO")
                .estado("EMITIDA")
                .build();
    }

    @Test
    @DisplayName("Debe retornar la boleta cuando el ID existe")
    void obtenerPorId_DeberiaRetornarBoleta_CuandoExiste() {
        when(boletaRepository.findById(1L)).thenReturn(Optional.of(boletaDePrueba));

        BoletaDTO.Response respuesta = boletaService.obtenerPorId(1L);

        assertThat(respuesta.getIdBoleta()).isEqualTo(1L);
        assertThat(respuesta.getTotal()).isEqualTo(boletaDePrueba.getTotal());
    }

    @Test
    @DisplayName("Debe listar todas las boletas registradas")
    void listarTodas_DeberiaRetornarListaDeBoletas() {
        when(boletaRepository.findAll()).thenReturn(List.of(boletaDePrueba));

        List<BoletaDTO.Response> resultado = boletaService.listarTodas();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getMetodoPago()).isEqualTo(boletaDePrueba.getMetodoPago());
    }

    @Test
    @DisplayName("Debe marcar la boleta como pagada")
    void marcarPagada_DeberiaActualizarEstado() {
        when(boletaRepository.findById(1L)).thenReturn(Optional.of(boletaDePrueba));
        when(boletaRepository.save(any(Boleta.class))).thenReturn(boletaDePrueba);

        BoletaDTO.Response respuesta = boletaService.marcarPagada(1L);

        assertThat(respuesta.getEstado()).isEqualTo("PAGADA");
    }
}
