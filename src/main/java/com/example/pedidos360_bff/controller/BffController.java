package com.example.pedidos360_bff.controller;

import com.example.pedidos360_bff.service.BffKafkaProducerService;
import com.example.pedidos360_bff.service.BffProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/bff")
public class BffController {

    @FeignClient(name = "ms-orders", url = "${ms.orders.url}")
    interface OrdersClient {
        @GetMapping("/api/orders") Object getOrders();
        @PostMapping("/api/orders") Object createOrder(@RequestBody Object order);
        @PutMapping("/api/orders/{id}/estado") Object changeState(@PathVariable("id") Long id, @RequestParam("nuevoEstado") String estado);
    }

    @FeignClient(name = "ms-catalog", url = "${ms.catalog.url}")
    interface CatalogClient {
        @GetMapping("/api/catalog/productos") Object getCatalog();
        @PostMapping("/api/catalog/productos") Object createProduct(@RequestBody Object producto);
    }

    @FeignClient(name = "ms-admin", url = "${ms.admin.url:http://localhost:8084}")
    interface AdminClient {
        @GetMapping("/api/kafka/topicos") Object topicosKafka();
        @GetMapping("/api/kafka/grupos") Object gruposKafka();
        @GetMapping("/api/kafka/auditoria") Object auditoriaKafka();
    }

    @Autowired
    private OrdersClient ordersClient;
    @Autowired
    private CatalogClient catalogClient;
    @Autowired
    private AdminClient adminClient;
    @Autowired
    private BffProducerService bffProducerService;
    @Autowired
    private BffKafkaProducerService bffKafkaProducerService;

    @GetMapping("/orders")
    public ResponseEntity<?> getOrders() { return ResponseEntity.ok(ordersClient.getOrders()); }

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@RequestBody Object order) {
        // 1) Se guarda realmente el pedido en el microservicio Orders
        Object creado = ordersClient.createOrder(order);
        // 2) Se publica la auditoría en Service Bus y el evento en Kafka
        bffProducerService.emitir("{\"evento\": \"NUEVO_PEDIDO_RECIBIDO_BFF\", \"origen\": \"Frontend\"}");
        bffKafkaProducerService.publicarEventoPedido("nuevo-pedido", "NUEVO_PEDIDO_RECIBIDO_BFF", "Frontend", order);
        return ResponseEntity.ok(creado);
    }

    @PutMapping("/orders/{id}/estado")
    public ResponseEntity<?> changeOrderState(@PathVariable Long id, @RequestParam String nuevoEstado) {
        bffProducerService.emitir("{\"evento\": \"CAMBIO_ESTADO_SOLICITADO_BFF\", \"pedidoId\": " + id + ", \"nuevoEstado\": \"" + nuevoEstado + "\"}");
        bffKafkaProducerService.publicarEventoEstado(String.valueOf(id), "CAMBIO_ESTADO_SOLICITADO_BFF", "Frontend", nuevoEstado);
        return ResponseEntity.ok(ordersClient.changeState(id, nuevoEstado));
    }

    @GetMapping("/catalog")
    public ResponseEntity<?> getCatalog() { return ResponseEntity.ok(catalogClient.getCatalog()); }

    @PostMapping("/catalog")
    public ResponseEntity<?> createProduct(@RequestBody Object producto) {
        return ResponseEntity.ok(catalogClient.createProduct(producto));
    }

    // ---- Monitoreo Kafka (consulta al microservicio admin) ----

    @GetMapping("/admin/kafka/topicos")
    public ResponseEntity<?> topicosKafka() { return ResponseEntity.ok(adminClient.topicosKafka()); }

    @GetMapping("/admin/kafka/grupos")
    public ResponseEntity<?> gruposKafka() { return ResponseEntity.ok(adminClient.gruposKafka()); }

    @GetMapping("/admin/kafka/auditoria")
    public ResponseEntity<?> auditoriaKafka() { return ResponseEntity.ok(adminClient.auditoriaKafka()); }
}