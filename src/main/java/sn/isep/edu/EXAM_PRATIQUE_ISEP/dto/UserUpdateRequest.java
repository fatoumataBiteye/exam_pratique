package sn.isep.edu.EXAM_PRATIQUE_ISEP.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.Role;

/**
 * Requête administrative de modification d'un utilisateur.
 * Si password est omis, le hachage existant est conservé ; s'il est fourni (y compris null), il est validé.
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Données de modification d'un utilisateur par un administrateur")
public class UserUpdateRequest {

    @Schema(description = "Nom de l'utilisateur (2 à 100 caractères après trim)",
            example = "Moussa Ndiaye", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Adresse email unique (au plus 254 caractères)",
            example = "moussa.ndiaye@exemple.sn", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(description = "Rôle du compte (USER ou ADMIN)", example = "ADMIN",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Role role;

    @Schema(description = "Nouveau mot de passe optionnel (8 à 72 caractères). S'il est omis, le mot de passe actuel est conservé.",
            example = "NouveauMotDePasse!2026", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String password;

    @JsonIgnore
    private boolean passwordPresent = false;

    @JsonSetter("password")
    public void setPassword(String password) {
        this.password = password;
        this.passwordPresent = true;
    }
}
