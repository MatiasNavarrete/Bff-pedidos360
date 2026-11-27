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
    }

    @Autowired
    private OrdersClient ordersClient;
    @Autowired
    private CatalogClient catalogClient;
    @Autowired
    private BffProducerService bffProducerService;
    @Autowired
    private BffKafkaProducerService bffKafkaProducerService;

    @GetMapping("/orders")
    public ResponseEntity<?> getOrders() { return ResponseEntity.ok(ordersClient.getOrders()); }

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@RequestBody Object order) {
        bffProducerService.emitir("{\"evento\": \"NUEVO_PEDIDO_RECIBIDO_BFF\", \"origen\": \"Frontend\"}");
        bffKafkaProducerService.publicarEventoPedido("nuevo-pedido", "NUEVO_PEDIDO_RECIBIDO_BFF", "Frontend", order);
        return ResponseEntity.ok("Pedido enviado a la cola con éxito");
    }

    @PutMapping("/orders/{id}/estado")
    public ResponseEntity<?> changeOrderState(@PathVariable Long id, @RequestParam String nuevoEstado) {
        bffProducerService.emitir("{\"evento\": \"CAMBIO_ESTADO_SOLICITADO_BFF\", \"pedidoId\": " + id + ", \"nuevoEstado\": \"" + nuevoEstado + "\"}");
        bffKafkaProducerService.publicarEventoEstado(String.valueOf(id), "CAMBIO_ESTADO_SOLICITADO_BFF", "Frontend", nuevoEstado);
        return ResponseEntity.ok(ordersClient.changeState(id, nuevoEstado));
    }

    @GetMapping("/catalog")
    public ResponseEntity<?> getCatalog() { return ResponseEntity.ok(catalogClient.getCatalog()); }
}