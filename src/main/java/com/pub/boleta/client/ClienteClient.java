package com.pub.boleta.client;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-cliente", url = "${feign.cliente.url}")
public interface ClienteClient {

    @GetMapping("/api/clientes/{id}")
    ClienteInfo obtenerCliente(@PathVariable("id") Long id);

    @Data
    @NoArgsConstructor
    class ClienteInfo {
        private String nombre;
        private String apellido;
    }
}
