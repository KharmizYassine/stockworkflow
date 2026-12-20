package com.stockflow;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.stockflow.dto.MovementRequest;
import com.stockflow.exception.BusinessException;
import com.stockflow.model.MovementType;
import com.stockflow.model.Product;
import com.stockflow.repository.ProductRepository;
import com.stockflow.repository.StockMovementRepository;
import com.stockflow.service.ProductService;
import com.stockflow.service.StockMovementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StockMovementServiceTest {

    @Mock ProductService productService;
    @Mock ProductRepository productRepository;
    @Mock StockMovementRepository movementRepository;
    @InjectMocks StockMovementService service;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Clavier");
        product.setSku("KB-001");
        product.setQuantity(10);
        product.setMinThreshold(3);
    }

    @Test
    void entreeAugmenteLeStock() {
        when(productService.findById(1L)).thenReturn(product);
        when(movementRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.record(new MovementRequest(1L, MovementType.IN, 5, "Livraison"));

        assertEquals(15, product.getQuantity());
    }

    @Test
    void sortieDiminueLeStock() {
        when(productService.findById(1L)).thenReturn(product);
        when(movementRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.record(new MovementRequest(1L, MovementType.OUT, 4, "Vente"));

        assertEquals(6, product.getQuantity());
    }

    @Test
    void sortieSuperieureAuStockEstRefusee() {
        when(productService.findById(1L)).thenReturn(product);

        assertThrows(BusinessException.class,
                () -> service.record(new MovementRequest(1L, MovementType.OUT, 11, "Trop")));

        assertEquals(10, product.getQuantity());
        verify(movementRepository, never()).save(any());
    }

    @Test
    void produitEnAlerteQuandQuantiteSousLeSeuil() {
        when(productService.findById(1L)).thenReturn(product);
        when(movementRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.record(new MovementRequest(1L, MovementType.OUT, 8, "Grosse vente"));

        assertTrue(product.isLowStock());
    }
}
