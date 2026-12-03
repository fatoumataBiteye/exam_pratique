package sn.isep.edu.EXAM_PRATIQUE_ISEP.service;

import org.springframework.stereotype.Component;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.exception.ValidationException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Normalise et valide de façon centralisée les données d'entrée des utilisateurs et des produits.
 */
@Component
public class InputValidator {

    private static final int NAME_MIN_LENGTH = 2;
    private static final int NAME_MAX_LENGTH = 100;
    private static final int EMAIL_MAX_LENGTH = 254;
    private static final int EMAIL_LOCAL_MAX_LENGTH = 64;
    private static final int EMAIL_DOMAIN_MAX_LENGTH = 253;
    private static final int EMAIL_LABEL_MAX_LENGTH = 63;
    private static final int PASSWORD_MIN_LENGTH = 8;
    private static final int PASSWORD_MAX_LENGTH = 72;
    private static final int DESCRIPTION_MAX_LENGTH = 1000;
    private static final int PRICE_MAX_SCALE = 2;

    private static final Pattern LOCAL_PART_PATTERN =
            Pattern.compile("^[a-z0-9.!#$%&'*+/=?^_`{|}~-]+$");
    private static final Pattern DOMAIN_LABEL_PATTERN =
            Pattern.compile("^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$");
    private static final Pattern TLD_PATTERN =
            Pattern.compile("^(?!\\d+$)[a-z0-9-]{2,63}$");

    public String normalizeName(String rawName) {
        return rawName == null ? null : rawName.trim();
    }

    public String normalizeEmail(String rawEmail) {
        return rawEmail == null ? null : rawEmail.trim().toLowerCase(Locale.ROOT);
    }

    public String validateAndNormalizeName(String rawName, Map<String, String> errors) {
        if (rawName == null) {
            errors.put("name", "Le nom est obligatoire");
            return null;
        }
        String trimmed = normalizeName(rawName);
        if (trimmed.isEmpty()) {
            errors.put("name", "Le nom ne peut pas être vide ou composé uniquement d'espaces");
            return null;
        }
        int length = trimmed.codePointCount(0, trimmed.length());
        if (length < NAME_MIN_LENGTH || length > NAME_MAX_LENGTH) {
            errors.put("name", "Le nom doit contenir entre 2 et 100 caractères après suppression des espaces périphériques");
            return null;
        }
        return trimmed;
    }

    public String validateAndNormalizeEmail(String rawEmail, Map<String, String> errors) {
        if (rawEmail == null) {
            errors.put("email", "L'email est obligatoire");
            return null;
        }
        String normalized = normalizeEmail(rawEmail);
        if (normalized.isEmpty()) {
            errors.put("email", "L'email est obligatoire");
            return null;
        }
        if (normalized.length() > EMAIL_MAX_LENGTH) {
            errors.put("email", "L'email ne doit pas dépasser 254 caractères");
            return null;
        }
        if (!isValidEmailFormat(normalized)) {
            errors.put("email", "Format d'email invalide");
            return null;
        }
        return normalized;
    }

    public void validatePassword(String rawPassword, boolean required, boolean provided, Map<String, String> errors) {
        if (!provided) {
            return;
        }
        if (rawPassword == null) {
            errors.put("password", required
                    ? "Le mot de passe est obligatoire"
                    : "Le mot de passe ne peut pas être null s'il est fourni");
            return;
        }
        int length = rawPassword.codePointCount(0, rawPassword.length());
        if (length < PASSWORD_MIN_LENGTH) {
            errors.put("password", "Le mot de passe doit contenir au moins 8 caractères");
        } else if (length > PASSWORD_MAX_LENGTH) {
            errors.put("password", "Le mot de passe ne doit pas dépasser 72 caractères");
        }
    }

    public String validateDescription(String rawDescription, Map<String, String> errors) {
        if (rawDescription != null && rawDescription.codePointCount(0, rawDescription.length()) > DESCRIPTION_MAX_LENGTH) {
            errors.put("description", "La description ne doit pas dépasser 1 000 caractères");
            return null;
        }
        return rawDescription;
    }

    public BigDecimal validatePrice(BigDecimal price, Map<String, String> errors) {
        if (price == null) {
            errors.put("price", "Le prix est obligatoire");
            return null;
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            errors.put("price", "Le prix doit être strictement positif");
            return null;
        }
        if (price.scale() > PRICE_MAX_SCALE) {
            errors.put("price", "Le prix doit comporter au plus deux chiffres après la virgule");
            return null;
        }
        return price;
    }

    public void throwIfHasErrors(Map<String, String> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationException("Données invalides", errors);
        }
    }

    public Map<String, String> newErrorMap() {
        return new LinkedHashMap<>();
    }

    private boolean isValidEmailFormat(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex <= 0 || atIndex != email.lastIndexOf('@')) {
            return false;
        }
        String localPart = email.substring(0, atIndex);
        String domainPart = email.substring(atIndex + 1);

        if (localPart.length() > EMAIL_LOCAL_MAX_LENGTH || domainPart.length() > EMAIL_DOMAIN_MAX_LENGTH) {
            return false;
        }
        if (localPart.startsWith(".") || localPart.endsWith(".") || localPart.contains("..")) {
            return false;
        }
        if (!LOCAL_PART_PATTERN.matcher(localPart).matches()) {
            return false;
        }

        String[] labels = domainPart.split("\\.", -1);
        if (labels.length < 2) {
            return false;
        }
        for (int i = 0; i < labels.length; i++) {
            String label = labels[i];
            if (label.isEmpty() || label.length() > EMAIL_LABEL_MAX_LENGTH) {
                return false;
            }
            if (!DOMAIN_LABEL_PATTERN.matcher(label).matches()) {
                return false;
            }
            if (i == labels.length - 1 && !TLD_PATTERN.matcher(label).matches()) {
                return false;
            }
        }
        return true;
    }
}
