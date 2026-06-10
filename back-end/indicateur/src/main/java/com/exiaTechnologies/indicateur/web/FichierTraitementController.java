package com.exiaTechnologies.indicateur.web;

import com.exiaTechnologies.indicateur.dto.FichierTraitementDTO;
import com.exiaTechnologies.indicateur.dto.StatistiquesDTO;
import com.exiaTechnologies.indicateur.services.FichierTraitementBusinessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Controller REST SIMPLIFIÉ avec gestion d'erreurs automatique
 * Plus besoin de try-catch, le GlobalExceptionHandler s'occupe de tout !
 */
@RestController
//@CrossOrigin(origins = "*")
@PreAuthorize("hasAuthority('USER')")
public class FichierTraitementController {

    private static final Logger logger = LoggerFactory.getLogger(FichierTraitementController.class);

    private final FichierTraitementBusinessService service;

    @Autowired
    public FichierTraitementController(FichierTraitementBusinessService service) {
        this.service = service;
    }

    // ==================== ENDPOINT DE TEST ====================

    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        return ResponseEntity.ok(Map.of(
                "status", "API Controller is running",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    // ==================== RECHERCHES SIMPLES ====================

    @GetMapping("/ListIndicateur")
    public ResponseEntity<List<FichierTraitementDTO>> getAllIndicateurs() {
        // ✅ Plus besoin de try-catch !
        List<FichierTraitementDTO> indicateurs = service.getAllIndicateurs();
        return ResponseEntity.ok(indicateurs);
    }

    @GetMapping("/by-flux/{nomFlux}")
    public ResponseEntity<List<FichierTraitementDTO>> findByNomFlux(@PathVariable String nomFlux) {
        // ✅ Les IllegalArgumentException sont gérées automatiquement
        List<FichierTraitementDTO> result = service.findByNomFlux(nomFlux);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-activite/{activite}")
    public ResponseEntity<List<FichierTraitementDTO>> findByActivite(@PathVariable String activite) {
        List<FichierTraitementDTO> result = service.findByActivite(activite);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-type-traitement/{typeTraitement}")
    public ResponseEntity<List<FichierTraitementDTO>> findByTypeTraitement(@PathVariable String typeTraitement) {
        List<FichierTraitementDTO> result = service.findByTypeTraitement(typeTraitement);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-project/{project}")
    public ResponseEntity<List<FichierTraitementDTO>> findByProject(@PathVariable String project) {
        List<FichierTraitementDTO> result = service.findByProject(project);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-statut/{statut}")
    public ResponseEntity<List<FichierTraitementDTO>> findByStatut(@PathVariable String statut) {
        List<FichierTraitementDTO> result = service.findByStatut(statut);
        return ResponseEntity.ok(result);
    }

    /**
     * VERSION AVEC OPTIONAL - Retourne 404 si non trouvé
     */
    @GetMapping("/by-nom-fichier/{nomFichier}")
    public ResponseEntity<FichierTraitementDTO> findByNomFichier(@PathVariable String nomFichier) {
        Optional<FichierTraitementDTO> result = service.findByNomFichier(nomFichier);
        return result.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * VERSION AVEC EXCEPTION - Lève ResourceNotFoundException si non trouvé
     * Le GlobalExceptionHandler retourne automatiquement un 404
     */
    @GetMapping("/by-nom-fichier-strict/{nomFichier}")
    public ResponseEntity<FichierTraitementDTO> findByNomFichierStrict(@PathVariable String nomFichier) {
        // ✅ Si non trouvé, ResourceNotFoundException est levée et gérée automatiquement
        FichierTraitementDTO result = service.findByNomFichierOrThrow(nomFichier);
        return ResponseEntity.ok(result);
    }

    /**
     * Rechercher par ID - NOUVELLE ROUTE
     */
    @GetMapping("/by-id/{id}")
    public ResponseEntity<FichierTraitementDTO> findById(@PathVariable Long id) {
        FichierTraitementDTO result = service.findById(id);
        return ResponseEntity.ok(result);
    }

    // ==================== RECHERCHES COMPOSÉES ====================

    @GetMapping("/by-project-activite/{project}/{activite}")
    public ResponseEntity<List<FichierTraitementDTO>> findByProjectAndActivite(
            @PathVariable String project,
            @PathVariable String activite) {
        List<FichierTraitementDTO> result = service.findByProjectAndActivite(project, activite);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-project-type/{project}/{typeTraitement}")
    public ResponseEntity<List<FichierTraitementDTO>> findByProjectAndTypeTraitement(
            @PathVariable String project,
            @PathVariable String typeTraitement) {
        List<FichierTraitementDTO> result = service.findByProjectAndTypeTraitement(project, typeTraitement);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-activite-type/{activite}/{typeTraitement}")
    public ResponseEntity<List<FichierTraitementDTO>> findByActiviteAndTypeTraitement(
            @PathVariable String activite,
            @PathVariable String typeTraitement) {
        List<FichierTraitementDTO> result = service.findByActiviteAndTypeTraitement(activite, typeTraitement);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-project-activite-flux/{project}/{activite}/{nomFlux}")
    public ResponseEntity<List<FichierTraitementDTO>> findByProjectAndActiviteAndNomFlux(
            @PathVariable String project,
            @PathVariable String activite,
            @PathVariable String nomFlux) {
        List<FichierTraitementDTO> result = service.findByProjectAndActiviteAndNomFlux(project, activite, nomFlux);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-project-statut/{project}/{statut}")
    public ResponseEntity<List<FichierTraitementDTO>> findByProjectAndStatut(
            @PathVariable String project,
            @PathVariable String statut) {
        List<FichierTraitementDTO> result = service.findByProjectAndStatut(project, statut);
        return ResponseEntity.ok(result);
    }

    // ==================== RECHERCHES PAR DATE ====================

    /**
     * Recherche par plage de dates
     * Les InvalidDateRangeException sont gérées automatiquement
     */
    @GetMapping("/between-dates")
    public ResponseEntity<List<FichierTraitementDTO>> findByDateTraitementBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {
        // ✅ InvalidDateRangeException est levée si dateDebut > dateFin
        List<FichierTraitementDTO> result = service.findByDateTraitementBetween(dateDebut, dateFin);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-date/{date}")
    public ResponseEntity<List<FichierTraitementDTO>> findByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<FichierTraitementDTO> result = service.findByDate(date);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/today")
    public ResponseEntity<List<FichierTraitementDTO>> findTodayFiles() {
        List<FichierTraitementDTO> result = service.findTodayFiles();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-project-date/{project}/{date}")
    public ResponseEntity<List<FichierTraitementDTO>> findByProjectAndDate(
            @PathVariable String project,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<FichierTraitementDTO> result = service.findByProjectAndDate(project, date);
        return ResponseEntity.ok(result);
    }

    // ==================== RECHERCHES AVEC PAGINATION ====================

    @GetMapping("/pageable/all")
    public ResponseEntity<Page<FichierTraitementDTO>> findAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FichierTraitementDTO> result = service.findAllPageable(pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/pageable/by-project/{project}")
    public ResponseEntity<Page<FichierTraitementDTO>> findByProjectPageable(
            @PathVariable String project,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FichierTraitementDTO> result = service.findByProjectPageable(project, pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/pageable/by-activite/{activite}")
    public ResponseEntity<Page<FichierTraitementDTO>> findByActivitePageable(
            @PathVariable String activite,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FichierTraitementDTO> result = service.findByActivitePageable(activite, pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/pageable/today")
    public ResponseEntity<Page<FichierTraitementDTO>> findTodayFilesPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FichierTraitementDTO> result = service.findTodayFilesPageable(pageable);
        return ResponseEntity.ok(result);
    }

    // ==================== REQUÊTES PERSONNALISÉES ====================

    @GetMapping("/exists/{project}/{nomFichier}")
    public ResponseEntity<Map<String, Boolean>> existsByProjectAndNomFichier(
            @PathVariable String project,
            @PathVariable String nomFichier) {
        boolean exists = service.existsByProjectAndNomFichier(project, nomFichier);
        return ResponseEntity.ok(Map.of("exists", exists));
    }

    @GetMapping("/count/by-project/{project}")
    public ResponseEntity<Map<String, Long>> countByProject(@PathVariable String project) {
        long count = service.countByProject(project);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @GetMapping("/count/by-activite/{activite}")
    public ResponseEntity<Map<String, Long>> countByActivite(@PathVariable String activite) {
        long count = service.countByActivite(activite);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @GetMapping("/count/by-statut/{statut}")
    public ResponseEntity<Map<String, Long>> countByStatut(@PathVariable String statut) {
        long count = service.countByStatut(statut);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @GetMapping("/sum-recue/by-project/{project}")
    public ResponseEntity<Map<String, Long>> sumQteRecueByProject(@PathVariable String project) {
        long sum = service.sumQteRecueByProject(project);
        return ResponseEntity.ok(Map.of("totalRecue", sum));
    }

    @GetMapping("/sum-envoyee/by-project/{project}")
    public ResponseEntity<Map<String, Long>> sumQteEnvoyeeByProject(@PathVariable String project) {
        long sum = service.sumQteEnvoyeeByProject(project);
        return ResponseEntity.ok(Map.of("totalEnvoyee", sum));
    }

    @GetMapping("/sum-recue/by-activite/{activite}")
    public ResponseEntity<Map<String, Long>> sumQteRecueByActivite(@PathVariable String activite) {
        long sum = service.sumQteRecueByActivite(activite);
        return ResponseEntity.ok(Map.of("totalRecue", sum));
    }

    @GetMapping("/latest")
    public ResponseEntity<FichierTraitementDTO> findLatestFile() {
        Optional<FichierTraitementDTO> result = service.findLatestFile();
        return result.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/latest/by-project/{project}")
    public ResponseEntity<FichierTraitementDTO> findLatestFileByProject(@PathVariable String project) {
        Optional<FichierTraitementDTO> result = service.findLatestFileByProject(project);
        return result.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * VERSION STRICTE - Lève exception si non trouvé
     */
    @GetMapping("/latest/by-project-strict/{project}")
    public ResponseEntity<FichierTraitementDTO> findLatestFileByProjectStrict(@PathVariable String project) {
        FichierTraitementDTO result = service.findLatestFileByProjectOrThrow(project);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/latest/by-flux/{nomFlux}")
    public ResponseEntity<FichierTraitementDTO> findLatestFileByFlux(@PathVariable String nomFlux) {
        Optional<FichierTraitementDTO> result = service.findLatestFileByFlux(nomFlux);
        return result.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * VERSION STRICTE - Lève exception si non trouvé
     */
    @GetMapping("/latest/by-flux-strict/{nomFlux}")
    public ResponseEntity<FichierTraitementDTO> findLatestFileByFluxStrict(@PathVariable String nomFlux) {
        FichierTraitementDTO result = service.findLatestFileByFluxOrThrow(nomFlux);
        return ResponseEntity.ok(result);
    }

    // ==================== STATISTIQUES ====================

    @GetMapping("/stats/by-project-today")
    public ResponseEntity<Map<String, Object>> getStatsByProjectToday() {
        List<StatistiquesDTO> stats = service.getStatsByProjectToday();
        Map<String, Object> response = Map.of(
                "data", stats,
                "count", stats.size()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats/by-activite-today")
    public ResponseEntity<Map<String, Object>> getStatsByActiviteToday() {
        List<StatistiquesDTO> stats = service.getStatsByActiviteToday();
        Map<String, Object> response = Map.of(
                "data", stats,
                "count", stats.size()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats/by-flux-today")
    public ResponseEntity<Map<String, Object>> getStatsByFluxToday() {
        List<StatistiquesDTO> stats = service.getStatsByFluxToday();
        Map<String, Object> response = Map.of(
                "data", stats,
                "count", stats.size()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats/by-type-traitement-today")
    public ResponseEntity<Map<String, Object>> getStatsByTypeTraitementToday() {
        List<StatistiquesDTO> stats = service.getStatsByTypeTraitementToday();
        Map<String, Object> response = Map.of(
                "data", stats,
                "count", stats.size()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats/global-today")
    public ResponseEntity<Map<String, Object>> getGlobalStatsToday() {
        Map<String, Object> stats = service.getGlobalStatsToday();
        return ResponseEntity.ok(stats);
    }

    // ==================== RECHERCHES AVANCÉES ====================

    @GetMapping("/errors")
    public ResponseEntity<List<FichierTraitementDTO>> findErrorFiles() {
        List<FichierTraitementDTO> result = service.findErrorFiles();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<FichierTraitementDTO>> findPendingFiles() {
        List<FichierTraitementDTO> result = service.findPendingFiles();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/success-rate-today")
    public ResponseEntity<Map<String, Double>> getSuccessRateToday() {
        double rate = service.getSuccessRateToday();
        return ResponseEntity.ok(Map.of("successRate", rate));
    }

    @GetMapping("/hourly-evolution-today")
    public ResponseEntity<Map<String, Object>> getHourlyEvolutionToday() {
        List<Map<String, Object>> evolution = service.getHourlyEvolutionToday();
        return ResponseEntity.ok(Map.of("data", evolution));
    }

    @GetMapping("/missing-flux")
    public ResponseEntity<List<String>> findMissingFlux() {
        List<String> result = service.findMissingFlux();
        return ResponseEntity.ok(result);
    }
}