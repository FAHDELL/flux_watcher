# Flux Watch

Plateforme de supervision et d'analyse de flux de fichiers permettant le suivi en temps réel des répertoires métiers, la collecte des métadonnées, la visualisation des indicateurs et la sécurisation des accès via Keycloak.

---

## Architecture Globale

```mermaid
flowchart LR

U[Utilisateur]

FE[Angular 20 Frontend]

KC[Keycloak IAM]

API[Spring Boot API]

DB[(MySQL FluxWatch)]

IAMDB[(MySQL IAM)]

SMB[Partages SMB]

U --> FE

FE -->|OAuth2 Login| KC

KC --> IAMDB

FE -->|JWT| API

API --> DB

API --> SMB

API -->|Validation JWT| KC
```

---

## Présentation

Flux Watch est une solution permettant :

- La surveillance de répertoires réseau
- Le suivi des flux entrants
- L'analyse des métadonnées
- La visualisation des indicateurs métier
- La génération de tableaux de bord
- La sécurisation des accès utilisateurs

---

# Architecture Technique

## Frontend

Technologies utilisées :

| Technologie | Version |
|------------|----------|
| Angular | 20 |
| TypeScript | Latest |
| RxJS | Latest |
| Tailwind CSS | Latest |
| Chart.js | Latest |

Port :

```text
4200
```

Fonctionnalités :

- Authentification Keycloak
- Gestion JWT
- Dashboards
- Visualisation graphique
- Consommation des APIs REST
- Gestion des rôles

---

## Backend

Technologies utilisées :

| Technologie | Version |
|------------|----------|
| Java | 17 |
| Spring Boot | 3.x |
| Spring Data JPA | ✓ |
| Spring Security | ✓ |
| Hibernate | ✓ |
| Maven | ✓ |

Port :

```text
8787
```

Architecture logique :

```text
Presentation Layer
       │
       ▼
Business Logic Layer
       │
       ▼
Repository Layer
       │
       ▼
MySQL
```

Responsabilités :

### Presentation Layer

- Contrôleurs REST
- Validation des requêtes
- Gestion des réponses HTTP

### Business Logic Layer

- Traitements métier
- Calcul des indicateurs
- Gestion des scans
- Analyse des métadonnées

### Repository Layer

- Accès aux données
- Requêtes JPA
- Persistance MySQL

---

# Authentification et Sécurité

Flux Watch utilise Keycloak comme fournisseur d'identité.

## Fonctionnement

1. L'utilisateur accède à l'application Angular
2. Redirection vers Keycloak
3. Authentification OAuth2/OIDC
4. Génération d'un JWT
5. Transmission du JWT au Backend
6. Validation du token
7. Autorisation des accès

---

## Serveur IAM

Technologie :

```text
Keycloak 26.4
```

Protocoles :

- OAuth 2.0
- OpenID Connect
- JWT
- SSO

Port :

```text
8080
```

---

# Surveillance des Flux

Le moteur de surveillance analyse périodiquement les répertoires SMB.

Répertoires surveillés :

```text
10.1.1.92/V5work
10.1.1.92/V5work
10.132.25/echanges
```

Mode de fonctionnement :

```text
Scan automatique toutes les 60 secondes
```

Actions réalisées :

- Détection de nouveaux fichiers
- Lecture des métadonnées
- Analyse des flux
- Mise à jour des indicateurs
- Historisation

---

# Base de Données

## Base Flux Watch

Stocke :

- Indicateurs
- Métadonnées
- Historique des flux
- Résultats des scans

Port :

```text
3306
```

---

## Base IAM

Utilisée par Keycloak.

Stocke :

- Utilisateurs
- Rôles
- Groupes
- Sessions

Port :

```text
3306
```

---

# Flux de Données

```mermaid
sequenceDiagram

participant User
participant Angular
participant Keycloak
participant API
participant SMB
participant MySQL

User->>Angular: Accès application

Angular->>Keycloak: Login

Keycloak-->>Angular: JWT

Angular->>API: Requête REST + JWT

API->>Keycloak: Validation JWT

API->>SMB: Scan dossiers

SMB-->>API: Métadonnées

API->>MySQL: Sauvegarde

API-->>Angular: Données Dashboard
```

---

# Installation

## Prérequis

- Java 17+
- Maven 3.9+
- Node.js 22+
- Angular CLI
- MySQL 8+
- Keycloak 26+

---

## Backend

```bash
cd back-end/indicateur

mvn clean install

mvn spring-boot:run
```

---

## Frontend

```bash
cd front-end

npm install

ng serve
```

Application disponible :

```text
http://localhost:4200
```

---

# Configuration

## Variables Backend

```properties
DB_URL=
DB_USERNAME=
DB_PASSWORD=

KEYCLOAK_ISSUER_URI=
KEYCLOAK_JWK_URI=

FILE_SCANNER_BASE_PATH=
FILE_SCANNER_PATH_SUFFIX=
```

---

# Monitoring

Endpoints disponibles :

```text
/actuator/health

/actuator/info

/actuator/metrics

/actuator/prometheus
```

---

# Structure du Projet

```text
flux_watcher
│
├── front-end
│   ├── src
│   ├── app
│   ├── services
│   ├── guards
│   ├── pages
│   └── components
│
├── back-end
│   └── indicateur
│       ├── controller
│       ├── service
│       ├── repository
│       ├── entity
│       ├── security
│       └── scheduler
│
└── documentation
```

---

# Fonctionnalités Principales

- Authentification SSO
- Gestion des rôles
- Dashboard temps réel
- Surveillance SMB
- Historisation des flux
- Analyse des métadonnées
- API REST sécurisées
- Monitoring applicatif

---

# Roadmap

- Notifications Email
- Notifications Teams
- Export Excel
- Export PDF
- Alertes temps réel
- Gestion multi-sites
- Monitoring Prometheus/Grafana
- Conteneurisation Docker

---

# Auteur

**Fahd Ellahia**

GitHub :
https://github.com/FAHDELL
