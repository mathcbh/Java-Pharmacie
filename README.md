# Dauphine Pharmacie - Systeme de Gestion Pharmacie Avance (SGPA)

Projet individuel realise dans le cadre du cours **Programmation Objet Avancee** en Master 1 MIAGE a l'Universite Paris-Dauphine (2025-2026).

Application de bureau JavaFX pour informatiser et optimiser la gestion d'une pharmacie : medicaments, stocks, ventes et commandes fournisseurs.

## Table des matieres

- [Fonctionnalites](#fonctionnalites)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Schema de la base de donnees](#schema-de-la-base-de-donnees)
- [Design patterns](#design-patterns)
- [Securite et roles](#securite-et-roles)
- [Tests](#tests)
- [Installation et lancement](#installation-et-lancement)
- [Structure du projet](#structure-du-projet)

## Fonctionnalites

### 1. Gestion des medicaments (Fiche Produit)

CRUD complet des medicaments avec les attributs suivants :

| Attribut | Description |
|---|---|
| ID | Genere automatiquement (auto-increment) |
| Nom commercial | Nom de marque du medicament |
| Principe actif | Molecule active |
| Forme galenique | Comprime, sirop, creme, etc. |
| Dosage | Dosage du medicament |
| Prix public | Modifiable, avec contrainte >= 0 |
| Necessite ordonnance | Booleen controlant la validation a la vente |

### 2. Gestion des stocks et alertes

- **Mise a jour automatique** du stock apres chaque vente (decrementation FIFO par lot) et chaque reception de commande
- **Seuil de stock minimum** configurable par lot de medicament
- **Systeme d'alertes** :
  - Alerte lorsque le stock atteint le seuil minimum
  - Alerte pour les medicaments dont la date de peremption est dans moins de 3 mois
- **Gestion par lot** : chaque entree de stock possede sa propre date de peremption et quantite
- **Statuts de stock** : `OK`, `BAS`, `RUPTURE` (enum `StatutStock`)

### 3. Gestion des ventes (Transaction)

- Enregistrement des ventes avec :
  - ID de vente et date/heure
  - Liste des medicaments vendus avec quantites
  - Calcul automatique du montant total
  - Indication de vente sur ordonnance
- **Validation en chaine** avant chaque vente (Chain of Responsibility) :
  1. Verification de l'ordonnance si requise
  2. Verification de la peremption des lots
  3. Verification de la disponibilite du stock
- **Decrementation FIFO** : consommation des lots les plus anciens (non perimes) en priorite
- Recherche et consultation de l'historique des ventes

### 4. Gestion des fournisseurs et commandes

- CRUD des fournisseurs (nom, contact, adresse)
- Creation, suivi et reception des bons de commande :
  - Statuts : `EN_COURS`, `RECUE`, `ANNULEE` (enum `StatutCommande`)
  - Reception d'une commande avec mise a jour automatique du stock (transactionnelle)
  - Protection contre la reception de commandes annulees

### 5. Gestion des utilisateurs

- CRUD des utilisateurs (pharmaciens et preparateurs)
- Hachage des mots de passe avec BCrypt
- Reinitialisation de mot de passe

### 6. Dashboard

- Tableau de bord avec statistiques : nombre de medicaments, ventes recentes, alertes de stock
- Graphiques de synthese
- Export de rapports en PDF

## Architecture

Le projet suit une architecture **Modele-Vue-Controleur (MVC)** avec une couche service intermediaire :

```
Model  -->  DAO  -->  Service  -->  Controller  -->  View
```

| Couche | Responsabilite |
|---|---|
| **Model** | Entites metier (`Medicament`, `Stock`, `Vente`, `Commande`, `Fournisseur`, `Utilisateur`) et enums (`Role`, `StatutCommande`, `StatutStock`) |
| **DAO** | Acces aux donnees via JDBC. Interface generique `IDao<T>` avec classe abstraite `AbstractDao<T>` et 8 implementations concretes |
| **Service** | Logique metier. `AbstractCrudService<T>` pour le CRUD generique avec verification des permissions. Services specialises pour ventes, commandes, stock, alertes |
| **Controller** | Controleurs JavaFX liant les vues FXML aux services. Operations en base executees sur des threads d'arriere-plan (`ExecutorService`) avec mise a jour UI via `Platform.runLater()` |
| **View** | 8 ecrans FXML + dialogues programmatiques + composants reutilisables (cell renderers, builders, factories) |
| **Exception** | Exceptions metier typees : `DroitsInsuffisantsException`, `StockInsuffisantException`, `MedicamentPerimeException`, `OrdonnanceRequiseException`, `EnregistrementsLiesException` |

## Technologies

| Composant | Technologie | Version |
|---|---|---|
| Langage | Java | 21 |
| Interface graphique | JavaFX | 25 |
| Theme UI | AtlantaFX (CupertinoLight) | 2.1.0 |
| Base de donnees | PostgreSQL | 17 |
| Conteneurisation | Docker Compose | - |
| Hachage mots de passe | BCrypt (jBCrypt) | 0.4 |
| Generation PDF | OpenPDF | 1.3.30 |
| Tests | JUnit 4 + H2 (mode PostgreSQL) | 4.13.2 |
| Build | Maven | - |

## Schema de la base de donnees

La base PostgreSQL comporte 7 tables avec contraintes d'integrite referentielle :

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

9 index sont definis pour optimiser les requetes de recherche et de rapport.

## Design patterns

### MVC (Modele-Vue-Controleur)

Separation stricte entre les entites metier, l'interface utilisateur et la logique de controle. La couche service s'intercale entre le controleur et le DAO pour centraliser la logique metier.

### Chain of Responsibility (Validation des ventes)

Chaine de validation executee avant chaque vente :

```
OrdonnanceHandler  -->  PeremptionHandler  -->  StockHandler
```

- **OrdonnanceHandler** : rejette la vente si le medicament necessite une ordonnance non fournie
- **PeremptionHandler** : rejette la vente si le lot de stock est perime
- **StockHandler** : rejette la vente si le lot a une quantite <= 0

Chaque maillon herite de `ValidationHandler` et passe au suivant via `setSuivant()` (chainage fluent).

### Template Method (CRUD generique)

`AbstractCrudService<T>` fournit les operations CRUD avec verification automatique des permissions (role Pharmacien requis pour creer, modifier, supprimer). Les services specialises etendent cette classe et ajoutent leur logique propre.

### Singleton

`ConnexionUtils` (connexion PostgreSQL) et `SessionUtils` (session utilisateur) utilisent le pattern Singleton pour garantir une instance unique.

### DAO (Data Access Object)

Interface generique `IDao<T>` definissant les operations standard (`creer`, `trouverParId`, `listerTous`, `modifier`, `supprimer`, `aEnregistrementsLies`), implementee par 8 DAOs concrets via la classe abstraite `AbstractDao<T>`.

## Securite et roles

Le systeme definit deux roles avec des droits differents :

| Fonctionnalite | Pharmacien | Preparateur |
|---|:---:|:---:|
| Consulter medicaments / stock | Oui | Oui |
| Effectuer des ventes | Oui | Oui |
| Creer / modifier / supprimer des medicaments | Oui | Non |
| Gerer le stock | Oui | Non |
| Gerer les fournisseurs et commandes | Oui | Non |
| Gerer les utilisateurs | Oui | Non |
| Acceder aux rapports financiers | Oui | Non |

- L'authentification utilise **BCrypt** pour le hachage des mots de passe
- Les verifications de permissions sont centralisees dans `SecuriteUtils.verifierDroitsPharmacien()`
- La suppression d'entites verifie l'absence d'enregistrements lies (`aEnregistrementsLies()`) pour preserver l'integrite referentielle

## Tests

Le projet comprend **298 tests unitaires** (JUnit 4), tous passants, repartis en 26 classes de test :

| Categorie | Classes | Couverture |
|---|---|---|
| DAO | 10 classes | Toutes les operations CRUD, recherches, enregistrements lies |
| Service | 9 classes | Logique metier, permissions, transactions, alertes |
| Validation (CoR) | 3 classes | Chaine de validation complete + chaque maillon isolement |
| Model | 3 classes | Entites, enums, methodes metier |

Les tests s'executent sur une **base H2 en memoire** (mode PostgreSQL) reinitialisee a chaque test via `BaseDaoTest` et `BaseServiceTest`.

```bash
# Lancer tous les tests
mvn test

# Lancer une classe de test specifique
mvn test -Dtest=VenteServiceTest

# Lancer un test specifique
mvn test -Dtest=VenteServiceTest#testCreerVente_Success
```

## Installation et lancement

### Prerequis

- **Java 21** ou superieur
- **Maven** 3.8+
- **Docker** et **Docker Compose** (pour PostgreSQL)

### Lancement rapide

```bash
# 1. Demarrer PostgreSQL
docker compose up -d

# 2. Configurer l'environnement
cp .env.example .env

# 3. Lancer l'application
./run.sh
```

### Lancement manuel

```bash
docker compose up -d
mvn clean javafx:run
```

### Compilation seule

```bash
mvn compile
```

### Commandes Docker

```bash
docker compose up -d          # Demarrer PostgreSQL (schema + donnees)
docker compose down           # Arreter
docker compose down -v        # Arreter + supprimer les donnees (reset complet)
```

### Comptes de test

| Login | Mot de passe | Role |
|---|---|---|
| `admin` | `admin123` | Pharmacien (acces complet) |
| `preparateur` | `prep123` | Preparateur (ventes et consultation) |

## Structure du projet

```
src/
├── main/
│   ├── java/com/pharmacie/
│   │   ├── App.java                          # Point d'entree
│   │   ├── controller/
│   │   │   ├── DashboardController.java      # Tableau de bord
│   │   │   ├── LoginController.java          # Authentification
│   │   │   ├── MedicamentsController.java    # Gestion medicaments
│   │   │   ├── StockController.java          # Gestion stock
│   │   │   ├── VentesController.java         # Gestion ventes
│   │   │   ├── CommandesController.java      # Gestion commandes
│   │   │   ├── FournisseursController.java   # Gestion fournisseurs
│   │   │   ├── UtilisateursController.java   # Gestion utilisateurs
│   │   │   ├── LignesCommandeActions.java    # Interface callback
│   │   │   └── service/
│   │   │       ├── AbstractCrudService.java   # CRUD generique
│   │   │       ├── VenteService.java          # Logique ventes + FIFO
│   │   │       ├── CommandeService.java       # Logique commandes
│   │   │       ├── StockService.java          # Logique stock
│   │   │       ├── AlerteService.java         # Calcul alertes
│   │   │       ├── DashboardService.java      # Donnees dashboard
│   │   │       ├── RapportService.java        # Generation rapports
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
│   │   │       ├── IDao.java                  # Interface generique
│   │   │       ├── AbstractDao.java           # Classe abstraite
│   │   │       ├── ResultSetMapper.java       # Mapping ResultSet
│   │   │       └── [8 DAOs concrets]
│   │   ├── view/
│   │   │   ├── dialogs/                       # Dialogues modaux
│   │   │   └── components/                    # Composants reutilisables
│   │   ├── util/                              # Utilitaires
│   │   └── exception/                         # Exceptions metier
│   └── resources/
│       ├── fxml/                              # 8 ecrans FXML
│       ├── schema.sql                         # Schema de la BDD
│       └── styles/                            # Feuilles CSS
├── test/java/com/pharmacie/                   # 26 classes de test
docker-compose.yml                             # PostgreSQL containerise
docker/init/02-data.sql                        # Donnees initiales
```
