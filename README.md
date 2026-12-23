# Officina veicoli

API REST per gestire veicoli, proprietari e visite in officina. Le risorse JSON sono documentate con OpenAPI e provabili tramite Swagger UI.

## Requisiti

- JDK 21 (o superiore compatibile con il progetto)
- PostgreSQL raggiungibile dall'applicazione
- Docker, se si vuole avviare PostgreSQL in un container

## Avvio rapido

### 1. Avvia PostgreSQL

Se hai già PostgreSQL, crea un database chiamato `officina_veicoli` e usa un utente che possa creare le tabelle. In alternativa, da PowerShell puoi avviare un container locale (sostituisci `INSERISCI_UNA_PASSWORD` con una password scelta da te):

```powershell
docker run --name officina-postgres `
  -e POSTGRES_DB=officina_veicoli `
  -e POSTGRES_USER=officina `
  -e POSTGRES_PASSWORD=INSERISCI_UNA_PASSWORD `
  -p 5432:5432 -d postgres:16
```

Il container conserva i dati tra i riavvii. Per avviarlo nuovamente usa `docker start officina-postgres`.

### 2. Configura la connessione

La configurazione Quarkus è in `src/main/resources/application.properties`. I valori della connessione possono essere sovrascritti con variabili d'ambiente. In PowerShell, nella stessa finestra da cui avvierai l'app:

```powershell
$env:QUARKUS_DATASOURCE_JDBC_URL = "jdbc:postgresql://localhost:5432/officina_veicoli"
$env:QUARKUS_DATASOURCE_USERNAME = "officina"
$env:QUARKUS_DATASOURCE_PASSWORD = "INSERISCI_LA_PASSWORD_SCELTA"
```

Non inserire password reali nei commit. Se usi altre credenziali o un altro host/database, aggiorna i valori di conseguenza.

### 3. Crea lo schema

Lo schema non viene creato automaticamente all'avvio. Una volta creato il database vuoto, esegui **una sola volta** lo script SQL:

```powershell
psql -h localhost -U officina -d officina_veicoli -f src/main/resources/db/migration/V1__create_workshop_schema.sql
```

Lo script crea tabelle, vincoli e indici, incluse le tabelle `app_users` e `app_user_roles` necessarie per l'autenticazione. Non crea utenti, veicoli o visite iniziali. Non eseguire nuovamente lo script su un database già inizializzato: le tabelle esistenti causerebbero errori.

### 4. Crea un utente API

Gli endpoint di modifica richiedono HTTP Basic e un utente presente in `app_users` con ruolo `user` o `moderator`. Non è previsto un account predefinito. Fatti fornire o crea un account con password memorizzata come hash BCrypt compatibile con Elytron; non salvare la password in chiaro nella tabella.

Quando hai l'hash BCrypt, assegna l'utente e il ruolo con SQL, sostituendo i valori segnaposto:

```sql
INSERT INTO app_users (username, password)
VALUES ('NOME_UTENTE', 'HASH_BCRYPT_DELLA_PASSWORD');

INSERT INTO app_user_roles (username, role_name)
VALUES ('NOME_UTENTE', 'user');
```

### 5. Avvia Quarkus

Dalla cartella principale del repository:

```powershell
.\mvnw.cmd quarkus:dev
```

Attendi il messaggio `Listening on: http://localhost:8080`, poi apri Swagger UI:

**http://localhost:8080/q/swagger-ui**

Per fermare l'applicazione, premi `Ctrl+C` nel terminale in cui è in esecuzione.

## Provare l'API con Swagger

1. Apri `http://localhost:8080/q/swagger-ui`.
2. Espandi un endpoint e premi **Try it out** per inserire i parametri e il body JSON.
3. Premi **Execute** e controlla status HTTP, risposta e `Response body`.
4. Le letture e le esportazioni sono pubbliche. Per creare o modificare dati, premi **Authorize** in alto, inserisci username e password dell'utente presente in `app_users` e conferma. Swagger invierà le credenziali Basic nelle richieste protette.

