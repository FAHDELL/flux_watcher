package com.exiaTechnologies.indicateur.exception;

/**
 * Exception pour les erreurs de services externes
 * Utilisée pour les appels API externes, services tiers, etc.
 * Retourne un HTTP 502 Bad Gateway
 */
public class ExternalServiceException extends RuntimeException {

    private final String serviceName;

    /**
     * Constructeur avec message et nom du service
     */
    public ExternalServiceException(String serviceName, String message) {
        super(String.format("Erreur du service %s : %s", serviceName, message));
        this.serviceName = serviceName;
    }

    /**
     * Constructeur avec cause
     */
    public ExternalServiceException(String serviceName, String message, Throwable cause) {
        super(String.format("Erreur du service %s : %s", serviceName, message), cause);
        this.serviceName = serviceName;
    }

    public String getServiceName() {
        return serviceName;
    }
}