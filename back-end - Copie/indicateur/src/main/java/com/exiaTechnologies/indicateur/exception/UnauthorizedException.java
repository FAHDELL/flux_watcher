package com.exiaTechnologies.indicateur.exception;

/**
 * Exception pour les erreurs d'authentification
 * Retourne un HTTP 401
 */
public class UnauthorizedException extends RuntimeException {

    /**
     * Constructeur avec message personnalisé
     */
    public UnauthorizedException(String message) {
        super(message);
    }

    /**
     * Constructeur par défaut
     */
    public UnauthorizedException() {
        super("Authentification requise pour accéder à cette ressource");
    }

    /**
     * Constructeur avec cause
     */
    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}