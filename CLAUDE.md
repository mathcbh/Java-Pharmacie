# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**SGPA** (Système de Gestion Pharmacie Avancé) — a JavaFX desktop pharmacy management application. **M1 university project** (Programmation Orientée Objet), individual work. Deadline: 18/02/2026. All code, comments, and domain terms are in **French**.

## Specification (Projet_MA_2025_2026.pdf)

The project must implement 4 functional modules:

### 1. Gestion des Médicaments (CRUD)
Attributes: ID (auto), Nom Commercial, Principe Actif, Forme Galénique, Dosage, Prix Public, Nécessite Ordonnance (bool), Date de Péremption.

### 2. Gestion des Stocks et Alertes
- Auto stock update after each sale and order reception.
- Minimum stock threshold per medication.
- Alerts: low stock (at threshold) and near expiration (< 3 months).

### 3. Gestion des Ventes (Transaction)
- Sale recording: ID, Date/Heure, list of medications with quantities, auto total, ordonnance flag.
- Search and history consultation.

### 4. Gestion des Fournisseurs et Commandes
- Supplier management (Nom, Contact, Adresse).
- Order creation for low-stock products, tracking, and reception (updates stock).

### Roles & Permissions
- **Pharmacien (Admin)**: Full access — CRUD, user management, financial reports.
- **Préparateur/Vendeur**: Sales and stock consultation only.

### Bonus Features (Pistes d'Amélioration)
- **ML prediction**: Suggest orders based on sales history (planned, not yet implemented).
- **Financial reports**: Monthly sales, margins, PDF/Excel export (OpenPDF 1.3.30 is included).

### Spec Deviations
- Spec recommends **MySQL/PostgreSQL** but project uses **SQLite** (simpler for desktop app).
- Project adds a **service layer** between controller and DAO (not in spec but good practice).

## Build & Run

```bash
# Run the application (sets DB_URL env var and launches via Maven)
./run.sh

# Or manually:
export DB_URL="jdbc:sqlite:sgpa.db"
mvn clean javafx:run

# Run all tests
mvn test

# Run a single test class
mvn test -Dtest=MedicamentDaoTest

# Run a single test method
mvn test -Dtest=VenteServiceTest#testCreerVenteSucces

# Compile only
mvn compile
```

Java 17+ required. Maven project using `javafx-maven-plugin` with main class `com.pharmacie.App`.

## Architecture

MVC pattern with service layer: `model` → `dao` → `service` → `controller` → `view`

### Layers

- **`model/`** — Domain entities extending `AbstractEntity` (provides `id`, `equals`, `hashCode`). `Utilisateur` has two subtypes: `Pharmacien` and `Preparateur` (role-based polymorphism, no separate DB tables). `Role` and `StatutCommande` enums enforce valid values.
- **`model/dao/`** — Data access implementing `IDao<T>` (CRUD interface). `ResultSetMapper` maps `ResultSet` rows to model objects. All DAOs use `DatabaseConnection.getInstance().getConnexion()`.
- **`controller/service/`** — Business logic layer. Services instantiate their own DAOs. Permission checks use `SecurityUtils.verifierDroitsPharmacien(contexte)`. `VenteService` uses explicit JDBC transactions (`setAutoCommit(false)` / `commit` / `rollback`). Stock decrement uses FIFO strategy.
- **`controller/service/validation/`** — Chain of Responsibility pattern for sale validation: `OrdonnanceHandler` → `PeremptionHandler` → `StockHandler`. Used by `VenteService.validerPanier()` to validate each stock lot. `StockHandler` only rejects lots with quantity ≤ 0; aggregate quantity check is done in `validerPanier()`.
- **`controller/service/dto/`** — DTOs (`LigneVenteDto`, `LigneCommandeDto`, `VenteResultat`) for passing data between UI and service layer.
- **`controller/`** — JavaFX controllers bound to FXML files. All controllers use `ExecutorService` (daemon thread pools) for background DB operations with `Platform.runLater()` for UI updates. Controllers hide CRUD buttons for non-Pharmacien users via `setupPermissions()`.
- **`view/dialogs/`** — Modal dialog classes (`CommandeDialog`, `ReceptionDialog`, `FournisseurDialog`, `MedicamentDialog`, `StockDialog`, `UtilisateurDialog`, `PasswordResetDialog`, `VenteDetailsDialog`, `LignesCommandeDialog`, `LigneCommandeEditDialog`). Dialogs collect user input and return data to controllers; they never call services directly.
- **`view/components/`** — Reusable JavaFX components (`NavBar`, `Drawer`, `AlertBanner`, `StatCard`, `Widget`, `DashboardTile`, `WidgetCard`, `ProgressItem`), cell factories (`CurrencyCellFactory`, `DateCellFactory`, `BooleanOuiNonCellFactory`, `DoubleClickRowFactory`, `NestedPropertyCellFactory`, `JoursPeremptionCellFactory`, `DatePeremptionCell`, `StockStatusCellFactory`, `StatutCommandeCell`, `StatutStockCell`, `RoleCell`, `ActionButtonCell`, `MedicamentListCell`), and UI helpers (`DashboardContentBuilder`, `MenuHelper`, `PermissionHelper`).
- **`util/`** — `DatabaseConnection` (singleton), `DatabaseInitializer` (auto-creates schema + seed data on first run), `SessionManager` (singleton tracking logged-in user), `SecurityUtils` (centralized permission checks), `PasswordUtils` (BCrypt), `ChartFactory`, `TableViewHelper`, `AlertUtils`, `ScrollUtils`, `Icons`.
- **`exception/`** — Domain exceptions: `StockInsuffisantException`, `MedicamentPerimeException`, `OrdonnanceRequiseException`, `AuthentificationException`, `DroitsInsuffisantsException`, `EnregistrementsLiesException`.

