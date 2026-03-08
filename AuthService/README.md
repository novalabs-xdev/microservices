# AuthService

Service d'authentification base sur Spring Boot 4, JWT et Keycloak, organise en architecture hexagonale.

## Apercu
- Inscriptions B2C et B2B (organisation + roles)
- Authentification via Keycloak
- API REST documentee (OpenAPI/Swagger)
- Persistence JPA (PostgreSQL)

## Stack technique
- Java 21
- Spring Boot 4
- Spring Security (OAuth2 Resource Server)
- Keycloak
- PostgreSQL
- OpenAPI (springdoc)

## Prerequis
- Java 21
- Docker et Docker Compose (si tu lances DB + Keycloak)

## Configuration
Les secrets et parametres sont exposes via variables d'environnement.
Un fichier `.env` est propose pour le local (il est ignore par Git).

Variables principales :
- `DB_URL`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
- `KEYCLOAK_URL`, `KEYCLOAK_REALM`, `KEYCLOAK_CLIENT_ID`, `KEYCLOAK_CLIENT_SECRET`
- `KEYCLOAK_ADMIN_USERNAME`, `KEYCLOAK_ADMIN_PASSWORD`
- `KEYCLOAK_ISSUER_URI`, `KEYCLOAK_JWK_SET_URI`

## Lancer les dependances (DB + Keycloak)
```bash
docker compose up -d
```

## Lancer l'application
```bash
./mvnw -DskipTests spring-boot:run
```

## Endpoints utiles
- API docs : `/v3/api-docs`
- Swagger UI : `/swagger-ui.html` ou `/swagger-ui/index.html`
- Inscription : `POST /api/v1/users/register`
- Login : `POST /api/v1/auth/login`
- Refresh : `POST /api/v1/auth/refresh`
- Logout : `POST /api/v1/auth/logout`

## Flux d'authentification
1. Creer un utilisateur via `POST /api/v1/users/register`
2. Se connecter via `POST /api/v1/auth/login` pour obtenir access/refresh tokens
3. Appeler les endpoints proteges avec `Authorization: Bearer <token>`
4. Rafraichir le token via `POST /api/v1/auth/refresh`
5. Se deconnecter via `POST /api/v1/auth/logout`

## Tests
```bash
./mvnw test
```

## Points d'attention
- En production, desactive Swagger via les proprietes `springdoc`.
- Evite `spring.jpa.hibernate.ddl-auto=update` en prod (prefere Flyway/Liquibase).
- Protege `/actuator` si expose.
