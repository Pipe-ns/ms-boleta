package com.pub.boleta.service;

import com.pub.boleta.client.ClienteClient;
import com.pub.boleta.client.PedidoClient;
import com.pub.boleta.dto.BoletaDTO;
import com.pub.boleta.model.Boleta;
import com.pub.boleta.repository.BoletaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BoletaService {

    private static final BigDecimal TASA_IVA = new BigDecimal("0.19");

    private final BoletaRepository boletaRepository;
    private final PedidoClient pedidoClient;
    private final ClienteClient clienteClient;

    public List<BoletaDTO.Response> listarTodas() {
        return boletaRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public BoletaDTO.Response obtenerPorId(Long id) {
        return toResponse(buscarPorId(id));
    }

    public List<BoletaDTO.Response> obtenerPorCliente(Long idCliente) {
        return boletaRepository.findByIdCliente(idCliente)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<BoletaDTO.Response> obtenerPorEstado(String estado) {
        return boletaRepository.findByEstado(estado.toUpperCase())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<BoletaDTO.Response> obtenerPorRangoDeFechas(LocalDateTime inicio, LocalDateTime fin) {
        return boletaRepository.findByFechaEmisionBetween(inicio, fin)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Genera una boleta automáticamente a partir de un pedido.
     * Calcula subtotal (sin IVA), IVA (19%) y total.
     */
    public BoletaDTO.Response generarDesdePedido(BoletaDTO.GenerarRequest req) {
        // Verificar que no exista ya una boleta para ese pedido
        if (boletaRepository.findByIdPedido(req.getIdPedido()).isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe una boleta para el pedido ID: " + req.getIdPedido());
        }

        // Obtener info del pedido via Feign
        BoletaDTO.PedidoInfo pedido = pedidoClient.obtenerPedido(req.getIdPedido());

        if (pedido == null) {
            throw new EntityNotFoundException("Pedido con ID " + req.getIdPedido() + " no encontrado");
        }
        if ("CANCELADO".equals(pedido.getEstado())) {
            throw new IllegalArgumentException("No se puede generar boleta para un pedido CANCELADO");
        }

        BigDecimal totalBruto = pedido.getTotal() != null ? pedido.getTotal() : BigDecimal.ZERO;

        // subtotal = total / (1 + IVA) → neto sin impuesto
        BigDecimal subtotal = totalBruto.divide(BigDecimal.ONE.add(TASA_IVA), 2, RoundingMode.HALF_UP);
        BigDecimal impuesto = totalBruto.subtract(subtotal).setScale(2, RoundingMode.HALF_UP);

        Boleta boleta = Boleta.builder()
                .idPedido(pedido.getIdPedido())
                .idCliente(pedido.getIdCliente())
                .idMesa(pedido.getIdMesa())
                .subtotal(subtotal)
                .impuesto(impuesto)
                .total(totalBruto)
                .metodoPago(req.getMetodoPago())
                .estado("EMITIDA")
                .build();

        Boleta guardada = boletaRepository.save(boleta);

        // Actualizar estado del pedido a ENTREGADO
        pedidoClient.cambiarEstadoPedido(pedido.getIdPedido(), "ENTREGADO");

        return toResponse(guardada);
    }

    public BoletaDTO.Response marcarPagada(Long id) {
        Boleta boleta = buscarPorId(id);
        if (!"EMITIDA".equals(boleta.getEstado())) {
            throw new IllegalArgumentException("Solo se pueden pagar boletas con estado EMITIDA");
        }
        boleta.setEstado("PAGADA");
        return toResponse(boletaRepository.save(boleta));
    }

    public BoletaDTO.Response anular(Long id) {
        Boleta boleta = buscarPorId(id);
        if ("ANULADA".equals(boleta.getEstado())) {
            throw new IllegalArgumentException("La boleta ya está anulada");
        }
        boleta.setEstado("ANULADA");
        return toResponse(boletaRepository.save(boleta));
    }

    public void eliminar(Long id) {
        buscarPorId(id);
        boletaRepository.deleteById(id);
    }

    private Boleta buscarPorId(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Boleta con ID " + id + " no encontrada"));
    }

    private BoletaDTO.Response toResponse(Boleta b) {
        String nombreCliente = null;
        try {
            ClienteClient.ClienteInfo cliente = clienteClient.obtenerCliente(b.getIdCliente());
            if (cliente != null) {
                nombreCliente = cliente.getNombre() + " " + cliente.getApellido();
            }
        } catch (Exception ignored) {}

        return BoletaDTO.Response.builder()
                .idBoleta(b.getIdBoleta())
                .idPedido(b.getIdPedido())
                .idCliente(b.getIdCliente())
                .nombreCliente(nombreCliente)
                .idMesa(b.getIdMesa())
                .fechaEmision(b.getFechaEmision())
                .subtotal(b.getSubtotal())
                .impuesto(b.getImpuesto())
                .total(b.getTotal())
                .metodoPago(b.getMetodoPago())
                .estado(b.getEstado())
                .build();
    }
}
