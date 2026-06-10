package com.exiaTechnologies.indicateur.mapper;

import com.exiaTechnologies.indicateur.dto.FichierTraitementDTO;
import com.exiaTechnologies.indicateur.entities.FichierTraitement;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper pour convertir entre Entity et DTO
 * Utilisé pour isoler la couche de persistance de la couche de présentation
 */
@Component
public class FichierTraitementMapper {

    /**
     * Convertit une entité en DTO
     * @param entity L'entité JPA à convertir
     * @return Le DTO correspondant ou null si l'entité est null
     */
    public FichierTraitementDTO toDTO(FichierTraitement entity) {
        if (entity == null) {
            return null;
        }

        return FichierTraitementDTO.builder()
                .id(entity.getId())
                .project(entity.getProject())
                .activite(entity.getActivite())
                .typeTraitement(entity.getTypeTraitement())
                .typeFlux(entity.getTypeFlux())
                .nomFlux(entity.getNomFlux())
                .nomFichier(entity.getNomFichier())
                .heureReception(entity.getHeureReception())
                .heureIntegration(entity.getHeureIntegration())
                .heureFinTraitement(entity.getHeureFinTraitement())
                .qteRecue(entity.getQteRecue())
                .qteEnvoyee(entity.getQteEnvoyee())
                .dateTraitement(entity.getDateTraitement())
                .dateSeule(entity.getDateSeule())
                .statut(entity.getStatut())
                .build();
    }

    /**
     * Convertit un DTO en entité
     * @param dto Le DTO à convertir
     * @return L'entité JPA correspondante ou null si le DTO est null
     */
    public FichierTraitement toEntity(FichierTraitementDTO dto) {
        if (dto == null) {
            return null;
        }

        return FichierTraitement.builder()
                .id(dto.getId())
                .project(dto.getProject())
                .activite(dto.getActivite())
                .typeTraitement(dto.getTypeTraitement())
                .typeFlux(dto.getTypeFlux())
                .nomFlux(dto.getNomFlux())
                .nomFichier(dto.getNomFichier())
                .heureReception(dto.getHeureReception())
                .heureIntegration(dto.getHeureIntegration())
                .heureFinTraitement(dto.getHeureFinTraitement())
                .qteRecue(dto.getQteRecue())
                .qteEnvoyee(dto.getQteEnvoyee())
                .dateTraitement(dto.getDateTraitement())
                .dateSeule(dto.getDateSeule())
                .statut(dto.getStatut())
                .build();
    }

    /**
     * Convertit une liste d'entités en liste de DTOs
     * @param entities La liste d'entités à convertir
     * @return La liste de DTOs correspondante ou null si la liste est null
     */
    public List<FichierTraitementDTO> toDTOList(List<FichierTraitement> entities) {
        if (entities == null) {
            return null;
        }

        return entities.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une liste de DTOs en liste d'entités
     * @param dtos La liste de DTOs à convertir
     * @return La liste d'entités correspondante ou null si la liste est null
     */
    public List<FichierTraitement> toEntityList(List<FichierTraitementDTO> dtos) {
        if (dtos == null) {
            return null;
        }

        return dtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}