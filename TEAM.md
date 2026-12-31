# Royal Finance: team guide

| Member | GitHub | Responsible for | Main folders |
|---|---|---|---|
| 1 | [harshiniyedla](https://github.com/harshiniyedla) | Login and applications (Flow 1) | `backend/gateway`, `backend/application-service` |
| 2 | [srivaniremidala-sys](https://github.com/srivaniremidala-sys) | Credit score and approval (Flows 2 and 3) | `backend/credit-rating-service`, and `DecisionService`, `ApprovalDecided`, `CreditScoreListener` and `ApprovalPublisher` in `backend/application-service` |
| 3 | [saipraneetha-p](https://github.com/saipraneetha-p) | Card and PIN (Flow 4) | `backend/card-service` |
| 4 | [vadlavaishnavii](https://github.com/vadlavaishnavii) | Website and integration | `frontend`, `postman`, `backend/local-runner` |

This table shows who looks after each part. The Git history shows who wrote each change.

`backend/common` belongs to everyone. Ask team before changing it, because every service uses it.

## How to make a change a code

1. In VS Code, click **Sync Changes** first, to get the newest code.
2. Make one small change and run its test.
3. Open **Source Control**, write what you changed and click **Commit**.
4. Click **Sync Changes** again to upload it.

Make one commit for each task, from your own GitHub account. Paths below use `...` for `src/main/java/com/royalfinance` or `src/test/java/com/royalfinance`.

## Member 1: login and applications

1. **Test how typed text is tidied.** Create `InputCleanerTest` in `backend/application-service/.../validation` (test folder). Check that `+1 (202) 555-0142` becomes `+12025550142`, `x-123 4567` becomes `X1234567`, and an empty value (`null`) stays `null`.
   Test: `InputCleanerTest` in `application-service`
2. **Test the shortest password.** In `AuthFlowTest`, method `limitsPasswordLength`, check that 7 characters are refused and exactly 8 work. Use a different email for each account that is created.
   Test: `AuthFlowTest` in `gateway`
3. **Bigger: refuse a password that contains the email name.** For `maya@example.com`, refuse `maya12345`. Change `RegisterRequest` in `gateway`, and add a test.
   Test: `AuthFlowTest` in `gateway`

## Member 2: credit score and approval of the project

1. **Test the reasons, not only the scores.** In `ScoreCalculatorTest`, also check the reason text of each rule.
   Test: `ScoreCalculatorTest` in `credit-rating-service`
2. **Test which score gives which card.** Create `CardTypeTest` in `backend/application-service/.../enums` (test folder). Check 500, 300 and 150 with their limits, and that 50 and an unknown score such as 400 give no card.
   Test: `CardTypeTest` in `application-service`
3. **Bigger: test the decision without a database.** Create `DecisionServiceTest` with Mockito. Check that an application that already has a decision is not changed when the same message arrives again. `AuthServiceTest` in `gateway` shows how we use Mockito.
   Test: `DecisionServiceTest` in `application-service`

## Member 3: card and PIN

1. **Refuse repeated pairs such as 1212.** Change `PinRules` in `card-service` and add 1212 and 9090 to `PinRulesTest`.
   Test: `PinRulesTest` in `card-service`
2. **Use the same rule on the website.** Change `frontend/src/lib/pinRules.ts` and add 1212 to `frontend/src/test/rules.test.ts`. Do this straight after task 1, so the website and server agree.
   Test: the website tests
3. **Bigger: test how a card is put together.** Create `CardFactoryTest` with Mockito. Check that the card expires on the last day of a month five years from now, and that a card number already in use is not given out again.
   Test: `CardFactoryTest` in `card-service`

## Member 4: website and integration

1. **Test money and dates.** In `frontend/src/test/rules.test.ts`, check that `formatMoney(40000)` gives `$40,000`, `formatMoney(1234.5)` gives `$1,234.50`, and `formatDate('1994-05-12')` gives `12 May 1994`.
2. **Test the "Page not found" page.** In `frontend/src/test/app.test.tsx`, open an address that does not exist and check the heading.
3. **Add a question to the home page.** In `frontend/src/features/landing/LandingPage.tsx`, add "How long does a decision take?" to `QUESTIONS`, with an answer. Check it on a phone-size screen too.

Test: the website tests

## Run one test

For the backend, put in the service folder and the test name. Do not run it while you are building or starting the backend.

```powershell
cd backend; .\mvnw.cmd test -pl application-service -am "-Dtest=InputCleanerTest" "-Dsurefire.failIfNoSpecifiedTests=false"
```

For the website:

```powershell
cd frontend; npm test
```

The first time, run `npm ci` in `frontend`. Before the presentation, one person should run all the tests, as described in the [README](README.md).
