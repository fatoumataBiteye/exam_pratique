package sn.isep.edu.EXAM_PRATIQUE_ISEP.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.Role;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.User;

/**
 * Représentation publique d'un utilisateur sans mot de passe ni hachage.
 */
@Schema(description = "Représentation d'un utilisateur (sans mot de passe ni hachage)")
public record UserResponse(
        @Schema(description = "Identifiant généré", example = "1")
        Long id,
        @Schema(description = "Nom normalisé", example = "Awa Diop")
        String name,
        @Schema(description = "Email normalisé en minuscules", example = "awa.diop@exemple.sn")
        String email,
        @Schema(description = "Rôle du compte", example = "USER")
        Role role
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
