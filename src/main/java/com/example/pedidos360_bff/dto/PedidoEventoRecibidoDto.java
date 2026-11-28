package com.example.pedidos360_bff.dto;

import java.time.Instant;

/** Cubre los dos formatos que llegan a pedidos-estados: el del BFF y el de Orders. */
public record PedidoEventoRecibidoDto(
        String evento,
        String origen,
        Object payload,
        Long pedidoId,
        Long productoId,
        Integer cantidad,
        String estado,
        Instant timestamp
) {}
