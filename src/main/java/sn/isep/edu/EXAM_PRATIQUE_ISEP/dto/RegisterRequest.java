package sn.isep.edu.EXAM_PRATIQUE_ISEP.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Requête d'inscription publique d'un utilisateur (le rôle USER est attribué côté serveur).
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Données d'inscription d'un nouvel utilisateur")
public class RegisterRequest {

    @Schema(description = "Nom de l'utilisateur (2 à 100 caractères après suppression des espaces périphériques)",
            example = "Awa Diop", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Adresse email unique (au plus 254 caractères)",
            example = "awa.diop@exemple.sn", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(description = "Mot de passe en clair à l'entrée (8 à 72 caractères Unicode)",
            example = "SecretPass!2026", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @JsonIgnore
    private boolean roleProvided = false;

    @Hidden
    @JsonAnySetter
    public void handleUnknownProperty(String key, Object value) {
        if ("role".equals(key)) {
            this.roleProvided = true;
        }
    }
}
