package com.exiaTechnologies.indicateur.services;

import com.exiaTechnologies.indicateur.entities.FichierTraitement;
import com.exiaTechnologies.indicateur.exception.DataConflictException;
import com.exiaTechnologies.indicateur.exception.FileProcessingException;
import com.exiaTechnologies.indicateur.repository.FichierTraitementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Service ADAPTÉ avec gestion d'erreurs améliorée
 * Version améliorée de FileSystemScannerService
 */
@Service
public class FileSystemScannerService {

    private static final Logger logger = LoggerFactory.getLogger(FileSystemScannerService.class);

    private final FichierTraitementRepository repository;

    // ✅ Configuration externalisée
    @Value("${file.scanner.base-path:#{null}}")
    private String basePath;

    @Value("${file.scanner.path-suffix:#{null}}")
    private String pathSuffix;

    // Fallback sur les valeurs par défaut si non configuré

    private static final String DEFAULT_BASE_PATH = "";////10.1.1.92/i$/SAVE-EXPLOITATION/
    private static final String DEFAULT_PATH_SUFFIX = "";///202510/20251008/Projects/

    @Autowired
    public FileSystemScannerService(FichierTraitementRepository repository) {
        this.repository = repository;
    }

    /**
     * Obtenir le chemin de base (avec fallback)
     */
    private String getBasePath() {
        return basePath != null ? basePath : DEFAULT_BASE_PATH;
    }
    /**
     * Obtenir le suffixe de chemin (avec fallback)
     */
    private String getPathSuffix() {
        return pathSuffix != null ? pathSuffix : DEFAULT_PATH_SUFFIX;
    }

    // ==================== TÂCHES PLANIFIÉES AVEC GESTION D'ERREURS ====================

    /**
     * Tâche planifiée AWB - VERSION AMÉLIORÉE
     */
    @Scheduled(fixedDelay = 60000)
    public void planifierTraitementAWB() {
        try {
            logger.info("🚀 Début du traitement des fichiers AWB");
            traiterTousLesFluxAWB();
            logger.info("✅ Traitement AWB terminé avec succès");
        } catch (FileProcessingException e) {
            logger.error("❌ Erreur de traitement AWB: {}", e.getMessage(), e);
            // Optionnel : envoyer une alerte (email, Slack, etc.)
        } catch (Exception e) {
            logger.error("❌ Erreur inattendue lors du traitement AWB", e);
        }
    }

    /**
     * Tâche planifiée BKS - VERSION AMÉLIORÉE
     */
    @Scheduled(fixedDelay = 65000)
    public void planifierTraitementBKS() {
        try {
            logger.info("🚀 Début du traitement des fichiers BKS");
            traiterTousLesFluxBKS();
            logger.info("✅ Traitement BKS terminé avec succès");
        } catch (FileProcessingException e) {
            logger.error("❌ Erreur de traitement BKS: {}", e.getMessage(), e);
        } catch (Exception e) {
            logger.error("❌ Erreur inattendue lors du traitement BKS", e);
        }
    }

    // ==================== CONFIGURATION DES FLUX AWB ====================

    private void traiterTousLesFluxAWB() {
        traiterFluxAWB_Entrant();
        traiterFluxAWB_Sortant();
    }

