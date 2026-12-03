package sn.isep.edu.EXAM_PRATIQUE_ISEP.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.RegisterRequest;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.UserCreateRequest;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.UserResponse;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.UserUpdateRequest;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.Role;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.User;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.exception.ConflictException;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.exception.ResourceNotFoundException;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.repository.UserRepository;

import java.util.List;
import java.util.Map;

/**
 * Service métier pour l'inscription et la gestion administrative des comptes utilisateurs.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final InputValidator inputValidator;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            InputValidator inputValidator,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.inputValidator = inputValidator;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse registerPublic(RegisterRequest request) {
        Map<String, String> errors = inputValidator.newErrorMap();
        if (request.isRoleProvided()) {
            errors.put("role", "Le rôle ne doit pas être fourni lors de l'inscription publique");
        }
        String normalizedName = inputValidator.validateAndNormalizeName(request.getName(), errors);
        String normalizedEmail = inputValidator.validateAndNormalizeEmail(request.getEmail(), errors);
        inputValidator.validatePassword(request.getPassword(), true, true, errors);
        inputValidator.throwIfHasErrors(errors);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("Un compte utilise déjà cet email");
        }

        User user = new User(
                normalizedName,
                normalizedEmail,
                passwordEncoder.encode(request.getPassword()),
                Role.USER
        );
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse createByAdmin(UserCreateRequest request) {
        Map<String, String> errors = inputValidator.newErrorMap();
        String normalizedName = inputValidator.validateAndNormalizeName(request.getName(), errors);
        String normalizedEmail = inputValidator.validateAndNormalizeEmail(request.getEmail(), errors);
        inputValidator.validatePassword(request.getPassword(), true, true, errors);
        if (request.getRole() == null) {
            errors.put("role", "Le rôle est obligatoire (USER ou ADMIN)");
        }
        inputValidator.throwIfHasErrors(errors);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("Un compte utilise déjà cet email");
        }

        User user = new User(
                normalizedName,
                normalizedEmail,
                passwordEncoder.encode(request.getPassword()),
                request.getRole()
        );
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse createBootstrapAdmin(String rawName, String rawEmail, String rawPassword) {
        Map<String, String> errors = inputValidator.newErrorMap();
        String normalizedName = inputValidator.validateAndNormalizeName(rawName, errors);
        String normalizedEmail = inputValidator.validateAndNormalizeEmail(rawEmail, errors);
        inputValidator.validatePassword(rawPassword, true, true, errors);
        inputValidator.throwIfHasErrors(errors);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException(
                    "Initialisation bootstrap refusée : l'email choisi est déjà attribué à un compte existant.");
        }

        User admin = new User(
                normalizedName,
                normalizedEmail,
                passwordEncoder.encode(rawPassword),
                Role.ADMIN
        );
        return UserResponse.from(userRepository.save(admin));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listAll() {
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));

        Map<String, String> errors = inputValidator.newErrorMap();
        String normalizedName = inputValidator.validateAndNormalizeName(request.getName(), errors);
        String normalizedEmail = inputValidator.validateAndNormalizeEmail(request.getEmail(), errors);
        if (request.getRole() == null) {
            errors.put("role", "Le rôle est obligatoire (USER ou ADMIN)");
        }
        inputValidator.validatePassword(request.getPassword(), false, request.isPasswordPresent(), errors);
        inputValidator.throwIfHasErrors(errors);

        if (userRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
            throw new ConflictException("Un autre compte utilise déjà cet email");
        }

        existing.setName(normalizedName);
        existing.setEmail(normalizedEmail);
        existing.setRole(request.getRole());
        if (request.isPasswordPresent()) {
            existing.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        return UserResponse.from(userRepository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        userRepository.delete(existing);
    }
}
