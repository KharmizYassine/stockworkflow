package com.stockflow.service;

import com.stockflow.dto.ProductRequest;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.model.Product;
import com.stockflow.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final SupplierService supplierService;

    public ProductService(ProductRepository repository, SupplierService supplierService) {
        this.repository = repository;
        this.supplierService = supplierService;
    }

    public List<Product> search(String name, Long supplierId) {
        return repository.search(name, supplierId);
    }

    public List<Product> findLowStock() { return repository.findLowStock(); }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + id));
    }

    public Product create(ProductRequest request) {
        Product product = new Product();
        apply(product, request);
        return repository.save(product);
    }

    public Product update(Long id, ProductRequest request) {
        Product product = findById(id);
        apply(product, request);
        return repository.save(product);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }

    private void apply(Product product, ProductRequest r) {
        product.setSku(r.sku());
        product.setName(r.name());
        product.setPrice(r.price());
        product.setQuantity(r.quantity());
        product.setMinThreshold(r.minThreshold());
        product.setSupplier(supplierService.findById(r.supplierId()));
    }
}
