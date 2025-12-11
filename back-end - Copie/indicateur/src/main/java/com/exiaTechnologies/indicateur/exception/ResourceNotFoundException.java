package com.exiaTechnologies.indicateur.exception;

/**
 * Exception levée quand une ressource n'est pas trouvée
 * Utilisée pour retourner un HTTP 404
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructeur avec message personnalisé
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructeur avec formatage automatique
     * @param resourceName Nom de la ressource (ex: "FichierTraitement")
     * @param fieldName Nom du champ de recherche (ex: "nomFichier")
     * @param fieldValue Valeur recherchée (ex: "test.txt")
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s non trouvé(e) avec %s : '%s'", resourceName, fieldName, fieldValue));
    }

    /**
     * Constructeur avec cause
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}