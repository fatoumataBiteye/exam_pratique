package sn.isep.edu.EXAM_PRATIQUE_ISEP.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.Role;

/**
 * Requête administrative de création d'utilisateur.
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Données de création d'un utilisateur par un administrateur")
public class UserCreateRequest {

    @Schema(description = "Nom de l'utilisateur (2 à 100 caractères après trim)",
            example = "Moussa Ndiaye", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Adresse email unique (au plus 254 caractères)",
            example = "moussa.ndiaye@exemple.sn", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(description = "Mot de passe (8 à 72 caractères Unicode)",
            example = "MotDePasseAdmin!2026", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Schema(description = "Rôle attribué au compte", example = "USER",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Role role;
}
