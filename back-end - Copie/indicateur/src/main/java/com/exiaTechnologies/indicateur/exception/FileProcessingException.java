package com.exiaTechnologies.indicateur.exception;

/**
 * Exception levée lors d'erreurs de traitement de fichiers
 * Utilisée pour les erreurs de scan, lecture, parsing, etc.
 * Retourne un HTTP 500
 */
public class FileProcessingException extends RuntimeException {

    /**
     * Constructeur avec message personnalisé
     */
    public FileProcessingException(String message) {
        super(message);
    }

    /**
     * Constructeur avec cause
     */
    public FileProcessingException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructeur spécifique pour les erreurs de scan
     */
    public static FileProcessingException scanError(String path, Throwable cause) {
        return new FileProcessingException(
                String.format("Erreur lors du scan du répertoire : %s", path),
                cause
        );
    }

    /**
     * Constructeur spécifique pour les erreurs de lecture
     */
    public static FileProcessingException readError(String filename, Throwable cause) {
        return new FileProcessingException(
                String.format("Erreur lors de la lecture du fichier : %s", filename),
                cause
        );
    }
}