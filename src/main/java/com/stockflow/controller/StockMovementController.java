package com.stockflow.controller;

import com.stockflow.dto.MovementRequest;
import com.stockflow.model.StockMovement;
import com.stockflow.service.StockMovementService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-movements")
public class StockMovementController {

    private final StockMovementService service;

    public StockMovementController(StockMovementService service) { this.service = service; }

    @GetMapping
    public List<StockMovement> findAll(@RequestParam(required = false) Long productId) {
        return service.findAll(productId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StockMovement record(@Valid @RequestBody MovementRequest request) {
        return service.record(request);
    }
}
