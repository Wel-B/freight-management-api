# freight

API de frete e consolidação de encomendas dos EUA para Angola (Java 21, Spring Boot 3.5).

## Arrancar em desenvolvimento

1. Crie o ficheiro `.env.dev` na raiz (veja `.env.example`) com pelo menos `JWT_SECRET` (mínimo 32 caracteres).
2. Para ter um administrador, defina também `APP_ADMIN_EMAIL` e `APP_ADMIN_PASSWORD` (12 a 72 caracteres).
3. Execute `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

A API fica em `http://localhost:8080/api`. O perfil `dev` usa H2 em ficheiro (`./data`).
Se já existir uma pasta `data/` de versões anteriores, apague-a antes de arrancar.

## Produção

`docker compose up --build` com um `.env` preenchido (veja `.env.example`).
O perfil `prod` usa PostgreSQL e lê `DB_URL`, `DB_USER`, `DB_PASS` e `JWT_SECRET`.

## Endpoints

| Método | Rota | Acesso |
|---|---|---|
| POST | `/auth/register`, `/auth/login` | público |
| PATCH | `/user/deactivate`, `/user/activate` | próprio utilizador (corpo: email + password) |
| POST | `/order` (multipart: parte `order` em JSON, parte `invoice` em PDF, opcional) | utilizador |
| GET | `/order/status?status=...` | utilizador (os seus) / admin (todos) |
| GET | `/order/{id}`, `/order/{id}/invoice` | dono ou admin |
| PATCH | `/order/{id}/advance` | admin |

Fluxo do pedido: WAITING_PRODUCT, RECEIVED, CONSOLIDATED, SENT, READY_FOR_PICKUP, DELIVERED.

## Testes

`./mvnw test`
