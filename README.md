# SGPA — Système de Gestion Pharmacie Avancé

Application de bureau JavaFX pour la gestion d'une pharmacie. Projet M1 Programmation Orientée Objet — Université Paris-Dauphine.

## Prérequis

- **Java** 17+
- **Maven** 3.8+

## Build & Run

```bash
# Lancer l'application
./run.sh

# Ou manuellement
export DB_URL="jdbc:sqlite:sgpa.db"
mvn clean javafx:run

# Lancer les tests
mvn test

# Compilation seule
mvn compile
```

## Architecture

MVC avec couche service : `model` → `dao` → `service` → `controller` → `view`

```
src/main/java/com/pharmacie/
├── model/              # Entités du domaine
│   └── dao/            # Accès aux données (IDao, AbstractDao)
├── controller/
│   └── service/        # Logique métier (interfaces + implémentations)
│       ├── dto/        # Objets de transfert
│       └── validation/ # Chaîne de responsabilité (CoR)
├── view/
│   ├── dialogs/        # Boîtes de dialogue modales
│   └── components/     # Composants réutilisables, cell renderers
├── util/               # Singletons, helpers, utilitaires
└── exception/          # Exceptions métier
```

## Modules fonctionnels

1. **Gestion des Médicaments** — CRUD complet avec recherche
2. **Gestion des Stocks & Alertes** — Seuils minimums, alertes péremption (< 3 mois)
3. **Gestion des Ventes** — Panier, validation CoR, décrément FIFO, historique
4. **Gestion des Fournisseurs & Commandes** — Commandes, réception, mise à jour stock

## Stack technique

| Composant | Technologie |
|---|---|
| UI | JavaFX 21 + AtlantaFX 2.1 (CupertinoLight) |
| Base de données | SQLite (via JDBC 3.44) |
| Authentification | jBCrypt 0.4 |
| Rapports | OpenPDF 1.3.30 |
| Tests | JUnit 4.13.2 (SQLite in-memory) |

## Identifiants de test

| Login | Mot de passe | Rôle |
|---|---|---|
| `admin` | `admin123` | Pharmacien (accès complet) |
| `preparateur` | `prep123` | Préparateur (ventes et consultation) |
