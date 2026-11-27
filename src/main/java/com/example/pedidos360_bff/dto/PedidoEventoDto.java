package com.example.pedidos360_bff.dto;

import java.time.Instant;

public record PedidoEventoDto(
        String evento,
        String origen,
        Object payload,
        Instant timestamp
) {}