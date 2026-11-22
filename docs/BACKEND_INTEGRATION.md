# Backend Integration

SpendWise now talks to the **SpendWise API** (FastAPI + PostgreSQL, in `~/BitFuse/Python/spendwise-api`).
The backend's own docs explain the server side: `docs/PHASE_8A_SUMMARY.md` there is the full write-up of this step.

| Step | What | Status |
| --- | --- | --- |
| 8A | Network layer, login/register/logout, token storage + silent refresh, error format, BigDecimal money, Room as a cache, categories + accounts + transactions on the server | ✅ Done |
| 8B | Budgets, recurring transactions, dashboard and reports from the server, settings sync, remove the remaining local maths | Next |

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

## Known gaps until 8B

- Budgets and recurring rules are stored only on the phone (wiped at login/logout); "Budget left" is therefore negative.
- Dashboard and reports are still calculated on the phone from the cached transactions.
- Settings (currency, budget start day) are not synced yet; new accounts are created in USD.
