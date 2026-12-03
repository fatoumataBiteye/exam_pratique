package sn.isep.edu.EXAM_PRATIQUE_ISEP.exception;

/**
 * Exception HTTP 404 lorsqu'une ressource demandée est introuvable.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
