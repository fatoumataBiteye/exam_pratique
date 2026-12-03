package sn.isep.edu.EXAM_PRATIQUE_ISEP.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.Product;

import java.math.BigDecimal;

/**
 * Représentation d'un produit retournée par l'API.
 */
@Schema(description = "Représentation d'un produit")
public record ProductResponse(
        @Schema(description = "Identifiant généré", example = "1")
        Long id,
        @Schema(description = "Nom normalisé du produit", example = "Clavier mécanique")
        String name,
        @Schema(description = "Description facultative", example = "Clavier AZERTY rétroéclairé")
        String description,
        @Schema(description = "Prix du produit", example = "49.99")
        BigDecimal price
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice()
        );
    }
}
