# data-analyst-agent

Agent conversationnel d'analyse de données. Pose une question en langage naturel sur une base de données (Chinook), l'agent génère et exécute une requête SQL en lecture seule, et se corrige seul en cas d'erreur.

## Stack

- **Backend / orchestrateur** : Java, Spring Boot, Spring AI, Flyway
- **Base analysée** : PostgreSQL, utilisateur read-only
- **Base applicative** : PostgreSQL (traces d'agent)

## Structure du repo

```
/backend    Spring Boot : orchestrateur, tools, traces
/sandbox    Service d'exécution Python isolé (à venir)
/frontend   React + Vite + TypeScript (à venir)
/evals      Harnais d'évaluation (à venir)
/docs       Documentation technique (à venir)
docker-compose.yml
```

## Développement

Travail en parallèle sur deux branches :

- `feat/j0-data-layer` — provisioning Postgres (Chinook, utilisateur `analyst_ro`)
- `feat/j0-app-layer` — backend Spring Boot

### Lancer en local

1. Copier `.env.example` en `.env` et renseigner les mots de passe (`DB_ADMIN_PASSWORD`, `DB_READONLY_PASSWORD`).
2. Démarrer Postgres (via `docker-compose.yml`) et Ollama en local.
3. `cd backend && ./mvnw spring-boot:run`

L'API expose `POST /api/query` avec un body `{"question": "..."}`.

## Licence

MIT
