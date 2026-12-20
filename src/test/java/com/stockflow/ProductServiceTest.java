package com.stockflow;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.stockflow.dto.ProductRequest;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.model.Product;
import com.stockflow.model.Supplier;
import com.stockflow.repository.ProductRepository;
import com.stockflow.service.ProductService;
import com.stockflow.service.SupplierService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository repository;
    @Mock SupplierService supplierService;
    @InjectMocks ProductService service;

    @Test
    void creationAvecFournisseurInexistantEchoue() {
        when(supplierService.findById(99L)).thenThrow(new ResourceNotFoundException("Fournisseur introuvable : 99"));
        ProductRequest request = new ProductRequest("SKU-1", "Souris", new BigDecimal("50.00"), 10, 2, 99L);

        assertThrows(ResourceNotFoundException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }

    @Test
    void creationAssocieLeFournisseur() {
        Supplier supplier = new Supplier();
        supplier.setId(1L);
        when(supplierService.findById(1L)).thenReturn(supplier);
        when(repository.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));

        Product created = service.create(new ProductRequest("SKU-2", "Ecran", new BigDecimal("1200"), 5, 1, 1L));

        assertEquals("Ecran", created.getName());
        assertSame(supplier, created.getSupplier());
    }

    @Test
    void lowStockDelegueAuRepository() {
        Product p = new Product();
        when(repository.findLowStock()).thenReturn(List.of(p));

        assertEquals(1, service.findLowStock().size());
    }
}
