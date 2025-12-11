package com.exiaTechnologies.indicateur.exception;

/**
 * Exception générique pour les erreurs métier
 * Utilisée pour les règles métier non respectées
 * Retourne un HTTP 400
 */
public class BusinessException extends RuntimeException {

    /**
     * Constructeur avec message personnalisé
     */
    public BusinessException(String message) {
        super(message);
    }

    /**
     * Constructeur avec cause
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