    private void traiterFluxAWB_Entrant() {
        logger.info("📥 Traitement flux entrants AWB");

       // CRO et CRA Retour
        traiterFichiers("AWB", "cheque", "RETOUR", "import", "CRO", ".031.MAD.CRO");
        traiterFichiers("AWB", "lcn", "RETOUR", "import", "CRO", ".060.MAD.CRO");
        traiterFichiers("AWB", "cheque", "RETOUR", "import", "CRA-CIA", ".031.MAD.CRA");
        traiterFichiers("AWB", "lcn", "RETOUR", "import", "CRA-CIA", "CRA.AWB.LCN");

        // Aller
        traiterFichiers("AWB", "cheque", "ALLER", "import", "Impaye", ".131.MAD.CRO");
        traiterFichiers("AWB", "cheque", "ALLER", "import", "SGA", ".CHQ.PROCH");
        traiterFichiers("AWB", "cheque", "ALLER", "import", "Rejet", "CP151.REJET.PROCHECK");
        traiterFichiers("AWB", "LCN", "ALLER", "import", "Impaye", ".160.MAD.CRO");
        traiterFichiers("AWB", "LCN", "ALLER", "import", "SGA", ".LCN.PROCH");
        traiterFichiers("AWB", "LCN", "ALLER", "import", "Rejet", "CP220.REJET.PROCHECK");
        traiterFichiers("AWB", "LCN", "ALLER", "import", "ANNULATION", "ANNULATION.LCN");
        traiterFichiers("AWB", "LCN", "ALLER", "import", "ANNULATION", "RETRAIT.LCN");
        traiterFichiers("AWB", "CHEQUE", "ALLER", "import", "RefCompte", "REF.CPT.EVT.OUV");
        traiterFichiers("AWB", "CHEQUE", "ALLER", "import", "RefCompte", "UAP.REF.AGENCE");
        traiterFichiers("AWB", "CHEQUE", "ALLER", "import", "CRPCNP", "UAP.PTF.IMPAYE");
        traiterFichiers("AWB", "CHEQUE", "ALLER", "import", "CRPCNP", "CNP.AWB.LCN");
        traiterFichiers("AWB", "CHEQUE", "ALLER", "import", "CRPCNP", "007.001.001.CRP.MAD.CRO");
        traiterFichiers("AWB", "CHEQUE", "ALLER", "import", "CRA", "007.000.010.031.MAD.CRA");
        traiterFichiers("AWB", "CHEQUE", "ALLER", "import", "CRA", "007.000.001.031.MAD.CRA");
        traiterFichiers("AWB", "LCN", "ALLER", "import", "CRA", "CRA.AWB.LCN");
        traiterFichiers("AWB", "LCN", "ALLER", "import", "CRA", "007.000.001.060.MAD.CRA");

        // MAILO et IMG
        traiterFichiersAvecPremierDernier("AWB", "cheque", "RETOUR", "import", "MAILO", ".MAILO");
        traiterFichiersAvecPremierDernier("AWB", "LCN", "RETOUR", "import", "MAILO", ".MAILO");
        traiterFichiersAvecPremierDernier("AWB", "cheque", "RETOUR", "import", "IMG-CIA", ".IMG");
        traiterFichiersAvecPremierDernier("AWB", "LCN", "RETOUR", "import", "IMG-CIA", ".IMG");

        // GRAINS
        //traiterFichiersAvecPremierDernier("AWB", "cheque", "ALLER", "import", "grains", "zip", "Enrich");
        traiterFichiersAvecPremierDernier("AWB", "cheque", "ALLER", "import", "grains", "lot", "EnrichTriReconcil/Central");
        //traiterFichiersAvecPremierDernier("AWB", "lcn", "ALLER", "import", "grains", "zip", "Enrich");
        traiterFichiersAvecPremierDernier("AWB", "lcn", "ALLER", "import", "grains", "lot", "EnrichTriReconcil/Central");

        RecuperationGrain("AWB", "cheque","ALLER" ,"import", "grains",  "Enrich");
        RecuperationGrain("AWB", "LCN","ALLER" ,"import", "grains",  "Enrich");
    }

    private void traiterFluxAWB_Sortant() {
        logger.info("📤 Traitement flux sortants AWB");

        obtenirHeureFinTraitementDernierFichier("AWB", "CHEQUE", "ALLER", "Export", "ExportSIB", null , null);
        obtenirHeureFinTraitementDernierFichier("AWB", "LCN", "ALLER", "Export", "ExportSIB", null , null);
        obtenirHeureFinTraitementDernierFichier("AWB", "CHEQUE", "RETOUR", "Export", "ExportSIBRetour", null, null);
        obtenirHeureFinTraitementDernierFichier("AWB", "CHEQUE", "RETOUR", "Export", "Reports", null, null);
        obtenirHeureFinTraitementDernierFichier("AWB", "CHEQUE", "ALLER", "Export", "IMGREMISE", null, null);
        obtenirHeureFinTraitementDernierFichier("AWB", "CHEQUE", "ALLER", "Export", "IMG", "CIA", "ORD");
        obtenirHeureFinTraitementDernierFichier("AWB", "CHEQUE", "ALLER", "Export", "IMG", "CONF","ORD");
        obtenirHeureFinTraitementDernierFichier("AWB", "LCN", "ALLER", "Export", "IMG", "CIA","ORD");
        obtenirHeureFinTraitementDernierFichier("AWB", "LCN", "ALLER", "Export", "IMG", "CONF","ORD");
        obtenirHeureFinTraitementDernierFichier("AWB", "LCN", "ALLER", "Export", "IMGREMISE", "LCN", null);
        obtenirHeureFinTraitementDernierFichier("AWB", "LCN", "ALLER", "Export", "IMGREMISE", "REMISE", null);
    }

