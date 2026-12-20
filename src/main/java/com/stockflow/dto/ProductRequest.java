package com.stockflow.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Le SKU est obligatoire") String sku,
        @NotBlank(message = "Le nom est obligatoire") String name,
        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.0", message = "Le prix doit être positif") BigDecimal price,
        @Min(value = 0, message = "La quantité ne peut pas être négative") int quantity,
        @Min(value = 0, message = "Le seuil ne peut pas être négatif") int minThreshold,
        @NotNull(message = "Le fournisseur est obligatoire") Long supplierId) {
}
