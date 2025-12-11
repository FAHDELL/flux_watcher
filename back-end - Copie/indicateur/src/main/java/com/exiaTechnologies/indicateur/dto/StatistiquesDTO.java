package com.exiaTechnologies.indicateur.dto;

import lombok.*;

/**
 * DTO pour les statistiques simples (par projet, activité, flux, etc.)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatistiquesDTO {
    private String cle; // project, activite, nomFlux, etc.
    private Long nombreFichiers;
    private Long totalRecue;
    private Long totalEnvoyee;
}