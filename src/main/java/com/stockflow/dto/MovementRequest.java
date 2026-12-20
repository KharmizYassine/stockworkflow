package com.stockflow.dto;

import com.stockflow.model.MovementType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MovementRequest(
        @NotNull(message = "Le produit est obligatoire") Long productId,
        @NotNull(message = "Le type (IN ou OUT) est obligatoire") MovementType type,
        @Min(value = 1, message = "La quantité doit être >= 1") int quantity,
        String reason) {
}
