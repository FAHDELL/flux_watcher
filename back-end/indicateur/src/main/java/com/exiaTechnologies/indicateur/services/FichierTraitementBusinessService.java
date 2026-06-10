package com.exiaTechnologies.indicateur.services;

import com.exiaTechnologies.indicateur.dto.FichierTraitementDTO;
import com.exiaTechnologies.indicateur.dto.StatistiquesDTO;
import com.exiaTechnologies.indicateur.entities.FichierTraitement;
import com.exiaTechnologies.indicateur.exception.InvalidDateRangeException;
import com.exiaTechnologies.indicateur.exception.ResourceNotFoundException;
import com.exiaTechnologies.indicateur.mapper.FichierTraitementMapper;
import com.exiaTechnologies.indicateur.repository.FichierTraitementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service métier ADAPTÉ avec la nouvelle gestion d'erreurs
 * Version améliorée de FichierTraitementBusinessService
 */
@Service
@Transactional
public class FichierTraitementBusinessService {

    private static final Logger logger = LoggerFactory.getLogger(FichierTraitementBusinessService.class);

    private final FichierTraitementRepository repository;
    private final FichierTraitementMapper mapper;

    @Autowired
    public FichierTraitementBusinessService(FichierTraitementRepository repository,
                                            FichierTraitementMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    // ==================== EXEMPLE : MÉTHODE AVEC GESTION D'ERREUR ====================

    /**
     * Rechercher par nom de fichier - VERSION ADAPTÉE
     * Lève ResourceNotFoundException si non trouvé
     */
    @Transactional(readOnly = true)
    public FichierTraitementDTO findByNomFichierOrThrow(String nomFichier) {
        validerParametreNonVide(nomFichier, "Le nom du fichier");

        return repository.findByNomFichierIgnoreCase(nomFichier)
                .map(mapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "FichierTraitement", "nomFichier", nomFichier
                ));
    }

