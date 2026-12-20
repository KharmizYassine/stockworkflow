package com.stockflow.controller;

import com.stockflow.dto.OrderRequest;
import com.stockflow.model.OrderStatus;
import com.stockflow.model.PurchaseOrder;
import com.stockflow.service.PurchaseOrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class PurchaseOrderController {

    private final PurchaseOrderService service;

    public PurchaseOrderController(PurchaseOrderService service) { this.service = service; }

    @GetMapping
    public List<PurchaseOrder> findAll(@RequestParam(required = false) OrderStatus status) {
        return service.findAll(status);
    }

    @GetMapping("/{id}")
    public PurchaseOrder findById(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrder create(@Valid @RequestBody OrderRequest request) { return service.create(request); }

    @PutMapping("/{id}/receive")
    public PurchaseOrder receive(@PathVariable Long id) { return service.receive(id); }

    @PutMapping("/{id}/cancel")
    public PurchaseOrder cancel(@PathVariable Long id) { return service.cancel(id); }
}