Un primo test utile è `GET /api/vehicles`: dovrebbe restituire `200` e `{"vehicles":[]}` se non ci sono ancora veicoli. Se Swagger restituisce `401`, autorizza la sessione con un account valido; se una visita restituisce `404` con messaggio `Veicolo non trovato`, crea prima quel veicolo.

## Endpoint principali

| Metodo | Percorso | Accesso | Funzione |
|---|---|---|---|
| `GET` | `/api/vehicles` | Pubblico | Elenca i veicoli |
| `GET` | `/api/vehicles/{plate}` | Pubblico | Cerca un veicolo e il suo storico |
| `POST` | `/api/vehicles` | `user`, `moderator` | Crea veicolo e proprietario |
| `PUT` | `/api/vehicles/{plate}` | `user`, `moderator` | Modifica veicolo e proprietario |
| `GET` | `/api/vehicles/{plate}/visits` | Pubblico | Legge lo storico visite |
| `POST` | `/api/vehicles/{plate}/visits` | `user`, `moderator` | Registra un ingresso |
| `PUT` | `/api/visits/{id}` | `user`, `moderator` | Aggiorna stato e date di una visita |
| `GET` | `/api/vehicles/present` | Pubblico | Elenca i veicoli presenti; accetta `?date=YYYY-MM-DD` |
| `GET` | `/api/vehicles/present/count` | Pubblico | Conta i veicoli presenti; accetta `?date=YYYY-MM-DD` |
| `GET` | `/api/exports/vehicles/today.csv` | Pubblico | Scarica l'elenco odierno in CSV |
| `GET` | `/api/exports/vehicles/today.xlsx` | Pubblico | Scarica l'elenco odierno in Excel |

### Esempi di request body

Creazione veicolo (`POST /api/vehicles`):

```json
{
  "plate": "AB123CD",
  "make": "Fiat",
  "model": "Panda",
  "owner": {
    "firstName": "Mario",
    "lastName": "Rossi",
    "phone": "3331234567",
    "email": "mario.rossi@example.com"
  }
}
```

Nuova visita (`POST /api/vehicles/AB123CD/visits`):

```json
{
  "enteredAt": "2026-12-23T09:00:00+01:00"
}
```

La risposta della creazione include l'identificativo della visita. Usalo per aggiornarla con `PUT /api/visits/{id}`, ad esempio:

```json
{
  "status": "ACCETTATO",
  "workStartedAt": null,
  "workFinishedAt": null,
  "withdrawnAt": null
}
```

Le transizioni ammesse sono nell'ordine `ARRIVATO` → `ACCETTATO` → `IN_LAVORAZIONE` → `PRONTO` → `RITIRATO`. Per gli ultimi tre stati sono richieste rispettivamente le date di inizio, di inizio e fine, e di inizio, fine e ritiro. Ogni `PUT` sostituisce le date della visita: invia nuovamente anche quelle già impostate, insieme al nuovo stato. Le date devono essere coerenti e includere un offset orario; per i calcoli di “oggi” e delle presenze giornaliere si usa `Europe/Rome`.

## Risoluzione problemi

- **Swagger non si apre:** verifica che Quarkus sia partito e stia ascoltando sulla porta `8080`; usa `http://localhost:8080/q/swagger-ui`.
- **`401 Unauthorized`:** completa **Authorize** con un account esistente e la password corrispondente all'hash BCrypt memorizzato.
- **`403 Forbidden`:** l'utente è autenticato ma non ha il ruolo `user` o `moderator` richiesto per le modifiche.
- **`404 Veicolo non trovato`:** registra prima il veicolo con `POST /api/vehicles` e poi crea la visita.
- **Errore di connessione al database:** verifica che PostgreSQL sia attivo, che il database esista e che URL, username e password siano corretti.
- **Errore “relation does not exist”:** esegui lo script SQL del passaggio 3 sul database configurato.

## Test e packaging

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

L'applicazione pacchettizzata può essere avviata con:

```powershell
java -jar target/quarkus-app/quarkus-run.jar
```
