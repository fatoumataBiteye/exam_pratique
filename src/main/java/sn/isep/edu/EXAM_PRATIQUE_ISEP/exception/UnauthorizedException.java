package sn.isep.edu.EXAM_PRATIQUE_ISEP.exception;

/**
 * Exception HTTP 401 pour échec d'authentification.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
