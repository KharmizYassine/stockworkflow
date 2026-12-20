package com.stockflow.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderRequest(
        @NotNull(message = "Le fournisseur est obligatoire") Long supplierId,
        @NotNull(message = "Le produit est obligatoire") Long productId,
        @Min(value = 1, message = "La quantité doit être >= 1") int quantity) {
}
