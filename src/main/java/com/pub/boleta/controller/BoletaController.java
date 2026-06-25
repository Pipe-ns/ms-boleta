package com.pub.boleta.controller;

import com.pub.boleta.dto.BoletaDTO;
import com.pub.boleta.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Todas las operaciones relacionadas a las boletas y su base de datos.")
public class BoletaController {

    private final BoletaService boletaService;

    @GetMapping
    @Operation(summary = "Listar boletas", description = "Enlista todas las boletas.")
    public ResponseEntity<CollectionModel<EntityModel<BoletaDTO.Response>>> listarTodas() {
        List<EntityModel<BoletaDTO.Response>> boletas = boletaService.listarTodas()
                .stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        Link selfLink = linkTo(methodOn(BoletaController.class).listarTodas()).withSelfRel();
        return ResponseEntity.ok(CollectionModel.of(boletas, selfLink));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Boleta por ID", description = "Muestra la boleta segun su ID.")
    public ResponseEntity<EntityModel<BoletaDTO.Response>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(toModel(boletaService.obtenerPorId(id)));
    }

    private EntityModel<BoletaDTO.Response> toModel(BoletaDTO.Response boleta) {
        return EntityModel.of(boleta,
                linkTo(methodOn(BoletaController.class).obtenerPorId(boleta.getIdBoleta())).withSelfRel(),
                linkTo(methodOn(BoletaController.class).listarTodas()).withRel("boletas"));
    }

    @GetMapping("/cliente/{idCliente}")
    @Operation(summary = "Boleta por Cliente", description = "Muestra la boleta segun el ID de un cliente.")
    public ResponseEntity<List<BoletaDTO.Response>> obtenerPorCliente(@PathVariable Long idCliente) {
        return ResponseEntity.ok(boletaService.obtenerPorCliente(idCliente));
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Estado boleta", description = "Muestra el estado de una boleta.")
    public ResponseEntity<List<BoletaDTO.Response>> obtenerPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(boletaService.obtenerPorEstado(estado));
    }

    @GetMapping("/rango")
    @Operation(summary = "Boleta por rango de fechas", description = "Muestra las boletas entre una fecha de inicio y una fecha final.")
    public ResponseEntity<List<BoletaDTO.Response>> obtenerPorRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(boletaService.obtenerPorRangoDeFechas(inicio, fin));
    }

    @PostMapping("/generar")
    @Operation(summary = "Generar boleta", description = "Genera la boleta segun el pedido entregado.")
    public ResponseEntity<BoletaDTO.Response> generarDesdePedido(
            @Valid @RequestBody BoletaDTO.GenerarRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boletaService.generarDesdePedido(req));
    }

    @PatchMapping("/{id}/pagar")
    @Operation(summary = "Pagar boleta", description = "Permite marcar la boleta como pagada.")
    public ResponseEntity<BoletaDTO.Response> marcarPagada(@PathVariable Long id) {
        return ResponseEntity.ok(boletaService.marcarPagada(id));
    }

    @PatchMapping("/{id}/anular")
    @Operation(summary = "Anular boleta", description = "Permite anular la boleta.")
    public ResponseEntity<BoletaDTO.Response> anular(@PathVariable Long id) {
        return ResponseEntity.ok(boletaService.anular(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar boleta por ID", description = "Elimina la boleta segun su ID.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        boletaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
