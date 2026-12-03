package sn.isep.edu.EXAM_PRATIQUE_ISEP.exception;

/**
 * Exception HTTP 409 lors d'un conflit d'unicité métier (ex: email déjà utilisé).
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
