package sn.isep.edu.EXAM_PRATIQUE_ISEP.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Requête d'authentification par email et mot de passe.
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Identifiants de connexion")
public class LoginRequest {

    @Schema(description = "Adresse email du compte", example = "awa.diop@exemple.sn",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(description = "Mot de passe du compte", example = "SecretPass!2026",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}
