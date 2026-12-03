package sn.isep.edu.EXAM_PRATIQUE_ISEP.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

/**
 * Format JSON unifié pour toutes les erreurs retournées par l'API et Spring Security.
 */
@Schema(description = "Réponse d'erreur JSON normalisée")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiErrorResponse(
        @Schema(description = "Code statut HTTP", example = "400")
        int status,
        @Schema(description = "Message d'erreur lisible", example = "Données invalides")
        String message,
        @Schema(description = "Détail des erreurs par champ, si applicable",
                example = "{\"price\": \"Le prix doit être strictement positif\"}")
        Map<String, String> errors,
        @Schema(description = "Horodatage UTC de l'erreur")
        Instant timestamp,
        @Schema(description = "Chemin de la requête", example = "/api/products")
        String path
) {
    public static ApiErrorResponse of(int status, String message, String path) {
        return new ApiErrorResponse(status, message, null, Instant.now(), path);
    }

    public static ApiErrorResponse of(int status, String message, Map<String, String> errors, String path) {
        return new ApiErrorResponse(status, message, errors, Instant.now(), path);
    }
}
