package com.exiaTechnologies.indicateur.exception;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Exception pour les plages de dates invalides
 * Retourne un HTTP 400
 */
public class InvalidDateRangeException extends IllegalArgumentException {

    /**
     * Constructeur avec message personnalisé
     */
    public InvalidDateRangeException(String message) {
        super(message);
    }

    /**
     * Constructeur pour dates LocalDateTime
     */
    public static InvalidDateRangeException fromDateTime(LocalDateTime start, LocalDateTime end) {
        return new InvalidDateRangeException(
                String.format("La date de début (%s) doit être antérieure à la date de fin (%s)", start, end)
        );
    }

    /**
     * Constructeur pour dates LocalDate
     */
    public static InvalidDateRangeException fromDate(LocalDate start, LocalDate end) {
        return new InvalidDateRangeException(
                String.format("La date de début (%s) doit être antérieure à la date de fin (%s)", start, end)
        );
    }
}
