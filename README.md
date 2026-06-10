# Flux Watcher

## 📋 Présentation

Flux Watcher est une application de supervision et de suivi des flux de fichiers développée avec Spring Boot.

L'application permet de surveiller des répertoires locaux ou réseaux, d'analyser les flux entrants, de produire des indicateurs de suivi et d'exposer des informations de monitoring pour les équipes d'exploitation.

Elle est conçue pour fonctionner dans des environnements de production avec :

- Authentification sécurisée via Keycloak
- Base de données MySQL
- Journalisation centralisée
- Monitoring Actuator
- Configuration externalisée

---

## 🚀 Fonctionnalités

### Surveillance des flux

- Scan automatique de répertoires
- Détection de fichiers entrants
- Analyse des flux de production
- Génération d'indicateurs de suivi

### Sécurité

- Authentification OAuth2 / JWT
- Intégration Keycloak
- Protection des API REST
- Gestion CORS configurable

### Monitoring

- Endpoints Actuator
- Health Checks
- Métriques JVM
- Métriques système
- Support Prometheus

### Base de données

- Persistance via JPA / Hibernate
- Compatible MySQL
- Pool de connexions HikariCP

### Exploitation

- Logs applicatifs
- Rotation automatique des logs
- Configuration par variables d'environnement
- Arrêt gracieux de l'application

---

## 🏗️ Architecture

```text
flux_watcher
│
├── back-end
│   └── indicateur
│       ├── src/main/java
│       │   ├── controllers
│       │   ├── services
│       │   ├── repositories
│       │   ├── entities
│       │   ├── security
│       │   └── exceptions
│       │
│       └── src/main/resources
│           └── application.properties
│
└── documentation
```

---

## 🛠️ Technologies utilisées

| Technologie | Version |
|------------|----------|
| Java | 17 |
| Spring Boot | 3.x |
| Spring Data JPA | ✓ |
| Spring Security | ✓ |
| OAuth2 Resource Server | ✓ |
| MySQL | ✓ |
| HikariCP | ✓ |
| Maven | ✓ |
| Keycloak | ✓ |
| Actuator | ✓ |

---

## 📦 Installation

### Prérequis

- Java 17+
- Maven 3.9+
- MySQL 8+
- Keycloak

### Clonage

```bash
git clone https://github.com/FAHDELL/flux_watcher.git

cd flux_watcher/back-end/indicateur
```

### Compilation

```bash
mvn clean install
```

### Lancement

```bash
mvn spring-boot:run
```

ou

```bash
java -jar target/indicateur.jar
```

---

## ⚙️ Configuration

L'application utilise des variables d'environnement afin d'éviter le stockage de secrets dans le code.

### Base de données

```bash
export DB_URL=jdbc:mysql://localhost:3306/indicateur_db
export DB_USERNAME=root
export DB_PASSWORD=secret
```

### Keycloak

```bash
export KEYCLOAK_ISSUER_URI=http://localhost:8080/realms/exia-realms

export KEYCLOAK_JWK_URI=http://localhost:8080/realms/exia-realms/protocol/openid-connect/certs
```

### Scanner de fichiers

```bash
export FILE_SCANNER_BASE_PATH=/data/flux

export FILE_SCANNER_PATH_SUFFIX=/incoming
```

### CORS

```bash
export ALLOWED_ORIGINS=http://localhost:4200
```

---

## 🔐 Sécurité

L'application est configurée comme Resource Server OAuth2.

Les jetons JWT sont validés via Keycloak.

Fonctionnalités :

- Validation JWT
- Vérification du Realm
- Gestion des audiences
- Contrôle des accès API

---

## 📊 Monitoring

### Health Check

```http
GET /actuator/health
```

### Informations

```http
GET /actuator/info
```

### Métriques

```http
GET /actuator/metrics
```

### Prometheus

```http
GET /actuator/prometheus
```

---

## 📝 Journalisation

Les logs sont enregistrés dans :

```text
logs/indicateur.log
```

Caractéristiques :

- Rotation automatique
- Taille maximale configurable
- Conservation historique
- Niveau configurable par variable d'environnement

---

## 🌍 Variables d'environnement principales

| Variable | Description |
|-----------|-------------|
| DB_URL | URL MySQL |
| DB_USERNAME | Utilisateur MySQL |
| DB_PASSWORD | Mot de passe MySQL |
| KEYCLOAK_ISSUER_URI | Realm Keycloak |
| KEYCLOAK_JWK_URI | Endpoint JWK |
| FILE_SCANNER_BASE_PATH | Répertoire surveillé |
| FILE_SCANNER_PATH_SUFFIX | Sous-répertoire |
| ALLOWED_ORIGINS | CORS |
| SERVER_PORT | Port d'écoute |
| LOG_LEVEL_APP | Niveau de logs |

---

## 🔄 Cycle de fonctionnement

```text
Répertoire surveillé
          │
          ▼
   File Scanner
          │
          ▼
 Analyse des flux
          │
          ▼
 Base MySQL
          │
          ▼
 API REST
          │
          ▼
 Dashboard / Consommateur
```

---

## 🚀 Déploiement

### Production

Recommandations :

- Utiliser HTTPS
- Déployer derrière un reverse proxy
- Utiliser des secrets Kubernetes ou Vault
- Restreindre les endpoints Actuator
- Configurer Prometheus et Grafana

---

## 🤝 Contribution

1. Fork du projet
2. Création d'une branche

```bash
git checkout -b feature/ma-feature
```

3. Commit

```bash
git commit -m "Ajout d'une nouvelle fonctionnalité"
```

4. Push

```bash
git push origin feature/ma-feature
```

5. Pull Request

---

## 📄 Licence

Projet développé par Exia Technologies.

Tous droits réservés.

---

## 👨‍💻 Auteur

**FAHDELL**

GitHub : https://github.com/FAHDELL
