# Dauphine Pharmacie - Système de Gestion Pharmacie Avancé (SGPA)

Projet individuel réalisé dans le cadre du cours **Programmation Objet Avancée** en Master 1 MIAGE à l'Université Paris-Dauphine (2025-2026).

Application de bureau JavaFX pour informatiser et optimiser la gestion d'une pharmacie : médicaments, stocks, ventes et commandes fournisseurs.

## Table des matières

- [Fonctionnalités](#fonctionnalités)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Schéma de la base de données](#schéma-de-la-base-de-données)
- [Design patterns](#design-patterns)
- [Sécurité et rôles](#sécurité-et-rôles)
- [Tests](#tests)
- [Installation et lancement](#installation-et-lancement)
- [Structure du projet](#structure-du-projet)

## Fonctionnalités

### 1. Gestion des médicaments (Fiche Produit)

CRUD complet des médicaments avec les attributs suivants :

| Attribut | Description |
|---|---|
| ID | Généré automatiquement (auto-increment) |
| Nom commercial | Nom de marque du médicament |
| Principe actif | Molécule active |
| Forme galénique | Comprimé, sirop, crème, etc. |
| Dosage | Dosage du médicament |
| Prix public | Modifiable, avec contrainte >= 0 |
| Nécessite ordonnance | Booléen contrôlant la validation à la vente |

### 2. Gestion des stocks et alertes

- **Mise à jour automatique** du stock après chaque vente (décrémentation FIFO par lot) et chaque réception de commande
- **Seuil de stock minimum** configurable par lot de médicament
- **Système d'alertes** :
  - Alerte lorsque le stock atteint le seuil minimum
  - Alerte pour les médicaments dont la date de péremption est dans moins de 3 mois
- **Gestion par lot** : chaque entrée de stock possède sa propre date de péremption et quantité
- **Statuts de stock** : `OK`, `BAS`, `RUPTURE` (enum `StatutStock`)

### 3. Gestion des ventes (Transaction)

- Enregistrement des ventes avec :
  - ID de vente et date/heure
  - Liste des médicaments vendus avec quantités
  - Calcul automatique du montant total
  - Indication de vente sur ordonnance
- **Validation en chaîne** avant chaque vente (Chain of Responsibility) :
  1. Vérification de l'ordonnance si requise
  2. Vérification de la péremption des lots
  3. Vérification de la disponibilité du stock
- **Décrémentation FIFO** : consommation des lots les plus anciens (non périmés) en priorité
- Recherche et consultation de l'historique des ventes

### 4. Gestion des fournisseurs et commandes

- CRUD des fournisseurs (nom, contact, adresse)
- Création, suivi et réception des bons de commande :
  - Statuts : `EN_COURS`, `RECUE`, `ANNULEE` (enum `StatutCommande`)
  - Réception d'une commande avec mise à jour automatique du stock (transactionnelle)
  - Protection contre la réception de commandes annulées

### 5. Gestion des utilisateurs

- CRUD des utilisateurs (pharmaciens et préparateurs)
- Hachage des mots de passe avec BCrypt
- Réinitialisation de mot de passe

### 6. Dashboard

- Tableau de bord avec statistiques : nombre de médicaments, ventes récentes, alertes de stock
- Graphiques de synthèse
- Export de rapports en PDF

## Architecture

Le projet suit une architecture **Modèle-Vue-Contrôleur (MVC)** avec une couche service intermédiaire :

```
Model  -->  DAO  -->  Service  -->  Controller  -->  View
```

| Couche | Responsabilité |
|---|---|
| **Model** | Entités métier (`Medicament`, `Stock`, `Vente`, `Commande`, `Fournisseur`, `Utilisateur`) et enums (`Role`, `StatutCommande`, `StatutStock`) |
| **DAO** | Accès aux données via JDBC. Interface générique `IDao<T>` avec classe abstraite `AbstractDao<T>` et 8 implémentations concrètes |
| **Service** | Logique métier. `AbstractCrudService<T>` pour le CRUD générique avec vérification des permissions. Services spécialisés pour ventes, commandes, stock, alertes |
| **Controller** | Contrôleurs JavaFX liant les vues FXML aux services. Opérations en base exécutées sur des threads d'arrière-plan (`ExecutorService`) avec mise à jour UI via `Platform.runLater()` |
| **View** | 8 écrans FXML + dialogues programmatiques + composants réutilisables (cell renderers, builders, factories) |
| **Exception** | Exceptions métier typées : `DroitsInsuffisantsException`, `StockInsuffisantException`, `MedicamentPerimeException`, `OrdonnanceRequiseException`, `EnregistrementsLiesException` |

## Technologies

| Composant | Technologie | Version |
|---|---|---|
| Langage | Java | 21 |
| Interface graphique | JavaFX | 25 |
| Thème UI | AtlantaFX (CupertinoLight) | 2.1.0 |
| Base de données | PostgreSQL | 17 |
| Conteneurisation | Docker Compose | - |
| Hachage mots de passe | BCrypt (jBCrypt) | 0.4 |
| Génération PDF | OpenPDF | 1.3.30 |
| Tests | JUnit 4 + H2 (mode PostgreSQL) | 4.13.2 |
| Build | Maven | - |

## Schéma de la base de données

La base PostgreSQL comporte 7 tables avec contraintes d'intégrité référentielle :

```
utilisateur          medicament            fournisseur
+-----------+        +-----------+         +-----------+
| id (PK)   |        | id (PK)   |         | id (PK)   |
| login (U) |        | nom_comm. |         | nom       |
| pwd_hash  |        | principe  |         | contact   |
| nom       |        | forme     |         | adresse   |
| prenom    |        | dosage    |         +-----------+
| role      |        | prix      |               |
+-----------+        | ordonnance|               |
                     +-----------+               |
                      |    |    |                 |
              +-------+    |    +-------+        |
              |             |           |        |
         stock |        ligne_vente  ligne_commande
   +-----------+     +-----------+   +-----------+
   | id (PK)   |     | id (PK)   |   | id (PK)   |
   | med_id(FK)|     | vente_id  |   | cmd_id(FK)|
   | quantite  |     | med_id(FK)|   | med_id(FK)|
   | seuil_min |     | quantite  |   | quantite  |
   | date_per. |     | prix_unit.|   | prix_achat|
   +-----------+     | sous_total|   +-----------+
                     +-----------+         |
                          |                |
                     vente |          commande
                  +-----------+    +-----------+
                  | id (PK)   |    | id (PK)   |
                  | date_heure|    | fourn.(FK)|
                  | montant   |    | date_cmd  |
                  | ordonnance|    | date_rec  |
                  +-----------+    | statut    |
                                   +-----------+
```

9 index sont définis pour optimiser les requêtes de recherche et de rapport.

## Design patterns

### MVC (Modèle-Vue-Contrôleur)

Séparation stricte entre les entités métier, l'interface utilisateur et la logique de contrôle. La couche service s'intercale entre le contrôleur et le DAO pour centraliser la logique métier.

### Chain of Responsibility (Validation des ventes)

Chaîne de validation exécutée avant chaque vente :

```
OrdonnanceHandler  -->  PeremptionHandler  -->  StockHandler
```

- **OrdonnanceHandler** : rejette la vente si le médicament nécessite une ordonnance non fournie
- **PeremptionHandler** : rejette la vente si le lot de stock est périmé
- **StockHandler** : rejette la vente si le lot a une quantité <= 0

Chaque maillon hérite de `ValidationHandler` et passe au suivant via `setSuivant()` (chaînage fluent).

### Template Method (CRUD générique)

`AbstractCrudService<T>` fournit les opérations CRUD avec vérification automatique des permissions (rôle Pharmacien requis pour créer, modifier, supprimer). Les services spécialisés étendent cette classe et ajoutent leur logique propre.

### Singleton

`ConnexionUtils` (connexion PostgreSQL) et `SessionUtils` (session utilisateur) utilisent le pattern Singleton pour garantir une instance unique.

### DAO (Data Access Object)

Interface générique `IDao<T>` définissant les opérations standard (`creer`, `trouverParId`, `listerTous`, `modifier`, `supprimer`, `aEnregistrementsLies`), implémentée par 8 DAOs concrets via la classe abstraite `AbstractDao<T>`.

## Sécurité et rôles

Le système définit deux rôles avec des droits différents :

| Fonctionnalité | Pharmacien | Préparateur |
|---|:---:|:---:|
| Consulter médicaments / stock | Oui | Oui |
| Effectuer des ventes | Oui | Oui |
| Créer / modifier / supprimer des médicaments | Oui | Non |
| Gérer le stock | Oui | Non |
| Gérer les fournisseurs et commandes | Oui | Non |
| Gérer les utilisateurs | Oui | Non |
| Accéder aux rapports financiers | Oui | Non |

- L'authentification utilise **BCrypt** pour le hachage des mots de passe
- Les vérifications de permissions sont centralisées dans `SecuriteUtils.verifierDroitsPharmacien()`
- La suppression d'entités vérifie l'absence d'enregistrements liés (`aEnregistrementsLies()`) pour préserver l'intégrité référentielle

## Tests

Le projet comprend **298 tests unitaires** (JUnit 4), tous passants, répartis en 26 classes de test :

| Catégorie | Classes | Couverture |
|---|---|---|
| DAO | 10 classes | Toutes les opérations CRUD, recherches, enregistrements liés |
| Service | 9 classes | Logique métier, permissions, transactions, alertes |
| Validation (CoR) | 3 classes | Chaîne de validation complète + chaque maillon isolément |
| Model | 3 classes | Entités, enums, méthodes métier |

Les tests s'exécutent sur une **base H2 en mémoire** (mode PostgreSQL) réinitialisée à chaque test via `BaseDaoTest` et `BaseServiceTest`.

```bash
# Lancer tous les tests
mvn test

# Lancer une classe de test spécifique
mvn test -Dtest=VenteServiceTest

# Lancer un test spécifique
mvn test -Dtest=VenteServiceTest#testCreerVente_Success
```

## Installation et lancement

### Prérequis

- **Java 21** ou supérieur
- **Maven** 3.8+
- **PostgreSQL 17** (via Docker ou installation native, voir ci-dessous)

### Option A : PostgreSQL via Docker (recommandé)

Fonctionne sur **macOS**, **Linux** et **Windows** (nécessite [Docker Desktop](https://www.docker.com/products/docker-desktop/) avec WSL2 sur Windows).

```bash
# 1. Démarrer PostgreSQL
docker compose up -d

# 2. Configurer l'environnement
cp .env.example .env

# 3. Lancer l'application
mvn clean javafx:run
```

#### Commandes Docker utiles

```bash
docker compose up -d          # Démarrer PostgreSQL (schéma + données)
docker compose down           # Arrêter
docker compose down -v        # Arrêter + supprimer les données (reset complet)
```

### Option B : PostgreSQL natif (sans Docker)

Pour les environnements où Docker n'est pas disponible (notamment **Windows** sans WSL2).

1. **Installer PostgreSQL 17+** depuis [postgresql.org](https://www.postgresql.org/download/)
2. **Créer la base de données** et importer le schéma :

   **Sur Windows** :
   ```powershell
   .\setup-db-windows.ps1
   ```
   Le script crée la base de données sur le port 5433, importe le schéma et les données, et génère le fichier `.env`.

   **Sur Linux/macOS (manuel)** :
   ```bash
   createdb -U postgres sgpa
   psql -U postgres -d sgpa -f src/main/resources/schema.sql
   psql -U postgres -d sgpa -f docker/init/02-data.sql
   ```
   Puis créer le fichier `.env` :
   ```
   DB_URL=jdbc:postgresql://localhost:5432/sgpa
   DB_USER=postgres
   DB_PASSWORD=votre_mot_de_passe
   ```
3. **Lancer l'application** :
   ```bash
   mvn clean javafx:run
   ```

### Compilation seule

```bash
mvn compile
```

### Comptes de test

| Login | Mot de passe | Rôle |
|---|---|---|
| `admin` | `admin123` | Pharmacien (accès complet) |
| `preparateur` | `prep123` | Préparateur (ventes et consultation) |

## Structure du projet

```
src/
├── main/
│   ├── java/com/pharmacie/
│   │   ├── App.java                          # Point d'entrée
│   │   ├── controller/
│   │   │   ├── DashboardController.java      # Tableau de bord
│   │   │   ├── LoginController.java          # Authentification
│   │   │   ├── MedicamentsController.java    # Gestion médicaments
│   │   │   ├── StockController.java          # Gestion stock
│   │   │   ├── VentesController.java         # Gestion ventes
│   │   │   ├── CommandesController.java      # Gestion commandes
│   │   │   ├── FournisseursController.java   # Gestion fournisseurs
│   │   │   ├── UtilisateursController.java   # Gestion utilisateurs
│   │   │   ├── LignesCommandeActions.java    # Interface callback
│   │   │   └── service/
│   │   │       ├── AbstractCrudService.java   # CRUD générique
│   │   │       ├── VenteService.java          # Logique ventes + FIFO
│   │   │       ├── CommandeService.java       # Logique commandes
│   │   │       ├── StockService.java          # Logique stock
│   │   │       ├── AlerteService.java         # Calcul alertes
│   │   │       ├── DashboardService.java      # Données dashboard
│   │   │       ├── RapportService.java        # Génération rapports
│   │   │       ├── AuthentificationService.java
│   │   │       ├── MedicamentService.java
│   │   │       ├── FournisseurService.java
│   │   │       ├── UtilisateurService.java
│   │   │       ├── dto/                       # Objets de transfert
│   │   │       └── validation/                # Chain of Responsibility
│   │   │           ├── ValidationHandler.java
│   │   │           ├── OrdonnanceHandler.java
│   │   │           ├── PeremptionHandler.java
│   │   │           └── StockHandler.java
│   │   ├── model/
│   │   │   ├── AbstractEntity.java
│   │   │   ├── Medicament.java
│   │   │   ├── Stock.java
│   │   │   ├── Vente.java / LigneVente.java
│   │   │   ├── Commande.java / LigneCommande.java
│   │   │   ├── Fournisseur.java
│   │   │   ├── Utilisateur.java / Pharmacien.java / Preparateur.java
│   │   │   ├── Role.java / StatutCommande.java / StatutStock.java
│   │   │   ├── SecurityContext.java
│   │   │   └── dao/
│   │   │       ├── IDao.java                  # Interface générique
│   │   │       ├── AbstractDao.java           # Classe abstraite
│   │   │       ├── ResultSetMapper.java       # Mapping ResultSet
│   │   │       └── [8 DAOs concrets]
│   │   ├── view/
│   │   │   ├── dialogs/                       # Dialogues modaux
│   │   │   └── components/                    # Composants réutilisables
│   │   ├── util/                              # Utilitaires
│   │   └── exception/                         # Exceptions métier
│   └── resources/
│       ├── fxml/                              # 8 écrans FXML
│       ├── schema.sql                         # Schéma de la BDD
│       └── styles/                            # Feuilles CSS
├── test/java/com/pharmacie/                   # 26 classes de test
docker-compose.yml                             # PostgreSQL conteneurisé
docker/init/02-data.sql                        # Données initiales
```