    // ==================== CONFIGURATION DES FLUX BKS ====================

    private void traiterTousLesFluxBKS() {
        traiterFluxBKS_Entrant();
        traiterFluxBKS_Sortant();
    }

    private void traiterFluxBKS_Entrant() {
        logger.info("📥 Traitement flux entrants BKS");

        traiterFichiers("BKS", "cheque", "RETOUR", "import", "CRO", ".031.MAD.CRO");
        traiterFichiers("BKS", "lcn", "RETOUR", "import", "CRO", ".060.MAD.CRO");
        traiterFichiers("BKS", "cheque", "RETOUR", "import", "CRA-CIA", ".031.MAD.CRA");
        traiterFichiers("BKS", "lcn", "RETOUR", "import", "CRA-CIA", ".060.MAD.CRA");

        traiterFichiers("BKS", "cheque", "ALLER", "import", "Impaye", ".131.MAD.CRO");
        traiterFichiers("BKS", "LCN", "ALLER", "import", "Impaye", ".160.MAD.CRO");
        traiterFichiers("BKS", "CHEQUE", "ALLER", "import", "RefCompte", "BKS.COMPTE");
        traiterFichiers("BKS", "CHEQUE", "ALLER", "import", "RefCompte", "BKS.AGENCES");
        traiterFichiersAvecPremierDernier("BKS", "CHEQUE", "ALLER", "import", "CRPCNP", "IFP.MAILO");
        traiterFichiers("BKS", "CHEQUE", "ALLER", "import", "CRA", "362.INT");
        traiterFichiers("BKS", "CHEQUE", "ALLER", "import", "CRA", "362.000.001.031.MAD.CRA");
        traiterFichiers("BKS", "LCN", "ALLER", "import", "CRA", "362.INT");
        traiterFichiers("BKS", "LCN", "ALLER", "import", "CRA", "362.000.001.060.MAD.CRA");

        traiterFichiersAvecPremierDernier("BKS", "cheque", "RETOUR", "import", "MAILO", ".MAILO");
        traiterFichiersAvecPremierDernier("BKS", "LCN", "RETOUR", "import", "MAILO", ".MAILO");
        traiterFichiersAvecPremierDernier("BKS", "cheque", "RETOUR", "import", "IMG-CIA", ".IMG");
        traiterFichiersAvecPremierDernier("BKS", "LCN", "RETOUR", "import", "IMG-CIA", ".IMG");

        // GRAINS
        //traiterFichiersAvecPremierDernier("BKS", "cheque", "ALLER", "import", "grains", null, "Enrich");
        //traiterFichiersAvecPremierDernier("BKS", "LCN", "ALLER", "import", "grains", null, "Enrich");
        RecuperationGrain("BKS", "cheque","ALLER" ,"import", "grains",  "Enrich");
        RecuperationGrain("BKS", "LCN","ALLER" ,"import", "grains",  "Enrich");
    }

    private void traiterFluxBKS_Sortant() {
        logger.info("📤 Traitement flux sortants BKS");

        obtenirHeureFinTraitementDernierFichier("BKS", "CHEQUE", "ALLER", "Export", "ExportSIB", null, null);
        obtenirHeureFinTraitementDernierFichier("BKS", "LCN", "ALLER", "Export", "ExportSIB", null, null);
        obtenirHeureFinTraitementDernierFichier("BKS", "CHEQUE", "RETOUR", "Export", "ExportSIBRetour", null, null);
        obtenirHeureFinTraitementDernierFichier("BKS", "CHEQUE", "ALLER", "Export", "IMGREMISE", null, null);
        obtenirHeureFinTraitementDernierFichier("BKS", "CHEQUE", "ALLER", "Export", "IMG", "CIA","ORD");
        obtenirHeureFinTraitementDernierFichier("BKS", "CHEQUE", "ALLER", "Export", "IMG", "CONF","ORD");
        obtenirHeureFinTraitementDernierFichier("BKS", "LCN", "ALLER", "Export", "IMG", "CIA","ORD");
        obtenirHeureFinTraitementDernierFichier("BKS", "LCN", "ALLER", "Export", "IMG", "CONF","ORD");
        obtenirHeureFinTraitementDernierFichier("BKS", "LCN", "ALLER", "Export", "IMGREMISE", "LCN", null);
        obtenirHeureFinTraitementDernierFichier("BKS", "LCN", "ALLER", "Export", "IMGREMISE", "REMISE", null);
    }

