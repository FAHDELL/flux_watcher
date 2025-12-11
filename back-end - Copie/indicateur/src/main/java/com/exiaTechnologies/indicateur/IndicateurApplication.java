package com.exiaTechnologies.indicateur;

import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Arrays;

@EnableScheduling
@SpringBootApplication
public class IndicateurApplication {

	private static final Logger log = LoggerFactory.getLogger(IndicateurApplication.class);

	public static void main(String[] args) {
		// Charger config.env depuis le répertoire courant
		Dotenv dotenv = Dotenv.configure()
				.filename("config.env")  // nom exact
				.directory("E:/projects-exia - Copie/back-end - Copie/indicateur") // chemin du dossier contenant config.env
				.load();

		System.setProperty("DB_USERNAME", dotenv.get("DB_USERNAME"));
		System.setProperty("DB_PASSWORD", dotenv.get("DB_PASSWORD"));
		System.setProperty("FILE_SCANNER_BASE_PATH", dotenv.get("FILE_SCANNER_BASE_PATH"));
		System.setProperty("FILE_SCANNER_PATH_SUFFIX", dotenv.get("FILE_SCANNER_PATH_SUFFIX"));
		//System.setProperty("DB_URL", dotenv.get("DB_URL"));

		SpringApplication app = new SpringApplication(IndicateurApplication.class);
		Environment env = app.run(args).getEnvironment();

		logApplicationStartup(env);
	}

	private static void logApplicationStartup(Environment env) {
		String appName = env.getProperty("spring.application.name", "indicateur");
		String port = env.getProperty("server.port", "8080");
		String[] profiles = env.getActiveProfiles();

		log.info("\n==========================================");
		log.info("✅ Application '{}' démarrée avec succès !", appName);
		log.info("🌐 Port actif        : {}", port);
		log.info("🧩 Profils actifs    : {}", Arrays.toString(profiles));
		log.info("==========================================");
	}
}
