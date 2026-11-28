package com.example.pedidos360_bff.service;

import com.example.pedidos360_bff.dto.PedidoEventoRecibidoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EstadoPedidoProcesadorService {

    private static final Logger log = LoggerFactory.getLogger(EstadoPedidoProcesadorService.class);

    public void procesar(String clave, PedidoEventoRecibidoDto evento) {
        if (evento == null || evento.evento() == null || evento.evento().isBlank()) {
            throw new IllegalArgumentException("Evento de estado inválido: sin tipo de evento");
        }
        String pedido = evento.pedidoId() != null ? String.valueOf(evento.pedidoId()) : clave;
        String estado = evento.estado() != null ? evento.estado()
                : (evento.payload() != null ? String.valueOf(evento.payload()) : "desconocido");

        log.info("Notificación de estado: pedido={} estado={} evento={} origen={}",
                pedido, estado, evento.evento(), evento.origen() != null ? evento.origen() : "orders");
    }
}