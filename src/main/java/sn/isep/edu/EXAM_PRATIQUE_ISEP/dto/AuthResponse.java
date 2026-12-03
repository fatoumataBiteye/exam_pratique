package sn.isep.edu.EXAM_PRATIQUE_ISEP.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Réponse retournée après une authentification réussie.
 */
@Schema(description = "Jeton JWT retourné après authentification")
public record AuthResponse(
        @Schema(description = "Jeton d'accès JWT signé en HS256",
                example = "eyJhbGciOiJIUzI1NiJ9.exemple.signature")
        String accessToken,
        @Schema(description = "Type de jeton HTTP", example = "Bearer")
        String tokenType,
        @Schema(description = "Durée de validité en secondes", example = "900")
        long expiresIn
) {
}
