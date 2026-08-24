# data-analyst-agent

Agent IA qui répond en langage naturel à des questions sur une base de données (Chinook), en générant et exécutant des requêtes SQL en lecture seule.

## Stack

- **Application / IA** : Spring Boot, Spring AI, Flyway, Actuator
- **Données / infra** : PostgreSQL, Docker Compose

## Architecture

Deux couches :

- **Data & infra** — provisioning de la base (Chinook), utilisateur `analyst_ro` en lecture seule, permissions (`GRANT`/`REVOKE`, `statement_timeout`), `SchemaService`.
- **Application & IA** — API Spring Boot, config Spring AI, `SqlExecutor`, endpoint `POST /api/query` qui transforme une question en langage naturel en requête SQL et renvoie le résultat.

## Développement

Travail en parallèle sur deux branches :

- `feat/j0-data-layer` — couche données/infra
- `feat/j0-app-layer` — couche application/IA

### Lancer en local

1. Copier `.env.example` en `.env` et renseigner les mots de passe (`DB_ADMIN_PASSWORD`, `DB_READONLY_PASSWORD`).
2. Démarrer Postgres (via le `docker-compose.yml` de la couche data) et Ollama en local.
3. `./mvnw spring-boot:run`

L'API expose `POST /api/query` avec un body `{"question": "..."}`.
