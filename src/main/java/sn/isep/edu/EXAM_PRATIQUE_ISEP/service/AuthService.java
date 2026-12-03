package sn.isep.edu.EXAM_PRATIQUE_ISEP.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.AuthResponse;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.LoginRequest;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.User;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.exception.UnauthorizedException;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.repository.UserRepository;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.security.JwtService;

import java.util.Map;

/**
 * Service d'authentification vérifiant les identifiants et délivrant un jeton JWT.
 */
@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Identifiants invalides";

    private final UserRepository userRepository;
    private final InputValidator inputValidator;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            InputValidator inputValidator,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.inputValidator = inputValidator;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Map<String, String> errors = inputValidator.newErrorMap();
        String normalizedEmail = inputValidator.validateAndNormalizeEmail(request.getEmail(), errors);
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            errors.put("password", "Le mot de passe est obligatoire");
        }
        inputValidator.throwIfHasErrors(errors);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException(INVALID_CREDENTIALS_MESSAGE));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException(INVALID_CREDENTIALS_MESSAGE);
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.getTtlSeconds());
    }
}
