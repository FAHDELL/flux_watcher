package com.exiaTechnologies.indicateur.repository;

import com.exiaTechnologies.indicateur.entities.FichierTraitement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FichierTraitementRepository extends JpaRepository<FichierTraitement, Long> {

    @Query("""
    SELECT COUNT(f) > 0 FROM FichierTraitement f 
    WHERE LOWER(TRIM(f.nomFlux)) = LOWER(TRIM(:nomFlux))
    AND LOWER(TRIM(f.nomFichier)) = LOWER(TRIM(:nomFichier))
    AND LOWER(TRIM(f.project)) = LOWER(TRIM(:project))
    AND LOWER(TRIM(f.activite)) = LOWER(TRIM(:activite))
    AND LOWER(TRIM(f.typeTraitement)) = LOWER(TRIM(:typeTraitement))
    AND f.dateSeule = CURRENT_DATE
    """)
    boolean existsAujourdHui(
            @Param("nomFlux") String nomFlux,
            @Param("nomFichier") String nomFichier,
            @Param("project") String project,
            @Param("activite") String activite,
            @Param("typeTraitement") String typeTraitement
    );

    // ==================== RECHERCHES SIMPLES ====================

    List<FichierTraitement> findByNomFluxIgnoreCase(String nomFlux);
    List<FichierTraitement> findByActiviteIgnoreCase(String activite);
    List<FichierTraitement> findByTypeTraitementIgnoreCase(String typeTraitement);
    List<FichierTraitement> findByProjectIgnoreCase(String project);
    List<FichierTraitement> findByStatutIgnoreCase(String statut);
    Optional<FichierTraitement> findByNomFichierIgnoreCase(String nomFichier);

    // ==================== RECHERCHES COMPOSÉES ====================

    List<FichierTraitement> findByProjectAndActivite(String project, String activite);
    List<FichierTraitement> findByProjectAndTypeTraitement(String project, String typeTraitement);
    List<FichierTraitement> findByActiviteAndTypeTraitement(String activite, String typeTraitement);
    List<FichierTraitement> findByProjectAndActiviteAndNomFlux(String project, String activite, String nomFlux);
    List<FichierTraitement> findByProjectAndStatut(String project, String statut);

    // ==================== RECHERCHES PAR DATE ====================

    List<FichierTraitement> findByDateTraitementBetween(LocalDateTime dateDebut, LocalDateTime dateFin);

    /**
     * Trouver les fichiers d'une date spécifique
     */
    @Query("SELECT f FROM FichierTraitement f WHERE CAST(f.dateTraitement AS date) = :date")
    List<FichierTraitement> findByDate(@Param("date") LocalDate date);

    /**
     * Trouver les fichiers d'aujourd'hui
     */
    @Query("SELECT f FROM FichierTraitement f WHERE CAST(f.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)")
    List<FichierTraitement> findTodayFiles();

    /**
     * Trouver par project et date
     */
    @Query("SELECT f FROM FichierTraitement f WHERE f.project = :project AND CAST(f.dateTraitement AS date) = :date")
    List<FichierTraitement> findByProjectAndDate(@Param("project") String project, @Param("date") LocalDate date);

    // ==================== RECHERCHES AVEC PAGINATION ====================

    Page<FichierTraitement> findByProject(String project, Pageable pageable);
    Page<FichierTraitement> findByActivite(String activite, Pageable pageable);

    /**
     * Récupérer les fichiers du jour avec pagination
     */
    @Query("SELECT f FROM FichierTraitement f WHERE CAST(f.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)")
    Page<FichierTraitement> findTodayFilesPageable(Pageable pageable);

    // ==================== REQUÊTES PERSONNALISÉES ====================

    /**
     * Vérifier si un fichier existe
     */
    @Query("SELECT COUNT(f) > 0 FROM FichierTraitement f WHERE f.project = :project AND f.nomFichier = :nomFichier")
    boolean existsByProjectAndNomFichier(@Param("project") String project, @Param("nomFichier") String nomFichier);

    /**
     * Compter les fichiers par project
     */
    @Query("SELECT COUNT(f) FROM FichierTraitement f WHERE f.project = :project")
    long countByProject(@Param("project") String project);

    /**
     * Compter les fichiers par activité
     */
    @Query("SELECT COUNT(f) FROM FichierTraitement f WHERE f.activite = :activite")
    long countByActivite(@Param("activite") String activite);

    /**
     * Compter les fichiers par statut
     */
    @Query("SELECT COUNT(f) FROM FichierTraitement f WHERE f.statut = :statut")
    long countByStatut(@Param("statut") String statut);

    /**
     * Somme des quantités reçues par project
     */
    @Query("SELECT COALESCE(SUM(f.qteRecue), 0) FROM FichierTraitement f WHERE f.project = :project")
    long sumQteRecueByProject(@Param("project") String project);

    /**
     * Somme des quantités envoyées par project
     */
    @Query("SELECT COALESCE(SUM(f.qteEnvoyee), 0) FROM FichierTraitement f WHERE f.project = :project")
    long sumQteEnvoyeeByProject(@Param("project") String project);

    /**
     * Somme des quantités reçues par activité
     */
    @Query("SELECT COALESCE(SUM(f.qteRecue), 0) FROM FichierTraitement f WHERE f.activite = :activite")
    long sumQteRecueByActivite(@Param("activite") String activite);

    /**
     * Récupérer le dernier fichier traité
     */
    @Query("SELECT f FROM FichierTraitement f ORDER BY f.dateTraitement DESC LIMIT 1")
    Optional<FichierTraitement> findLatestFile();

    /**
     * Récupérer le dernier fichier par project
     */
    @Query("SELECT f FROM FichierTraitement f WHERE f.project = :project ORDER BY f.dateTraitement DESC LIMIT 1")
    Optional<FichierTraitement> findLatestFileByProject(@Param("project") String project);

    /**
     * Récupérer le dernier fichier par flux
     */
    @Query("SELECT f FROM FichierTraitement f WHERE f.nomFlux = :nomFlux ORDER BY f.dateTraitement DESC LIMIT 1")
    Optional<FichierTraitement> findLatestFileByFlux(@Param("nomFlux") String nomFlux);

    // ==================== STATISTIQUES ====================

    /**
     * Récupérer les statistiques du jour par project
     */
    @Query("""
        SELECT 
            f.project as project,
            COUNT(f) as nombreFichiers,
            COALESCE(SUM(f.qteRecue), 0) as totalRecue,
            COALESCE(SUM(f.qteEnvoyee), 0) as totalEnvoyee
        FROM FichierTraitement f
        WHERE CAST(f.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)
        GROUP BY f.project
    """)
    List<Object[]> getStatsByProjectToday();

    /**
     * Récupérer les statistiques du jour par activité
     */
    @Query("""
        SELECT 
            f.activite as activite,
            COUNT(f) as nombreFichiers,
            COALESCE(SUM(f.qteRecue), 0) as totalRecue,
            COALESCE(SUM(f.qteEnvoyee), 0) as totalEnvoyee
        FROM FichierTraitement f
        WHERE CAST(f.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)
        GROUP BY f.activite
    """)
    List<Object[]> getStatsByActiviteToday();

    /**
     * Récupérer les statistiques du jour par flux
     */
    @Query("""
        SELECT 
            f.nomFlux as nomFlux,
            COUNT(f) as nombreFichiers,
            COALESCE(SUM(f.qteRecue), 0) as totalRecue,
            COALESCE(SUM(f.qteEnvoyee), 0) as totalEnvoyee
        FROM FichierTraitement f
        WHERE CAST(f.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)
        GROUP BY f.nomFlux
    """)
    List<Object[]> getStatsByFluxToday();

    /**
     * Récupérer les statistiques par type de traitement
     */
    @Query("""
        SELECT 
            f.typeTraitement as typeTraitement,
            COUNT(f) as nombreFichiers,
            COALESCE(SUM(f.qteRecue), 0) as totalRecue,
            COALESCE(SUM(f.qteEnvoyee), 0) as totalEnvoyee
        FROM FichierTraitement f
        WHERE CAST(f.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)
        GROUP BY f.typeTraitement
    """)
    List<Object[]> getStatsByTypeTraitementToday();

    /**
     * Récupérer les statistiques globales du jour
     */
    @Query("""
        SELECT 
            COUNT(f) as nombreFichiers,
            COALESCE(SUM(f.qteRecue), 0) as totalRecue,
            COALESCE(SUM(f.qteEnvoyee), 0) as totalEnvoyee,
            COUNT(DISTINCT f.nomFlux) as nombreFlux,
            COUNT(DISTINCT f.activite) as nombreActivites
        FROM FichierTraitement f
        WHERE CAST(f.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)
    """)
    List<Object[]> getGlobalStatsToday();

    // ==================== RECHERCHES AVANCÉES ====================

    /**
     * Trouver les fichiers en erreur
     */
    @Query("SELECT f FROM FichierTraitement f WHERE f.statut = 'ERREUR' ORDER BY f.dateTraitement DESC")
    List<FichierTraitement> findErrorFiles();

    /**
     * Trouver les fichiers en attente
     */
    @Query("SELECT f FROM FichierTraitement f WHERE f.statut = 'EN_ATTENTE' ORDER BY f.dateTraitement DESC")
    List<FichierTraitement> findPendingFiles();

    /**
     * Récupérer le taux de succès du jour
     */
    @Query("""
        SELECT 
            CASE 
                WHEN SUM(f.qteRecue) = 0 THEN 0.0
                ELSE (CAST(SUM(f.qteEnvoyee) AS FLOAT) / CAST(SUM(f.qteRecue) AS FLOAT)) * 100
            END
        FROM FichierTraitement f
        WHERE CAST(f.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)
    """)
    double getSuccessRateToday();

    /**
     * Récupérer l'évolution horaire du jour
     */
    @Query("""
        SELECT 
            FUNCTION('HOUR', f.dateTraitement) as heure,
            COUNT(f) as nombreFichiers,
            COALESCE(SUM(f.qteRecue), 0) as totalRecue
        FROM FichierTraitement f
        WHERE CAST(f.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)
        GROUP BY FUNCTION('HOUR', f.dateTraitement)
        ORDER BY heure ASC
    """)
    List<Object[]> getHourlyEvolutionToday();

    /**
     * Trouver les flux manquants (ALLER sans RETOUR)
     */
    @Query("""
        SELECT DISTINCT f.nomFlux
        FROM FichierTraitement f
        WHERE f.typeTraitement = 'RETOUR'
        AND CAST(f.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)
        AND f.nomFlux NOT IN (
            SELECT DISTINCT g.nomFlux FROM FichierTraitement g
            WHERE g.typeTraitement = 'ALLER'
            AND CAST(g.dateTraitement AS date) = CAST(CURRENT_TIMESTAMP AS date)
        )
    """)
    List<String> findMissingFlux();
}