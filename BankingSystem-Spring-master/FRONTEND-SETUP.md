# Browser frontend setup

The frontend is in `src/main/resources/static/` and is served by Spring Boot on the same origin as the API.

## Run it

1. Open this project in IntelliJ IDEA.
2. Make sure your PostgreSQL database and the `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables are configured as they were for the backend.
3. Run `org.example.BankApplication`.
4. Open **http://localhost:8080/** in your browser.

No separate frontend server and no CORS configuration are required.

## Small controller adjustment included

The browser Fetch API does not allow a request body with `GET`. Your uploaded controllers had JSON request bodies on these GET endpoints, so the included copy changes those mappings to POST while retaining the JSON DTOs:

- `POST /accounts/balance`
- `POST /transactions/find`
- `POST /transactions/find/history`
- `POST /transactions/find/date`
- `POST /transactions/find/deposit`
- `POST /transactions/find/withdraws`

This is an intentional compatibility adjustment for the JSON-body design you chose. It does not change the service methods or business logic. Your existing `GET /accounts?balance=...` remains GET because it uses `@RequestParam`.

The frontend uses your existing methods for the other operations:

- `POST /accounts/register`
- `POST /accounts/login`
- `PUT /transactions/deposit`
- `PUT /transactions/withdraw`
- `PUT /transactions/transfer`

## Notes

- Login state is held only in browser memory for this local testing interface. It is not a production authentication/session implementation.
- The login service returns `null` for an incorrect password; the frontend displays an appropriate message for that response.
- The account number and CPF are sent in JSON bodies for the operations that accept DTOs. The account-by-balance report is unchanged and uses its existing `balance` query parameter.
- This interface is for local development and test data, not real banking use.
