# Activité Pratique N°4 - CQRS et Event Sourcing avec AXON et Spring Cloud

**Module :** Systèmes Distribués et DevOps 2026
**Réalisé par :** Abdellah Khaiy
**Encadré par :** Pr. Mohamed Youssfi
**Établissement :** ENSET Mohammedia

Application de gestion de comptes bancaires basée sur les patterns **CQRS** et **Event Sourcing**. Elle permet de créer un compte, de l'activer, de le créditer, de le débiter, de modifier son statut, de consulter son relevé et de suivre ses opérations en temps réel.

## Technologies

- Java 21, Spring Boot 3.4.3, Spring Web, Spring Data JPA, Lombok
- Axon Framework 4.10.3 et Axon Server
- PostgreSQL, pgAdmin, Docker Compose
- Project Reactor (Server-Sent Events), SpringDoc OpenAPI (Swagger UI)

## Architecture

```mermaid
flowchart LR
    C[Client REST] -->|POST / PUT| CC[AccountCommandController]
    CC -->|CommandGateway| AG[AccountAggregate]
    AG -->|Événements| AS[(Axon Server<br/>Event Store)]
    AS -->|Événements| EH[AccountEventHandler]
    EH -->|Projection| DB[(PostgreSQL<br/>base de lecture)]
    C -->|GET| QC[AccountQueryController]
    QC -->|QueryGateway| QH[AccountQueryHandler]
    QH --> DB
    EH -->|QueryUpdateEmitter| QC
    QC -->|SSE| C
```

- **Côté commande** : le contrôleur envoie une commande à l'agrégat. Le `@CommandHandler` vérifie les règles métier (fonction de décision) puis publie des événements. Le `@EventSourcingHandler` met à jour l'état (fonction d'évolution).
- **Côté lecture** : `AccountEventHandler` projette les événements dans les tables `account` et `account_operation`. `AccountQueryHandler` répond aux requêtes à partir de cette base.
- **Temps réel** : chaque crédit ou débit est poussé aux clients abonnés au compte concerné.
- **Axon Server** : il stocke les événements et distribue les commandes, les événements et les requêtes via gRPC.

## Structure du projet

```text
src/main/java/org/sid/demoescqrsaxon
├── enums       AccountStatus, OperationType
├── events      AccountCreated, Activated, Credited, Debited, StatusUpdated
├── command
│   ├── aggregates   AccountAggregate
│   ├── commands     Add, Credit, Debit, UpdateAccountStatus
│   ├── controllers  AccountCommandController
│   └── dto
└── query
    ├── controllers  AccountQueryController
    ├── dto
    ├── entities     Account, AccountOperation
    ├── handlers     AccountEventHandler, AccountQueryHandler
    ├── queries      GetAllAccounts, GetAccountStatement, WatchEvent
    └── repositories
```

## Lancement

Prérequis : Java 21 et Docker.

```powershell
docker compose up -d
```

```powershell
.\mvnw.cmd spring-boot:run
```

| Service | URL |
| --- | --- |
| Swagger UI | http://localhost:8066/swagger-ui/index.html |
| Axon Server | http://localhost:8024 |
| pgAdmin | http://localhost:8088 (`admin@admin.com` / `1234`) |
| PostgreSQL | `localhost:5433`, base `es_account_db` (`admin` / `1234`) |

Dans pgAdmin, le serveur PostgreSQL se déclare avec l'hôte `postgres` et le port `5432`.

## Endpoints

| Méthode | URL | Rôle |
| --- | --- | --- |
| POST | `/commands/account/add` | Créer et activer un compte |
| POST | `/commands/account/credit` | Créditer un compte |
| POST | `/commands/account/debit` | Débiter un compte |
| PUT | `/commands/account/updateStatus` | Modifier le statut |
| GET | `/commands/account/events/{accountId}` | Lire les événements du compte |
| GET | `/query/account/all` | Lister les comptes |
| GET | `/query/account/accountStatement/{accountId}` | Consulter le relevé |
| GET | `/query/account/watch/{accountId}` | Suivre les opérations en SSE |

Exemple de création :

```json
{ "initialBalance": 8000, "currency": "MAD" }
```

![Swagger UI](docs/screenshots/swagger-ui.png)

## Scénarios testés

| Scénario | Résultat |
| --- | --- |
| Création avec 8000, débit 1200, crédits 6000 et 4800 | Solde projeté de 17600 |
| Débit supérieur au solde | Rejeté : `Balance not sufficient` |
| Création avec un solde négatif | Rejetée : `Balance must be positive` |
| Crédit sur un compte suspendu | Rejeté : compte non activé |
| Deux clients SSE sur deux comptes | Chacun reçoit uniquement ses opérations |
| Vidage de la base de lecture puis redémarrage | Comptes et soldes reconstruits par replay |

## Remarques

- PostgreSQL est exposé sur le port **5433** car le port 5432 était déjà utilisé sur la machine de développement.
- Tous les messages Axon sont sérialisés en JSON avec Jackson. La liste des comptes passe donc par `AccountsResponseDTO`, afin de conserver le type `Account` à la désérialisation.
- Lors du passage de l'Event Store PostgreSQL à Axon Server, il faut repartir d'une base de lecture vide, car `token_entry` contient les positions de l'ancien Event Store :

```powershell
docker compose down -v
```

Cette commande supprime toutes les données locales du projet.

## Auteur

**Abdellah Khaiy**, étudiant à l'ENSET Mohammedia (Université Hassan II de Casablanca).
Ce projet a été réalisé dans le cadre du module Systèmes Distribués et DevOps, encadré par Pr. Mohamed Youssfi.
