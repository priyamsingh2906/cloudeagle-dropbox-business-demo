# Dropbox Business – OAuth2 + Team Info (Java)

Minimal Java console program that authenticates with Dropbox (using a **refresh token**) and calls **`/2/team/get_info`** to print the team/org information.

## Scopes
- `team_info.read` (required for `/2/team/get_info`)
- For your Postman tests you also used: `members.read`, `events.read`

## Prereqs
- Java 11+
- Maven 3.6+
- A Dropbox app with `token_access_type=offline` consented in Postman so you can obtain a **refresh token**

## Environment variables (DO NOT commit secrets)
Set these before running:
```
# macOS/Linux (PowerShell on Windows: $env:NAME="value")
export DROPBOX_CLIENT_ID=your_app_key
export DROPBOX_CLIENT_SECRET=your_app_secret
export DROPBOX_REFRESH_TOKEN=your_refresh_token
```

## Run
```
mvn -q clean compile exec:java
```

You should see JSON similar to your Postman `POST /2/team/get_info` response printed to the console.

## Notes
- Keep `Client Secret` and tokens out of Git. Use env vars (as above) or a local `.env` that you do not commit.
- If you want to switch to the events or members APIs, replace `TEAM_INFO_URL` and the request body accordingly.
