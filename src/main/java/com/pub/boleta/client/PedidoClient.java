package com.pub.boleta.client;

import com.pub.boleta.dto.BoletaDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ms-pedido", url = "${feign.pedido.url}")
public interface PedidoClient {

    @GetMapping("/api/pedidos/{id}")
    BoletaDTO.PedidoInfo obtenerPedido(@PathVariable("id") Long id);

    @PatchMapping("/api/pedidos/{id}/estado")
    BoletaDTO.PedidoInfo cambiarEstadoPedido(
            @PathVariable("id") Long id,
            @RequestParam String estado);
}
