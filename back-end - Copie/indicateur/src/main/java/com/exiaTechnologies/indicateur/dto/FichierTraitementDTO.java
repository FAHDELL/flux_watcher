package com.exiaTechnologies.indicateur.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO pour le transfert de données entre les couches
 * Évite d'exposer directement les entités JPA
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FichierTraitementDTO {

    private Long id;
    private String project;
    private String activite;
    private String typeTraitement;
    private String typeFlux;
    private String nomFlux;
    private String nomFichier;
    private String heureReception;
    private String heureIntegration;
    private String heureFinTraitement;
    private Integer qteRecue;
    private Integer qteEnvoyee;
    private LocalDateTime dateTraitement;
    private LocalDate dateSeule;
    private String statut;
}
