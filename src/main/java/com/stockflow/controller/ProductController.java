package com.stockflow.controller;

import com.stockflow.dto.ProductRequest;
import com.stockflow.model.Product;
import com.stockflow.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) { this.service = service; }

    /** Recherche/filtre : /api/products?name=clav&supplierId=1 */
    @GetMapping
    public List<Product> search(@RequestParam(required = false) String name,
                                @RequestParam(required = false) Long supplierId) {
        return service.search(name, supplierId);
    }

    /** Alerte stock faible : produits dont quantity <= minThreshold */
    @GetMapping("/low-stock")
    public List<Product> lowStock() { return service.findLowStock(); }

    @GetMapping("/{id}")
    public Product findById(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest request) { return service.create(request); }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
