# Backend Integration

SpendWise now talks to the **SpendWise API** (FastAPI + PostgreSQL, in `~/BitFuse/Python/spendwise-api`).
The backend's own docs explain the server side: `docs/PHASE_8A_SUMMARY.md` there is the full write-up of this step.

| Step | What | Status |
| --- | --- | --- |
| 8A | Network layer, login/register/logout, token storage + silent refresh, error format, BigDecimal money, Room as a cache, categories + accounts + transactions on the server | ✅ Done |
| 8B | Budgets, recurring transactions, dashboard and reports from the server, settings sync, remove the remaining local maths | ✅ Done |

## How the pieces fit

```text
ViewModel -> UseCase -> Repository ─┬─ Room (cache)      reads: always from here, as Flows
                                     └─ SpendWiseApi      writes + refresh
                                          │
                       OkHttp (authenticated client)
                          AuthInterceptor      "Authorization: Bearer <access token>"
                          TokenAuthenticator   on 401: POST /auth/refresh, save, retry once
                                          │
                                     AuthApi  (separate client, no tokens)

TokenStore (EncryptedTokenStore): DataStore file, value encrypted with an Android Keystore AES key
SpendWiseSessionGate: Loading -> spinner, LoggedOut -> AuthScreen, LoggedIn -> the app
```

## Decisions

| Decision | Choice | Why |
| --- | --- | --- |
| Offline | Read offline (Room cache), write online (server first) | Simple and predictable; a sync queue with conflict handling would be its own project |
| Source of truth | The server | Same data on every device; the server enforces the rules (in-use 409s, type matching) |
| Room | Cache: no foreign keys, destructive migration, `replaceAll` on refresh, wiped on login/logout | The server enforces relations; a cache can always be re-downloaded; privacy between users |
| Money | `BigDecimal` everywhere (`Money` always has 2 decimals), JSON strings, TEXT in Room | Exact cents; `BigDecimal("1.0") != BigDecimal("1.00")`, so `Money` normalizes |
| Dates | Epoch millis in the app, ISO 8601 with zone on the wire | `java.time` via core library desugaring (minSdk 24) |
| Tokens | 60-min access JWT + 30-day rotating refresh token | Silent re-login; a stolen refresh token dies at the next rotation |
| Token storage | DataStore + Android Keystore AES/GCM | `security-crypto` (EncryptedSharedPreferences) is deprecated |
| Refresh race | `synchronized` in the Authenticator; others reuse the new token | Two refreshes with the same token look like theft to the server |
| Errors | `ApiException(code, message, requestId, fieldErrors)` from the API's one error shape | Snackbars show the server's message; `requestId` matches the server log |
| Logging | Debug BODY logs with passwords/tokens redacted | Logcat ends up in bug reports |

## Verified on the emulator (Pixel 10 Pro AVD, API server with 1-minute access tokens)

- Login screen → wrong email → the server's "Incorrect email or password." message is shown
- Login → dashboard shows the server's numbers (income 6,200.00, expenses 1,324.20)
- App restarted after the token expired: 3 parallel 401s → **one** refresh → 3 × 200; still logged in
- Add transaction 4.75 → expired token → 401 → refresh → the POST is retried → 201; dashboard 1,328.95
- Log out → `POST /auth/logout` 204 → login screen; all Room tables empty; all 3 refresh tokens of that login revoked

## Step 8B: everything calculated on the server

| Screen | Before 8B (on the phone) | Now |
| --- | --- | --- |
| Dashboard | `FinanceAggregation.buildDashboardSummary` over every cached transaction | `GET /dashboard?month=` (server: user's time zone, budget start day, currency) |
| Reports | `buildMonthlyReport` over every cached transaction | `GET /reports/monthly?month=` |
| Budgets | `spentAmount` stored and never updated; progress summed on the phone | `GET /budgets?month=` with the server's live `spent` |
| Accounts | `CalculateAccountBalanceUseCase` summed every transaction | `income`, `expenses`, `balance` from `GET /accounts` |
| Recurring | WorkManager "reminder" whose `doWork()` did nothing | Server rules; the server's scheduler creates the transactions |
| Settings | DataStore only | currency, budget start day, notifications, time zone on the server (`/settings`); dark mode stays on the phone |

Removed: `FinanceAggregation.kt`, `CalculateAccountBalanceUseCase`, `RecurringReminderScheduler`/`Worker`, the WorkManager dependency.

**Three new patterns:**

1. **Cache the answer** (`api_snapshots`): the dashboard and report responses are saved as JSON per month (`dashboard:2026-11`) and shown offline, like an HTTP cache.
2. **Data version** (`DataChangesRepository`): every successful write bumps a counter. The dashboard, reports, budgets and accounts ViewModels `combine(selectedMonth, version)` and re-ask the server, so adding a transaction updates every screen. (Like `observeCatalogVersion` in MovieExplorer.)
3. **Contract tests** (`ApiContractTest`): real API responses recorded in `src/test/resources/api/*.json`, decoded with the app's own `Json`. A renamed field fails a unit test instead of a user's screen.

**Behaviour changes worth knowing:**
- *Budget left* now means "budget limits minus spending in **budgeted** categories" (the server's rule); before, all expenses counted.
- Editing a recurring rule no longer moves its schedule (the old app recomputed `nextRunDate` on every edit or toggle); resuming a paused rule skips the missed dates.
- The phone's time zone is sent to the server when it differs (travel), so months and due dates follow the user.
- Saving a setting offline shows a snackbar (before, an error replaced the whole Settings screen).
- New frequency: **Yearly**.

### Verified on the emulator (8B)

- Dashboard: Budget left **$1,295.80** (server), not the 8A gap's −$1,324.20
- Budgets show the server's spent (Bills 1,200 / 1,450 ...); Accounts show the server's balances (Bank 8,700.00; total 9,155.80); Recurring shows the two server rules and offers Weekly / Monthly / Yearly
- Add a 3.25 expense: **one** POST, then dashboard, budgets and accounts each re-asked the server; expenses 1,327.45, budget left 1,292.55
- Budget start day 1 → 2: `PATCH /settings`, every screen refreshed, November income 1,000.00 (the salary on Nov 1 moved to October's cycle); set back to 1
- API stopped + cold app restart: the dashboard still shows the last numbers

## Known gaps

- No "offline / last updated" hint: cached numbers look the same as fresh ones.
- The Transactions screen still downloads every transaction and filters on the phone (fine for a personal history; use the API's server-side filters and pages for very long ones).
- Writes need the network (by design: read offline, write online).
