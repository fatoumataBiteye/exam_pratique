package sn.isep.edu.EXAM_PRATIQUE_ISEP.exception;

/**
 * Exception HTTP 400 générique pour requête invalide.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
