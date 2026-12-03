package sn.isep.edu.EXAM_PRATIQUE_ISEP.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Requête de création ou modification d'un produit.
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Données d'entrée pour créer ou modifier un produit")
public class ProductRequest {

    @Schema(description = "Nom du produit (2 à 100 caractères après trim)",
            example = "Clavier mécanique", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Description facultative du produit (au plus 1000 caractères)",
            example = "Clavier AZERTY rétroéclairé avec switches tactiles",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String description;

    @Schema(description = "Prix strictement positif avec point décimal et au plus 2 décimales",
            example = "49.99", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal price;
}
