# producer-users

`producer-users` è un microservizio Spring Boot separato da `users-api`.
Espone API REST e pubblica eventi Kafka sul topic `users.events`.
Il servizio `users-api` resta il servizio principale REST e consuma gli eventi Kafka per creare/aggiornare/eliminare utenti.

## Struttura corretta del progetto

La struttura corretta è questa:

```text
producer-users/
  .github/workflows/ci.yml
  k8s/producer-users.yml
  src/main/java/...
  src/main/resources/application.yml
  src/test/java/...
  .dockerignore
  .env.example
  .gitignore
  Dockerfile
  docker-compose.yml
  pom.xml
  README.md
```

Non deve esserci una cartella annidata del tipo:

```text
producer-users/producer-users/
```

## Responsabilità

`producer-users`:

- riceve richieste REST;
- valida il payload;
- genera un evento con `eventId`, `eventType`, `correlationId`, `occurredAt`, `source`, `payload`;
- pubblica l'evento su Kafka;
- risponde `202 Accepted` quando Kafka accetta il messaggio.

`users-api`:

- consuma il topic `users.events`;
- gestisce retry, backoff e DLT/DLQ;
- applica l'operazione sul database MySQL;
- registra audit/storico su MongoDB.

## Endpoint

```text
POST   /api/user-events/create
PUT    /api/user-events/update/{userId}
DELETE /api/user-events/delete/{userId}
GET    /actuator/health
```

Esempio create:

```http
POST http://localhost:8082/api/user-events/create
Content-Type: application/json
X-Correlation-Id: demo-correlation-id

{
  "codiceFiscale": "RSSMRA80A01H501U",
  "nome": "Mario",
  "cognome": "Rossi",
  "mail": "mario.rossi@example.com",
  "indirizzo": "Roma"
}
```

Risposta attesa:

```text
202 Accepted
```

## Kafka

Topic principale:

```text
users.events
```

Il producer usa:

- `acks=all`;
- idempotent producer abilitato;
- `compression.type=snappy`;
- header Kafka con `X-Correlation-Id`, `eventId`, `eventType`;
- key Kafka basata su `codiceFiscale` per create, oppure `userId` per update/delete.

La gestione di retry, backoff e DLQ/DLT è lato consumer, quindi nel microservizio `users-api`.

## Esecuzione locale da IDE/Eclipse

Prima devi avere Kafka esposto in locale, ad esempio dalla piattaforma condivisa:

```text
localhost:29092
```

Poi puoi avviare l'app da Eclipse o terminale.

Configurazione default:

```yaml
spring.kafka.bootstrap-servers: localhost:29092
server.port: 8082
```

## Esecuzione con Docker Compose dedicato

Il `docker-compose.yml` di questo progetto avvia solo `producer-users`.
Kafka deve essere già attivo in una piattaforma condivisa, per esempio `users-platform`, sulla rete Docker esterna `users-platform`.

Crea la rete una sola volta:

```bash
docker network create users-platform
```

Poi avvia prima l'infrastruttura condivisa, ad esempio da `users-platform`.
Dopo puoi avviare questo servizio:

```bash
cd ~/progetti/java17/producer-users
docker compose up --build
```

Dentro Docker il servizio usa:

```text
kafka:9092
```

## Build Docker manuale

```bash
docker build -t producer-users:local .
```

Push su GitHub Container Registry:

```bash
docker tag producer-users:local ghcr.io/amarra74/producer-users:k8s-local
docker push ghcr.io/amarra74/producer-users:k8s-local
```

## Kubernetes locale

Il manifest è in:

```text
k8s/producer-users.yml
```

Deploy:

```bash
kubectl apply -f k8s/producer-users.yml
kubectl -n users-api get pods
kubectl -n users-api port-forward svc/producer-users 8082:8082
```

## Test

```bash
mvn test
```

Sono presenti:

- test unitario del factory eventi;
- test controller REST con MockMvc;
- test di integrazione producer con Embedded Kafka.

## GitHub Actions

Workflow:

```text
.github/workflows/ci.yml
```

Esegue:

```text
mvn clean verify
mvn -DskipTests package
```

su `main`, `sviluppo`, `feature/**`, `bugfix/**`, `hotfix/**` e pull request verso `main`/`sviluppo`.
