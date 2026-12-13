# Implementation status — 2026-12-13

| Spec | Status | Evidence / limit |
|---|---|---|
| 00 Principles | Partial | Free-mode integration tests use an empty license folder. Nested Codex and MCP access were blocked; implementation continued in the supervising session using local docs. |
| 01 Orders and shell | Implemented; browser review pending | 40 deterministic orders; Java tests verify item totals and persisted transitions. Search, status/date filters, detail dialog and CSS compiled; browser checks blocked. |
| 02 Users and navigation | Implemented; browser review pending | User Manager seeds support and ADMIN access rules. Tests check seven administrative paths denied to SUPPORT and granted to ADMIN. Dynamic Menu seeds Orders + admin group on first UI; visual/menu navigation unverified. |
| 03 Settings and audit | Service integration verified | Real Configuration Manager value changes from 250 to 100 and restores without restart. Real Activity Log stores the order number, transition and actor. Forbidden/stale writes do not add events. UI editing and audit browsing pending. |
| 04 Delivery | Partial | README, Dockerfile, Compose, license and capture script exist. GitHub private publication, successful clean headless run and real screenshots remain pending. |

## Execution evidence

- Craft generated 24 files with the four requested modules using its 2026-11-26 catalog.
- `codex exec --ignore-user-config --ephemeral --skip-git-repo-check ...`: failed before agent initialization with `Operation not permitted`. No successful autonomous duration or MCP usage can be claimed.
- AppJars MCP search: denied because approval policy is `never`. Local docs/API sources were used instead.
- `mvn test`: 6 tests passed (2 workflow + 4 integration), including actual Spring context, H2 and AppJar services.
- `mvn spring-boot:run`: application and development frontend bundle started on port 8093; HTTP `/login` returned 200. Node 24 and a writable temporary npm cache were needed in this restricted environment.
- Playwright Chromium launch: blocked by macOS `MachPortRendezvousServer ... Permission denied`; no screenshots exist. `scripts/capture.mjs` passes Node syntax checking but has not executed successfully.
- `mvn -B package -Pproduction`: passed with all 6 tests, frontend bundle and executable jar.
- Production jar booted in Vaadin production mode on port 8093; `/login` returned HTTP 200; stopped through its owning execution session.
- `docker compose config --quiet`: passed. Container build/run pending.

## Findings fixed during verification

- Corrected Activity Log's service import to `com.appjars.activitylog.business.service`.
- Replaced a nonexistent Vaadin `Small` component with a styled `Span`.
- Fixed the demo order INSERT column count after the full Spring integration test caught it.
- Corrected the access-rule test enum to `GRANT`.

## Not done

Browser acceptance, screenshot capture/review, remote repository creation/push, and a successful fresh headless coding run. No external services, payments, refunds, inventory integration, visual editor, persistent production database or durable production audit guarantee. In-memory H2 resets all data at restart.