    /**
     * Rechercher par ID - NOUVELLE MÉTHODE
     */
    @Transactional(readOnly = true)
    public FichierTraitementDTO findById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("L'identifiant doit être un nombre positif");
        }

        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "FichierTraitement", "id", id
                ));
    }

    /**
     * Rechercher le dernier fichier par projet - VERSION ADAPTÉE
     */
    @Transactional(readOnly = true)
    public FichierTraitementDTO findLatestFileByProjectOrThrow(String project) {
        validerParametreNonVide(project, "Le projet");

        return repository.findLatestFileByProject(project)
                .map(mapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Aucun fichier trouvé pour le projet '%s'", project)
                ));
    }

    /**
     * Rechercher le dernier fichier par flux - VERSION ADAPTÉE
     */
    @Transactional(readOnly = true)
    public FichierTraitementDTO findLatestFileByFluxOrThrow(String nomFlux) {
        validerParametreNonVide(nomFlux, "Le nom du flux");

        return repository.findLatestFileByFlux(nomFlux)
                .map(mapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Aucun fichier trouvé pour le flux '%s'", nomFlux)
                ));
    }

    // ==================== RECHERCHE PAR DATE - VERSION ADAPTÉE ====================

    /**
     * Recherche par plage de dates - AVEC VALIDATION AMÉLIORÉE
     */
    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByDateTraitementBetween(LocalDateTime dateDebut, LocalDateTime dateFin) {
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates de début et de fin ne peuvent pas être nulles");
        }

        if (dateDebut.isAfter(dateFin)) {
            throw InvalidDateRangeException.fromDateTime(dateDebut, dateFin);
        }

        List<FichierTraitement> entities = repository.findByDateTraitementBetween(dateDebut, dateFin);
        return mapper.toDTOList(entities);
    }

    /**
     * Recherche par date - AVEC VALIDATION AMÉLIORÉE
     */
    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("La date ne peut pas être nulle");
        }

        // Validation optionnelle : date dans le futur
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La date ne peut pas être dans le futur");
        }

        List<FichierTraitement> entities = repository.findByDate(date);
        return mapper.toDTOList(entities);
    }

    // ==================== MÉTHODES INCHANGÉES (Gardez votre code existant) ====================

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> getAllIndicateurs() {
        logger.debug("Récupération de tous les indicateurs");
        List<FichierTraitement> entities = repository.findAll();
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByNomFlux(String nomFlux) {
        validerParametreNonVide(nomFlux, "Le nom du flux");
        logger.debug("Recherche par flux: {}", nomFlux);
        List<FichierTraitement> entities = repository.findByNomFluxIgnoreCase(nomFlux);
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByActivite(String activite) {
        validerParametreNonVide(activite, "L'activité");
        logger.debug("Recherche par activité: {}", activite);
        List<FichierTraitement> entities = repository.findByActiviteIgnoreCase(activite);
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByTypeTraitement(String typeTraitement) {
        validerParametreNonVide(typeTraitement, "Le type de traitement");
        List<FichierTraitement> entities = repository.findByTypeTraitementIgnoreCase(typeTraitement);
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByProject(String project) {
        validerParametreNonVide(project, "Le projet");
        List<FichierTraitement> entities = repository.findByProjectIgnoreCase(project);
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByStatut(String statut) {
        validerParametreNonVide(statut, "Le statut");
        List<FichierTraitement> entities = repository.findByStatutIgnoreCase(statut);
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public Optional<FichierTraitementDTO> findByNomFichier(String nomFichier) {
        validerParametreNonVide(nomFichier, "Le nom du fichier");
        return repository.findByNomFichierIgnoreCase(nomFichier)
                .map(mapper::toDTO);
    }

    // ==================== RECHERCHES COMPOSÉES ====================

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByProjectAndActivite(String project, String activite) {
        validerParametreNonVide(project, "Le projet");
        validerParametreNonVide(activite, "L'activité");
        List<FichierTraitement> entities = repository.findByProjectAndActivite(project, activite);
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByProjectAndTypeTraitement(String project, String typeTraitement) {
        validerParametreNonVide(project, "Le projet");
        validerParametreNonVide(typeTraitement, "Le type de traitement");
        List<FichierTraitement> entities = repository.findByProjectAndTypeTraitement(project, typeTraitement);
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByActiviteAndTypeTraitement(String activite, String typeTraitement) {
        validerParametreNonVide(activite, "L'activité");
        validerParametreNonVide(typeTraitement, "Le type de traitement");
        List<FichierTraitement> entities = repository.findByActiviteAndTypeTraitement(activite, typeTraitement);
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByProjectAndActiviteAndNomFlux(String project, String activite, String nomFlux) {
        validerParametreNonVide(project, "Le projet");
        validerParametreNonVide(activite, "L'activité");
        validerParametreNonVide(nomFlux, "Le nom du flux");
        List<FichierTraitement> entities = repository.findByProjectAndActiviteAndNomFlux(project, activite, nomFlux);
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByProjectAndStatut(String project, String statut) {
        validerParametreNonVide(project, "Le projet");
        validerParametreNonVide(statut, "Le statut");
        List<FichierTraitement> entities = repository.findByProjectAndStatut(project, statut);
        return mapper.toDTOList(entities);
    }

    // ==================== RECHERCHES PAR DATE ====================

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findTodayFiles() {
        logger.debug("Récupération des fichiers du jour");
        List<FichierTraitement> entities = repository.findTodayFiles();
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findByProjectAndDate(String project, LocalDate date) {
        validerParametreNonVide(project, "Le projet");
        if (date == null) {
            throw new IllegalArgumentException("La date ne peut pas être nulle");
        }
        List<FichierTraitement> entities = repository.findByProjectAndDate(project, date);
        return mapper.toDTOList(entities);
    }

    // ==================== RECHERCHES AVEC PAGINATION ====================

    @Transactional(readOnly = true)
    public Page<FichierTraitementDTO> findAllPageable(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Le pageable ne peut pas être null");
        }
        Page<FichierTraitement> entities = repository.findAll(pageable);
        return entities.map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<FichierTraitementDTO> findByProjectPageable(String project, Pageable pageable) {
        validerParametreNonVide(project, "Le projet");
        if (pageable == null) {
            throw new IllegalArgumentException("Le pageable ne peut pas être null");
        }
        Page<FichierTraitement> entities = repository.findByProject(project, pageable);
        return entities.map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<FichierTraitementDTO> findByActivitePageable(String activite, Pageable pageable) {
        validerParametreNonVide(activite, "L'activité");
        if (pageable == null) {
            throw new IllegalArgumentException("Le pageable ne peut pas être null");
        }
        Page<FichierTraitement> entities = repository.findByActivite(activite, pageable);
        return entities.map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<FichierTraitementDTO> findTodayFilesPageable(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Le pageable ne peut pas être null");
        }
        Page<FichierTraitement> entities = repository.findTodayFilesPageable(pageable);
        return entities.map(mapper::toDTO);
    }

    // ==================== REQUÊTES PERSONNALISÉES ====================

    @Transactional(readOnly = true)
    public boolean existsByProjectAndNomFichier(String project, String nomFichier) {
        validerParametreNonVide(project, "Le projet");
        validerParametreNonVide(nomFichier, "Le nom du fichier");
        return repository.existsByProjectAndNomFichier(project, nomFichier);
    }

    @Transactional(readOnly = true)
    public long countByProject(String project) {
        validerParametreNonVide(project, "Le projet");
        return repository.countByProject(project);
    }

    @Transactional(readOnly = true)
    public long countByActivite(String activite) {
        validerParametreNonVide(activite, "L'activité");
        return repository.countByActivite(activite);
    }

    @Transactional(readOnly = true)
    public long countByStatut(String statut) {
        validerParametreNonVide(statut, "Le statut");
        return repository.countByStatut(statut);
    }

    @Transactional(readOnly = true)
    public long sumQteRecueByProject(String project) {
        validerParametreNonVide(project, "Le projet");
        return repository.sumQteRecueByProject(project);
    }

    @Transactional(readOnly = true)
    public long sumQteEnvoyeeByProject(String project) {
        validerParametreNonVide(project, "Le projet");
        return repository.sumQteEnvoyeeByProject(project);
    }

    @Transactional(readOnly = true)
    public long sumQteRecueByActivite(String activite) {
        validerParametreNonVide(activite, "L'activité");
        return repository.sumQteRecueByActivite(activite);
    }

    @Transactional(readOnly = true)
    public Optional<FichierTraitementDTO> findLatestFile() {
        return repository.findLatestFile()
                .map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Optional<FichierTraitementDTO> findLatestFileByProject(String project) {
        validerParametreNonVide(project, "Le projet");
        return repository.findLatestFileByProject(project)
                .map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Optional<FichierTraitementDTO> findLatestFileByFlux(String nomFlux) {
        validerParametreNonVide(nomFlux, "Le nom du flux");
        return repository.findLatestFileByFlux(nomFlux)
                .map(mapper::toDTO);
    }

    // ==================== STATISTIQUES ====================

    @Transactional(readOnly = true)
    public List<StatistiquesDTO> getStatsByProjectToday() {
        List<Object[]> results = repository.getStatsByProjectToday();
        return convertToStatistiques(results);
    }

    @Transactional(readOnly = true)
    public List<StatistiquesDTO> getStatsByActiviteToday() {
        List<Object[]> results = repository.getStatsByActiviteToday();
        return convertToStatistiques(results);
    }

    @Transactional(readOnly = true)
    public List<StatistiquesDTO> getStatsByFluxToday() {
        List<Object[]> results = repository.getStatsByFluxToday();
        return convertToStatistiques(results);
    }

    @Transactional(readOnly = true)
    public List<StatistiquesDTO> getStatsByTypeTraitementToday() {
        List<Object[]> results = repository.getStatsByTypeTraitementToday();
        return convertToStatistiques(results);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getGlobalStatsToday() {
        List<Object[]> results = repository.getGlobalStatsToday();
        if (results.isEmpty()) {
            return new HashMap<>();
        }
        Object[] data = results.get(0);
        return Map.of(
                "nombreFichiers", data[0],
                "totalRecue", data[1],
                "totalEnvoyee", data[2],
                "nombreFlux", data[3],
                "nombreActivites", data[4]
        );
    }

    // ==================== RECHERCHES AVANCÉES ====================

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findErrorFiles() {
        List<FichierTraitement> entities = repository.findErrorFiles();
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public List<FichierTraitementDTO> findPendingFiles() {
        List<FichierTraitement> entities = repository.findPendingFiles();
        return mapper.toDTOList(entities);
    }

    @Transactional(readOnly = true)
    public double getSuccessRateToday() {
        return repository.getSuccessRateToday();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getHourlyEvolutionToday() {
        List<Object[]> results = repository.getHourlyEvolutionToday();
        return results.stream()
                .map(data -> Map.of(
                        "heure", data[0],
                        "nombreFichiers", data[1],
                        "totalRecue", data[2]
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<String> findMissingFlux() {
        return repository.findMissingFlux();
    }

    // ==================== MÉTHODES UTILITAIRES PRIVÉES ====================

    /**
     * Valide qu'un paramètre n'est pas null ou vide
     */
    private void validerParametreNonVide(String parametre, String nomParametre) {
        if (parametre == null || parametre.trim().isEmpty()) {
            throw new IllegalArgumentException(nomParametre + " ne peut pas être null ou vide");
        }
    }

    /**
     * Convertit les résultats de statistiques en DTOs
     */
    private List<StatistiquesDTO> convertToStatistiques(List<Object[]> results) {
        return results.stream()
                .map(row -> StatistiquesDTO.builder()
                        .cle((String) row[0])
                        .nombreFichiers(((Number) row[1]).longValue())
                        .totalRecue(((Number) row[2]).longValue())
                        .totalEnvoyee(((Number) row[3]).longValue())
                        .build())
                .collect(Collectors.toList());
    }
}