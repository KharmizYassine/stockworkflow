package com.stockflow.service;

import com.stockflow.dto.MovementRequest;
import com.stockflow.exception.BusinessException;
import com.stockflow.model.MovementType;
import com.stockflow.model.Product;
import com.stockflow.model.StockMovement;
import com.stockflow.repository.ProductRepository;
import com.stockflow.repository.StockMovementRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockMovementService {

    private static final Logger log = LoggerFactory.getLogger(StockMovementService.class);

    private final StockMovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    public StockMovementService(StockMovementRepository movementRepository,
                                ProductRepository productRepository,
                                ProductService productService) {
        this.movementRepository = movementRepository;
        this.productRepository = productRepository;
        this.productService = productService;
    }

    public List<StockMovement> findAll(Long productId) {
        return productId == null
                ? movementRepository.findAllByOrderByCreatedAtDesc()
                : movementRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    /** Enregistre une entrée (IN) ou sortie (OUT) et met à jour le stock du produit. */
    @Transactional
    public StockMovement record(MovementRequest request) {
        Product product = productService.findById(request.productId());

        if (request.type() == MovementType.OUT) {
            if (request.quantity() > product.getQuantity()) {
                throw new BusinessException("Stock insuffisant : disponible = " + product.getQuantity()
                        + ", demandé = " + request.quantity());
            }
            product.setQuantity(product.getQuantity() - request.quantity());
        } else {
            product.setQuantity(product.getQuantity() + request.quantity());
        }
        productRepository.save(product);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setType(request.type());
        movement.setQuantity(request.quantity());
        movement.setReason(request.reason());
        StockMovement saved = movementRepository.save(movement);

        if (product.isLowStock()) {
            log.warn("ALERTE STOCK FAIBLE : produit '{}' (sku={}) quantité={} seuil={}",
                    product.getName(), product.getSku(), product.getQuantity(), product.getMinThreshold());
        }
        return saved;
    }
}
