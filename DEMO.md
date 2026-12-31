# Royal Finance: demo guide

## Before you start (5 minutes earlier)

1. Close Docker Desktop and spare browser tabs. The project needs about 2 GB of free memory.
2. Double-click `start.cmd` and wait for **Royal Finance is ready**.
3. Open http://localhost:5173.

## Demo script (about 5 minutes)

| Step | Do this | Say this |
|---|---|---|
| 1 | Show the home page and click Gold and Visa | "One form. The score decides the card." |
| 2 | Create an account with a new email, such as `demo1@example.com` | "Passwords are hashed with BCrypt. The login is a server session in an HttpOnly cookie." |
| 3 | Apply. Phone `+12025550142`, born 1994, salary 240,000, 0 cards. Drag the slider, then press + twice | "The preview follows the rules: two or more cards gives Gold, whatever the salary." Set the cards back to 0 |
| 4 | Document ID `X1234567`, then submit | "The form is saved, and Kafka carries it to the credit rating service and back." |
| 5 | Dashboard: Platinum, $40,000 | "Approved automatically, with the reason for the score." |
| 6 | **Set up my PIN**, then **Show them now** | "The card number and first PIN are shown once, then erased." |
| 7 | Try the new PIN 1234 | "Easy PINs are refused in the browser and again on the server." |
| 8 | Fill in the form with your own PIN | "Card, first PIN and document must all match. The change is saved in the audit history." |

**Short on time?** Click **Try demo** on the home page. It creates a new customer with made-up details and opens the dashboard with a Platinum card. The note at the top gives the document ID for the PIN step.

For a second customer, use a different email and phone number:

| Salary | Cards held | Result |
|---|---|---|
| 240,000 | 0 | 500, Platinum, $40,000 |
| any | 2 or more | 300, Gold, $20,000 |
| 50,000 to 200,000 | 0 or 1 | 150, Visa, $10,000 |
| below 50,000 | 0 or 1 | 50, Visa, $10,000 (our own rule) |

## If something goes wrong

- **"Port is already in use":** another copy is running. Close its window and start again.
- **The website says it cannot reach Royal Finance:** wait for "Royal Finance is ready" in the other window.
- **The decision takes longer than usual:** after a sudden stop, Kafka needs about 10 seconds.

## Questions evaluators may ask

**Why several services?** The problem statement asks for service boundaries and a gateway. Each service has one job and its own database, so one can fail or change without the others.

**Why do card activation and PIN setup share a service?** Both use the same card and PIN data. Splitting them would mean copying the first-time PIN between services, which is less safe.

**What does Kafka add?** The application service does not wait for the rating service. If that service is down, the application is kept and scored later.

**What if a message arrives twice?** Every reader first checks whether the work is done, so nothing happens twice. This is called idempotent.

**What if Kafka is down when a customer submits?** The application is already saved. A job sends waiting applications again every 30 seconds.

**Where is SOLID?** Single responsibility: one job per class, such as `PinRules`. Open/closed: a new scoring rule is one new row in `ScoreCalculator`. Dependency inversion: classes get what they need through their constructor.

**Which design patterns?** Strategy (`ScoreCalculator`), Factory (`CardFactory`), Observer (`AuditEventListener`), Repository (Spring Data).

**Where is functional programming?** The scoring rules are lambdas in a list, checked with a stream. Records, `Optional` and streams are used in all services.

**Why sessions and not JWT?** A session can be ended on the server at once, and JavaScript cannot read its cookie. A JWT stays valid until it expires.

**What is CSRF, and how do you stop it?** Another website could make your browser send a request with your cookie. Every change therefore needs a token that only our page can read.

**And CORS?** It controls which websites may read our answers. Only our own address is allowed.

**How are PINs stored?** As a BCrypt hash, after mixing in a secret key. There are only 10,000 PINs, so without the key a stolen hash could be guessed quickly.

**How do you check the document number without sending it?** Kafka carries a one-way fingerprint (HMAC). The card service makes the same fingerprint from what the customer types and compares the two.

**What stops many PIN guesses at the same time?** The row is locked in the database during each check, so guesses wait in line. The third wrong one locks the PIN for 15 minutes.

**What is a transaction?** Changes that are saved together or not at all, such as the new PIN and its audit entry.

**What does JPA do?** It turns Java objects into database rows. Flyway creates the tables, and Hibernate only checks that they match.

**How is it tested?** 108 backend tests (JUnit 5, Mockito, real PostgreSQL and Kafka), 23 website tests and 36 Postman requests.

**Why does a score of 50 get a card?** The problem statement asks for more documents at this point and stops there. We chose to give the lowest card, so every customer can finish the journey. It is one line in `DecisionService`.

**What would you add next?** Document upload and checks for low scores, a way to replace a lost first-time PIN, HTTPS and a real deployment.