### Key Design Patterns

- **Chain of Responsibility**: `VenteService.creerChaineValidation()` chains `OrdonnanceHandler → PeremptionHandler → StockHandler`. Each handler validates one concern per stock lot, then delegates to the next. The chain is invoked per-lot in `validerPanier()`.
- **SecurityUtils**: `SecurityUtils.verifierDroitsPharmacien(String contexte)` is the single place for permission checks. All services delegate to it instead of duplicating the logic.
- **Enums**: `Role` (PHARMACIEN, PREPARATEUR) and `StatutCommande` (EN_COURS, RECUE, ANNULEE) are validated in model setters via `valueOf()`.
- **AlerteService**: Uses a dedicated `monitor` object with `synchronized(monitor)` blocks + `wait()/notifyAll()` for thread-safe alert calculation. `attendreCalcul()` encapsulates the wait loop with spurious wakeup protection. `DashboardController` calls `attendreCalcul()` instead of manually waiting.

### Database

SQLite with schema in `src/main/resources/schema.sql`. Tables: `utilisateur`, `medicament`, `stock`, `fournisseur`, `commande`, `ligne_commande`, `vente`, `ligne_vente`.

- Connection URL from `DB_URL` env var, defaults to `jdbc:sqlite:pharmacie.db`
- `run.sh` sets `DB_URL=jdbc:sqlite:sgpa.db`
- `DatabaseInitializer` auto-creates tables and seed data if DB is empty

### UI

JavaFX + AtlantaFX (CupertinoLight theme). FXML files in `src/main/resources/fxml/` (login, dashboard, medicaments, ventes, stock, commandes, fournisseurs, utilisateurs). CSS in `src/main/resources/css/dashboard.css`.

### Testing

JUnit 4. Tests use an in-memory SQLite database (`jdbc:sqlite::memory:`).

- **`BaseDaoTest`** — Base class for DAO tests. Resets `DatabaseConnection` singleton, injects in-memory connection, loads `schema.sql`.
- **`BaseServiceTest`** — Extends `BaseDaoTest`, adds `SessionManager` reset and helpers `connecterPharmacien()` / `connecterPreparateur()` for role-based test setup.

### Key Singletons

Both `DatabaseConnection` and `SessionManager` provide `resetForTesting()` and/or `setConnexionForTesting()` methods for test isolation. These must NOT be used in production code.

### Threading

- All controllers use `ExecutorService` with daemon `ThreadFactory` (anonymous inner classes, no lambdas) for DB operations. Pool sizes: DashboardController=3, VentesController=2, all others=1.
- CRUD handlers disable their button before `executor.execute()` and re-enable in `Platform.runLater()` to prevent double-clicks.
- `VentesController.handleValidateSale()` demonstrates `Thread` + `join()`: Thread A runs `creerVente()`, Thread B calls `join()` then `Platform.runLater()`.
- `CommandesController.handleReceptionner()` uses a 3-phase pattern: background load → FX thread dialog → background service call.
- `ReceptionDialog` returns `List<LigneCommandeDto>` (data only); the controller handles the service call in background.

### Important Gotchas

- `SimpleDateFormat` instances must be local (not static fields) for thread-safety. DAOs use `FORMAT_DATE_PATTERN` string constants and create local instances.
- When changing `StockHandler` behavior, update ALL tests including chain tests in `OrdonnanceHandlerTest`.
- `Commande.setStatut()` validates via `StatutCommande.valueOf()` — only `EN_COURS`, `RECUE`, `ANNULEE` are accepted.
- `Utilisateur.setRole()` validates via `Role.valueOf()` — only `PHARMACIEN`, `PREPARATEUR` are accepted.

## Dependencies

- JavaFX 21.0.2 (controls + fxml)
- AtlantaFX 2.1.0 (UI theme)
- SQLite JDBC 3.44.1.0
- jBCrypt 0.4 (password hashing)
- OpenPDF 1.3.30 (PDF report generation)
- JUnit 4.13.2
