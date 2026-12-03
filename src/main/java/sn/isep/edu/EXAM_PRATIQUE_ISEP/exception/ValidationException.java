package sn.isep.edu.EXAM_PRATIQUE_ISEP.exception;

import lombok.Getter;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Exception levée lorsque les données d'entrée ne respectent pas les règles de validation.
 */
@Getter
public class ValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public ValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
    }

    public ValidationException(String field, String fieldMessage) {
        super("Données invalides");
        Map<String, String> map = new LinkedHashMap<>();
        map.put(field, fieldMessage);
        this.errors = Collections.unmodifiableMap(map);
    }
}
