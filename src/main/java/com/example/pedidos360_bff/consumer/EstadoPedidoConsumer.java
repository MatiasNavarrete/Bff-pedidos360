package com.example.pedidos360_bff.consumer;

import com.example.pedidos360_bff.dto.PedidoEventoRecibidoDto;
import com.example.pedidos360_bff.service.EstadoPedidoProcesadorService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EstadoPedidoConsumer {

    private static final Logger log = LoggerFactory.getLogger(EstadoPedidoConsumer.class);

    private final EstadoPedidoProcesadorService procesador;

    public EstadoPedidoConsumer(EstadoPedidoProcesadorService procesador) {
        this.procesador = procesador;
    }

    @KafkaListener(topics = "${app.kafka.topicos.estados}", groupId = "${app.kafka.consumer.group-id}")
    public void consumir(ConsumerRecord<String, PedidoEventoRecibidoDto> record) {
        log.info("Evento de estado recibido [topico={}, particion={}, offset={}, clave={}]",
                record.topic(), record.partition(), record.offset(), record.key());
        procesador.procesar(record.key(), record.value());
    }
}
