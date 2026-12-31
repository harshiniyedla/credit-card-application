# Royal Finance

Credit card application system. Backend: Java 21, Spring Boot services, Kafka, PostgreSQL, Maven. Frontend: React, TypeScript, Vite, Tailwind CSS. For the demo script and evaluator questions, see [DEMO.md](DEMO.md).

## Team

| Member | Responsible for |
|---|---|
| [harshiniyedla](https://github.com/harshiniyedla) | Login and applications |
| [srivaniremidala-sys](https://github.com/srivaniremidala-sys) | Credit score and approval |
| [saipraneetha-p](https://github.com/saipraneetha-p) | Card and PIN |
| [vadlavaishnavii](https://github.com/vadlavaishnavii) | Website and integration |

See [TEAM.md](TEAM.md) for the folders and tasks of each member.

## The programs of project

| Program | Port | One job |
|---|---|---|
| website | 5173 | The pages in the browser. Passes `/api` requests to the gateway |
| gateway | 8080 | Login, sessions, and passing requests to the services. The browser talks only to this one |
| application-service | 8091 | Application form, customer profile, decision |
| credit-rating-service | 8092 | Finds or calculates the credit score |
| card-service | 8093 | Creates the card, and sets up and changes the PIN |
| Kafka | 9092 | Carries messages between the services |
| PostgreSQL | 5433 | One database per service |

Other folders in `backend`: `common` (code every service shares), `test-support` (temporary database for tests), `local-runner` (starts everything).

## What happens when a customer applies to the peoject

1. The gateway checks the login and passes the form to application-service.
2. application-service saves it and sends **application-submitted** to Kafka.
3. credit-rating-service reads it, finds or calculates the score, and sends **credit-score-calculated**.
4. application-service reads the score and approves the application with a card type and limit.
5. It sends **application-approved**, and card-service creates the card and a first-time PIN.
6. The customer sees the card number and first-time PIN once, then chooses their own PIN.

**Our own rule:** the problem statement asks for more documents when the score is 50. We give these customers the lowest card, a Visa with a $10,000 limit, so they can finish the journey. To go back, change `DecisionService` and `frontend/src/lib/scorePreview.ts`.

If Kafka or a service is down, the application stays saved as SUBMITTED and is sent again every 30 seconds. An approval that did not reach Kafka is also sent again.

After a sudden stop, the first decision can take a few seconds longer, because Kafka waits up to 10 seconds before a restarted service may read again.

## Run it in VS Code git

1. **File > Open Folder** and choose the `royal-finance` folder. If VS Code asks, click **Yes, I trust the authors** and install the recommended extensions.
2. Press **Ctrl+Shift+B**. The website and the backend start in two terminals.
3. Wait for `Royal Finance is ready` in the Backend terminal, then open http://localhost:5173.
4. To stop, click in each terminal and press **Ctrl+C**.

The first start downloads libraries, so it needs internet and takes longer.

To run the tests: **Terminal > Run Task**, then **Test backend** or **Test website**. Stop the app before testing the backend.

## Start everything without VS Code

Needs Java 21, Node 22 or newer, and about 2 GB of free memory. Docker is not needed. Double-click `start.cmd`, or in PowerShell from this folder:

```powershell
.\start.cmd
```

The website opens in its own window. Wait for `Royal Finance is ready`, then open http://localhost:5173. The API documentation is at http://localhost:8080/swagger-ui.html. To stop, press `Ctrl+C` in both windows.

To start only the backend, run `backend\start.cmd`.

Data, logs and secrets are in the `.royal-finance` folder in your user folder. The files `encryption.key` and `fingerprint.key` protect document numbers, card numbers and PINs: do not delete or share them.

## Try the API rest

In Postman, click Import and choose `postman/royal-finance.postman_collection.json`. Run the folders from top to bottom. Each run adds one demo customer to your local database.

## Run the tests

Tests use their own temporary databases and Kafka, so they never touch your data.

```powershell
cd backend; .\mvnw.cmd test
```

```powershell
cd frontend; npm test
```

Build the website for a server with `npm run build`. The result is in `frontend/dist`. The web server must pass `/api` to the gateway.

## Settings for a real server of the code. frontend 

Each service needs `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `INTERNAL_SECRET` (at least 32 characters, the same for all). The three services behind the gateway also need `KAFKA_SERVERS`. application-service and card-service need `ENCRYPTION_KEY` (can differ) and `FINGERPRINT_KEY` (must be the same in both). Each key is 32 random bytes in Base64, made like this:

```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

Set `SPRING_PROFILES_ACTIVE=prod` for HTTPS-only cookies and no public API documentation. Only the gateway may be reachable from outside.
