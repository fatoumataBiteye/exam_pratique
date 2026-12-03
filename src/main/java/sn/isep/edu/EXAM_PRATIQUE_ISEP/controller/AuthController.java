package sn.isep.edu.EXAM_PRATIQUE_ISEP.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.ApiErrorResponse;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.AuthResponse;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.LoginRequest;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.RegisterRequest;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.UserResponse;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.service.AuthService;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.service.UserService;

import java.net.URI;

/**
 * Contrôleur public pour l'inscription et l'authentification par JWT.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Opérations publiques d'inscription et de connexion")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(
            summary = "Inscrire un compte USER",
            description = "Crée un compte avec le rôle USER attribué côté serveur. La présence du champ role est refusée en 400."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Compte créé",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides ou champ role fourni",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email déjà utilisé",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        UserResponse created = userService.registerPublic(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/users/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/login")
    @Operation(
            summary = "Authentifier et émettre un JWT",
            description = "Vérifie l'email normalisé et le mot de passe, puis retourne un jeton Bearer JWT signé HS256."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentification réussie",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "400", description = "Requête mal formée ou champs manquants",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Identifiants invalides",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
