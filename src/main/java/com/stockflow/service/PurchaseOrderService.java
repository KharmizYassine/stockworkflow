package com.stockflow.service;

import com.stockflow.dto.MovementRequest;
import com.stockflow.dto.OrderRequest;
import com.stockflow.exception.BusinessException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.model.*;
import com.stockflow.repository.PurchaseOrderRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository repository;
    private final SupplierService supplierService;
    private final ProductService productService;
    private final StockMovementService movementService;

    public PurchaseOrderService(PurchaseOrderRepository repository,
                                SupplierService supplierService,
                                ProductService productService,
                                StockMovementService movementService) {
        this.repository = repository;
        this.supplierService = supplierService;
        this.productService = productService;
        this.movementService = movementService;
    }

    public List<PurchaseOrder> findAll(OrderStatus status) {
        return status == null ? repository.findAll() : repository.findByStatus(status);
    }

    public PurchaseOrder findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable : " + id));
    }

    public PurchaseOrder create(OrderRequest request) {
        Supplier supplier = supplierService.findById(request.supplierId());
        Product product = productService.findById(request.productId());
        if (!product.getSupplier().getId().equals(supplier.getId())) {
            throw new BusinessException("Ce produit n'est pas fourni par ce fournisseur");
        }
        PurchaseOrder order = new PurchaseOrder();
        order.setSupplier(supplier);
        order.setProduct(product);
        order.setQuantity(request.quantity());
        return repository.save(order);
    }

    /** Réception : la commande passe à RECEIVED et le stock du produit augmente (mouvement IN). */
    @Transactional
    public PurchaseOrder receive(Long id) {
        PurchaseOrder order = findById(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException("Seule une commande PENDING peut être reçue (statut actuel : "
                    + order.getStatus() + ")");
        }
        movementService.record(new MovementRequest(order.getProduct().getId(), MovementType.IN,
                order.getQuantity(), "Réception commande #" + id));
        order.setStatus(OrderStatus.RECEIVED);
        order.setReceivedAt(LocalDateTime.now());
        return repository.save(order);
    }

    public PurchaseOrder cancel(Long id) {
        PurchaseOrder order = findById(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException("Seule une commande PENDING peut être annulée (statut actuel : "
                    + order.getStatus() + ")");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return repository.save(order);
    }
}
