package com.example.pedidos360_bff.service;

import com.example.pedidos360_bff.dto.PedidoEventoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class BffKafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(BffKafkaProducerService.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topicoPedidos;
    private final String topicoEstados;

    public BffKafkaProducerService(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topicos.pedidos}") String topicoPedidos,
            @Value("${app.kafka.topicos.estados}") String topicoEstados
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicoPedidos = topicoPedidos;
        this.topicoEstados = topicoEstados;
    }

    public void publicarEventoPedido(String key, String evento, String origen, Object payload) {
        enviar(topicoPedidos, key, new PedidoEventoDto(evento, origen, payload, Instant.now()));
    }

    public void publicarEventoEstado(String key, String evento, String origen, Object payload) {
        enviar(topicoEstados, key, new PedidoEventoDto(evento, origen, payload, Instant.now()));
    }

    private void enviar(String topico, String key, PedidoEventoDto mensaje) {
        kafkaTemplate.send(topico, key, mensaje)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Error enviando evento a Kafka [topico={}, key={}]: {}", topico, key, ex.getMessage());
                    } else if (result != null) {
                        log.info("Evento enviado a Kafka [topico={}, particion={}, offset={}, evento={}]",
                                topico,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset(),
                                mensaje.evento());
                    }
                });
    }
}