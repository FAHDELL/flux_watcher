package com.exiaTechnologies.indicateur.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "INDICATEUR",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"nomFlux", "nomFichier", "project", "activite", "typeTraitement", "date_seule"}
        )
)
@AllArgsConstructor @NoArgsConstructor @Getter @Setter @Builder
public class FichierTraitement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
    @Column(name = "date_seule")
    private LocalDate dateSeule;
    private String statut;
}
