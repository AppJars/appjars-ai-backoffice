# Implementation status — 2026-12-13

| Spec | Status | Evidence |
|---|---|---|
| 00 Principles | Implemented | Free mode only (no license folder); four AppJars modules reused, custom code limited to the order workflow. |
| 01 Orders and shell | Implemented | 40 fictional orders, search and status/date filters, detail dialog, status workflow. Java tests verify item totals and persisted transitions; the browser script opens TS-1041 and moves it to PROCESSING. |
| 02 Users and navigation | Implemented | User Manager seeds `admin` and `support`. Tests and the browser script check that support only sees Orders and is denied the admin routes. |
| 03 Settings and audit | Implemented | `operations.priorityThreshold` lives in Configuration Manager and changes without restart (tested 250 → 100). Each status change writes an Activity Log entry with order, transition and actor. |
| 04 Delivery | Implemented | README, Dockerfile, Compose, license, capture script and screenshots. |

## Verification

- `mvn -B package -Pproduction`: 6 tests passed (2 workflow + 4 integration with Spring, H2 and the AppJars services).
- Production jar starts in Vaadin production mode; `docker compose up -d --build` builds the image and serves `/login`.
- `scripts/capture.mjs` (Playwright, headless Chromium): passed and produced `docs/screenshots/`.

## Findings fixed during verification

- Corrected Activity Log's service import to `com.appjars.activitylog.business.service`.
- Replaced a nonexistent Vaadin `Small` component with a styled `Span`.
- Fixed the demo order INSERT column count after the full Spring integration test caught it.
- Corrected the access-rule test enum to `GRANT`.

## Out of scope

No external services, payments, refunds, inventory integration, visual editor, persistent production database or durable production audit guarantee. In-memory H2 resets all data at restart.