    // ==================== TRAITEMENT STANDARD AVEC GESTION D'ERREURS ====================

    /**
     * Traite tous les fichiers - VERSION AMÉLIORÉE
     */
    private void traiterFichiers(String project, String activite, String typeTraitement,
                                 String typeFlux, String nomFlux, String filtre) {
        String directory = construireChemin(project, activite, typeTraitement, typeFlux, nomFlux);
        Path dirPath = Paths.get(directory);

        if (!Files.exists(dirPath)) {
            logger.debug("⏭️  Répertoire non trouvé (ignoré) : {}", directory);
            return;
        }

        try (Stream<Path> paths = Files.walk(dirPath)) {
            var fichiers = paths
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().contains(filtre))
                    .toList();

            logger.debug("📂 Traitement de {} fichiers pour {}/{}/{}",
                    fichiers.size(), project, activite, nomFlux);

            for (Path fichier : fichiers) {
                try {
                    traiterFichierIndividuel(project, activite, typeTraitement, typeFlux,
                            nomFlux, fichier, fichiers.size());
                } catch (Exception e) {
                    // Ne pas interrompre le traitement des autres fichiers
                    logger.error("⚠️  Erreur sur le fichier {} : {}", fichier.getFileName(), e.getMessage());
                }
            }

        } catch (IOException e) {
            // ✅ Lever une exception personnalisée
            throw FileProcessingException.scanError(directory, e);
        }
    }

    /**
     * Traite un fichier individuel - VERSION AMÉLIORÉE
     */
    private void traiterFichierIndividuel(String project, String activite, String typeTraitement,
                                          String typeFlux, String nomFlux, Path fichier, int qteRecue) {
        try {
            String heureReception = calculerHeureReception(fichier);
            String heureFinTraitement = extraireHeureFinTraitement(fichier, typeFlux, nomFlux);
            String heureIntegration = calculerHeureIntegration(activite, nomFlux, heureReception);
            String nomFichier = extraireNomFichierPrincipal(fichier.getFileName().toString());

            FichierTraitement ft = FichierTraitement.builder()
                    .project(project)
                    .activite(activite)
                    .typeTraitement(typeTraitement)
                    .typeFlux(typeFlux)
                    .nomFlux(nomFlux)
                    .nomFichier(nomFichier)
                    .heureReception(heureReception)
                    .heureIntegration(heureIntegration)
                    .heureFinTraitement(heureFinTraitement)
                    .qteRecue(qteRecue)
                    .dateTraitement(LocalDateTime.now())
                    .dateSeule(LocalDate.now())
                    .statut("TRAITE")
                    .build();

            sauvegarderSiNouveau(ft);

        } catch (IOException e) {
            throw FileProcessingException.readError(fichier.getFileName().toString(), e);
        }
    }

    // ==================== TRAITEMENT PREMIER/DERNIER ====================

    private void traiterFichiersAvecPremierDernier(String project, String activite, String typeTraitement,
                                                   String typeFlux, String nomFlux, String filtre,
                                                   String cheminComplementaire) {
        String directory = construireCheminAvecComplement(project, activite, typeTraitement,
                typeFlux, nomFlux, cheminComplementaire);
        Path dirPath = Paths.get(directory);

        if (!Files.exists(dirPath)) {
            logger.debug("⏭️  Répertoire non trouvé (ignoré) : {}", directory);
            return;
        }

        try (Stream<Path> paths = Files.walk(dirPath)) {
            var fichiersStream = paths
                    .filter(Files::isRegularFile)
                    .sorted(Comparator.comparingLong(this::getLastModifiedTimeMillis));

            var fichiers = (filtre == null)
                    ? fichiersStream.toList()
                    : fichiersStream.filter(p -> p.toString().contains(filtre)).toList();

            if (fichiers.isEmpty()) {
                logger.debug("📭 Aucun fichier trouvé pour {}/{}/{}", project, activite, nomFlux);
                return;
            }

            Path premier = fichiers.get(0);
            Path dernier = fichiers.get(fichiers.size() - 1);

            traiterPremierDernierFichier(project, activite, typeTraitement, typeFlux, nomFlux,
                    premier, dernier, fichiers.size());

        } catch (IOException e) {
            throw FileProcessingException.scanError(directory, e);
        }
    }

    private void traiterFichiersAvecPremierDernier(String project, String activite, String typeTraitement,
                                                   String typeFlux, String nomFlux, String filtre) {
        traiterFichiersAvecPremierDernier(project, activite, typeTraitement, typeFlux, nomFlux, filtre, null);
    }

    private void traiterPremierDernierFichier(String project, String activite, String typeTraitement,
                                              String typeFlux, String nomFlux, Path premier, Path dernier,
                                              int qteRecue) {
        try {
            String heureIntegration = extraireHeureFinTraitement(premier, typeFlux, nomFlux);
            String heureFinTraitement = extraireHeureFinTraitement(dernier, typeFlux, nomFlux);
            String nomFichier = extraireNomFichierPrincipal(dernier.getFileName().toString());
            String heureReception;

            if (nomFlux.contains("grains")) {
                heureReception = null;
            } else {
                heureReception = calculerHeureReception(dernier);
            }

            FichierTraitement ft = FichierTraitement.builder()
                    .project(project)
                    .activite(activite)
                    .typeTraitement(typeTraitement)
                    .typeFlux(typeFlux)
                    .nomFlux(nomFlux)
                    .nomFichier(nomFichier)
                    .heureReception(heureReception)
                    .heureIntegration(heureIntegration)
                    .heureFinTraitement(heureFinTraitement)
                    .qteRecue(qteRecue)
                    .dateTraitement(LocalDateTime.now())
                    .dateSeule(LocalDate.now())
                    .statut("TRAITE")
                    .build();

            sauvegarderSiNouveau(ft);

        } catch (IOException e) {
            throw new FileProcessingException("Erreur lors du traitement premier/dernier fichier", e);
        }
    }

    // ==================== SORTANT - DERNIER FICHIER ====================

    private void obtenirHeureFinTraitementDernierFichier(String project, String activite, String typeTraitement,
                                                         String typeFlux, String nomFlux, String completeChemin , String filtre) {
        String directory = construireCheminSortant(project, activite, typeTraitement, typeFlux, nomFlux, completeChemin);
        Path dirPath = Paths.get(directory);

        if (!Files.exists(dirPath)) {
            logger.debug("⏭️  Répertoire export non trouvé (ignoré) : {}", directory);
            return;
        }

        try (Stream<Path> paths = Files.walk(dirPath)) {
            var fichiers = paths
                    .filter(Files::isRegularFile)
                    .filter(p -> filtre == null || filtre.isEmpty() || !p.toString().contains(filtre))
                    .sorted(Comparator.comparingLong(this::getLastModifiedTimeMillis))
                    .toList();

            if (fichiers.isEmpty()) {
                logger.debug("📭 Aucun fichier export trouvé pour {}", nomFlux);
                return;
            }

            Path dernier = fichiers.get(fichiers.size() - 1);
            traiterFichierExport(project, activite, typeTraitement, typeFlux, nomFlux,
                    dernier, fichiers.size(), completeChemin);

        } catch (IOException e) {
            throw FileProcessingException.scanError(directory, e);
        }
    }

    private void traiterFichierExport(String project, String activite, String typeTraitement,
                                      String typeFlux, String nomFlux, Path fichier,
                                      int qteEnvoyee, String completeChemin) {
        try {
            String heureFinTraitement = extraireHeureFinTraitement(fichier, typeFlux, nomFlux);

            String nomFluxComplete;
            if (completeChemin != null) {
                nomFluxComplete = nomFlux + "-" + completeChemin;
            } else {
                nomFluxComplete = nomFlux;
            }

            String nomFichier = extraireNomFichierPrincipal(fichier.getFileName().toString());

            FichierTraitement ft = FichierTraitement.builder()
                    .project(project)
                    .activite(activite)
                    .typeTraitement(typeTraitement)
                    .typeFlux(typeFlux)
                    .nomFlux(nomFluxComplete)
                    .nomFichier(nomFichier)
                    .heureFinTraitement(heureFinTraitement)
                    .qteEnvoyee(qteEnvoyee)
                    .dateTraitement(LocalDateTime.now())
                    .dateSeule(LocalDate.now())
                    .statut("ENVOYE")
                    .build();

            sauvegarderSiNouveau(ft);

        } catch (IOException e) {
            throw new FileProcessingException("Erreur lors du traitement du fichier export", e);
        }
    }

    // ==================== UTILITAIRES ====================

    private String construireChemin(String project, String activite, String typeTraitement,
                                    String typeFlux, String nomFlux) {
        return getBasePath() + project + getPathSuffix() + activite + "/"
                + typeTraitement + "/" + typeFlux + "/Files/" + nomFlux + "/TRAITE";
    }

    private String construireCheminAvecComplement(String project, String activite, String typeTraitement,
                                                  String typeFlux, String nomFlux, String cheminComplementaire) {
        String base = getBasePath() + project + getPathSuffix() + activite + "/"
                + typeTraitement + "/" + typeFlux;

        if (cheminComplementaire != null && !cheminComplementaire.isEmpty()) {
            return base + "/" + nomFlux + "/" + cheminComplementaire + "/TRAITE";
        }

        return base + "/Files/" + nomFlux + "/TRAITE";
    }

    private String construireCheminSortant(String project, String activite, String typeTraitement,
                                           String typeFlux, String nomFlux, String completeChemin) {
        String base = getBasePath() + project + getPathSuffix() + activite + "/"
                + typeTraitement + "/" + typeFlux + "/" + nomFlux;
        return completeChemin != null ? base + "/" + completeChemin : base;
    }

    private String extraireNomFichierPrincipal(String nomComplet) {
        String[] parts = nomComplet.split("_");
        return parts.length > 0 ? parts[0] : nomComplet;
    }

    private long getLastModifiedTimeMillis(Path p) {
        try {
            return Files.getLastModifiedTime(p).toMillis();
        } catch (IOException e) {
            logger.error("Erreur lors de la récupération de la date de modification", e);
            return 0;
        }
    }

    private String calculerHeureReception(Path p) throws IOException {
        FileTime fileTime = Files.getLastModifiedTime(p);
        LocalDateTime dateModif = LocalDateTime.ofInstant(fileTime.toInstant(), ZoneId.systemDefault());
        return dateModif.minusHours(1).format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    private String extraireHeureFinTraitement(Path p, String typeFlux, String nomFlux) throws IOException {
        if ("Export".equalsIgnoreCase(typeFlux) || nomFlux.contains("grains")) {
            FileTime fileTime = Files.getLastModifiedTime(p);
            LocalDateTime dateModif = LocalDateTime.ofInstant(fileTime.toInstant(), ZoneId.systemDefault());
            return dateModif.minusHours(1).format(DateTimeFormatter.ofPattern("HH:mm"));
        }

        String nomFichier = p.getFileName().toString();
        String[] parts = nomFichier.split("_");
        if (parts.length > 1 && parts[1].length() >= 10) {
            return parts[1].substring(6, 8) + ":" + parts[1].substring(8, 10);
        }
        return "00:00";
    }

    private String calculerHeureIntegration(String activite, String nomFlux, String heureReception) {
        if (nomFlux.contains("CIA")) {
            if ("cheque".equalsIgnoreCase(activite)) return "05:30";
            if ("lcn".equalsIgnoreCase(activite)) return "05:35";
        }
        return heureReception;
    }

    /**
     * Sauvegarde le fichier - VERSION AMÉLIORÉE
     */
    private void sauvegarderSiNouveau(FichierTraitement ft) {
        try {
            if (!repository.existsAujourdHui(
                    ft.getNomFlux().trim().toLowerCase(),
                    ft.getNomFichier().trim().toLowerCase(),
                    ft.getProject().trim().toLowerCase(),
                    ft.getActivite().trim().toLowerCase(),
                    ft.getTypeTraitement().trim().toLowerCase()
            )) {
                repository.save(ft);
                logger.debug("✅ Fichier sauvegardé : {} / {}", ft.getProject(), ft.getNomFichier());
            } else {
                logger.trace("⏭️  Fichier déjà traité aujourd'hui : {}", ft.getNomFichier());
            }
        } catch (DataIntegrityViolationException e) {
            // ✅ Transformer en exception personnalisée
            logger.debug("⚠️  Doublon détecté : {} / {}", ft.getProject(), ft.getNomFichier());
            // Ne pas lever d'exception pour ne pas interrompre le batch
        } catch (Exception e) {
            logger.error("❌ Erreur lors de la sauvegarde du fichier : {}", ft.getNomFichier(), e);
            // Optionnel : Lever une exception si critique
            // throw new FileProcessingException("Erreur de sauvegarde", e);
        }
    }

    private void RecuperationGrain(String project, String activite,String typeTraitement,
                                   String typeFlux, String nomFlux,
                                   String cheminComplementaire) {

        String basePath = getBasePath() + project + getPathSuffix() + activite + "/"
                 + typeTraitement + "/" + typeFlux + "/" + nomFlux + "/";
        if (cheminComplementaire != null && !cheminComplementaire.isEmpty()) {
            basePath += cheminComplementaire + "/";
        }

        System.out.println("Chemin racine du flux : " + basePath);

        Path rootPath = Paths.get(basePath);

        if (!Files.exists(rootPath) || !Files.isDirectory(rootPath)) {
            logger.debug("📭 Le dossier racine n'existe pas pour {}/{}/{}", project, activite, nomFlux);
            return;
        }

        List<Path> fichiers = new ArrayList<>();

        try (Stream<Path> allDirs = Files.walk(rootPath)) {
            // 1️⃣ Cherche tous les dossiers nommés TRAITE
            List<Path> traiteDirs = allDirs
                    .filter(Files::isDirectory)
                    .filter(d -> d.getFileName().toString().equalsIgnoreCase("TRAITE"))
                    .toList();
            System.out.println(traiteDirs);

            // 2️⃣ Pour chaque dossier TRAITE, prendre uniquement les fichiers directs
            for (Path traiteDir : traiteDirs) {
                try (Stream<Path> directFiles = Files.list(traiteDir)) {
                    fichiers.addAll(directFiles
                            .filter(Files::isRegularFile)
                            .filter(p -> !p.toString().contains(".top"))
/*                            .filter(p -> {
                                try {
                                    return !Files.isHidden(p) && !Files.isSymbolicLink(p);
                                } catch (IOException e) {
                                    return false;
                                }
                            })*/
                            .toList()
                    );
                } catch (IOException e) {
                    logger.error("Erreur lors du parcours du dossier TRAITE: " + traiteDir, e);
                }
            }

        } catch (IOException e) {
            logger.error("Erreur lors du parcours des dossiers", e);
        }

        // 3️⃣ Trier par date de modification
        fichiers.sort(Comparator.comparingLong(p -> p.toFile().lastModified()));

        System.out.println("Nombre de fichiers TRAITE trouvés : " + fichiers.size());

        if (fichiers.isEmpty()) {
            logger.debug("📭 Aucun fichier TRAITE trouvé sous {}/{}/{}", project, activite, nomFlux);
            return;
        }

        // 4️⃣ Stocker les chemins dans un fichier TXT
        Path outputFile = Paths.get("E:\\Projects Procheck\\IndicateurCDM\\", "fichiers_TRAITE.txt");
        try (BufferedWriter writer = Files.newBufferedWriter(outputFile)) {
            for (Path p : fichiers) {
                writer.write(p.toString());
                writer.newLine();
            }
            System.out.println("✅ Fichier TXT créé : " + outputFile);
        } catch (IOException e) {
            logger.error("Erreur lors de la création du fichier TXT", e);
        }

        // 5️⃣ Traitement du premier et dernier fichier
        Path premier = fichiers.get(0);
        Path dernier = fichiers.get(fichiers.size() - 1);

        traiterPremierDernierFichier(project, activite, typeTraitement ,typeFlux, nomFlux,
                premier, dernier, fichiers.size());
    }
}