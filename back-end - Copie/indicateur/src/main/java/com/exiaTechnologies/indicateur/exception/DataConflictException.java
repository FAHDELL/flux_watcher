package com.exiaTechnologies.indicateur.exception;

/**
 * Exception levée en cas de conflit de données
 * Utilisée pour les doublons, contraintes d'unicité, etc.
 * Retourne un HTTP 409 Conflict
 */
public class DataConflictException extends RuntimeException {

    /**
     * Constructeur avec message personnalisé
     */
    public DataConflictException(String message) {
        super(message);
    }

    /**
     * Constructeur avec cause
     */
    public DataConflictException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructeur pour doublons
     */
    public static DataConflictException duplicate(String resourceName, String fieldName, Object fieldValue) {
        return new DataConflictException(
                String.format("%s existe déjà avec %s : '%s'", resourceName, fieldName, fieldValue)
        );
    }
}