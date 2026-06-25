package com.pub.boleta.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class BoletaDTO {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class GenerarRequest {

        @NotNull(message = "El ID de pedido es obligatorio")
        private Long idPedido;

        @NotBlank(message = "El método de pago es obligatorio")
        @Pattern(regexp = "EFECTIVO|TARJETA_DEBITO|TARJETA_CREDITO|TRANSFERENCIA",
                 message = "Método: EFECTIVO, TARJETA_DEBITO, TARJETA_CREDITO, TRANSFERENCIA")
        private String metodoPago;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long idBoleta;
        private Long idPedido;
        private Long idCliente;
        private String nombreCliente;
        private Long idMesa;
        private LocalDateTime fechaEmision;
        private BigDecimal subtotal;
        private BigDecimal impuesto;
        private BigDecimal total;
        private String metodoPago;
        private String estado;
    }

    // DTO interno para consumir ms-pedido via Feign
    @Data @NoArgsConstructor
    public static class PedidoInfo {
        private Long idPedido;
        private Long idCliente;
        private Long idMesa;
        private String estado;
        private BigDecimal total;
        private List<DetalleInfo> detalles;
    }

    @Data @NoArgsConstructor
    public static class DetalleInfo {
        private Long idProducto;
        private String nombreProducto;
        private BigDecimal precioUnitario;
        private Integer cantidad;
        private BigDecimal subtotal;
    }
}
