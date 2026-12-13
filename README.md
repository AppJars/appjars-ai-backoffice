# Build your own Retool in Java with AI and AppJars

**Operations** is a small internal backoffice for Trailhead Supply, a fictional outdoor shop.
Browse orders, inspect line items, move an order through fulfilment, and see who changed it.
Support staff see the order workspace; administrators also manage users, navigation, settings and activity logs.

This is a starter to experiment with, not a visual app builder or a production replacement for Retool.

> Delivery status: Production packaging, application startup and six Java tests passed. The clean nested Codex run and browser screenshots were blocked by the executor environment. Browser acceptance and private GitHub publication are pending. See [STATUS](specs/STATUS.md).

## 1 — Generate the foundation with Craft

In [Craft](https://craft.appjars.com), select **User Manager**, **Dynamic Menu**, **Configuration Manager** and **Activity Log**, with a blue primary color (`#2563EB`). Download and unzip the project.

The CLI used for this repository, from the local Craft checkout, was:

```bash
npm run -s generate -- --modules user-manager,dynamic-menu,configuration-manager,activity-log \
  --out ../build-with-ai/appjars-ai-backoffice --name Operations --primary '#2563EB' \
  --catalog catalog/catalog.json
```

User Manager supplies sign-in and access rules. Dynamic Menu supplies the database-backed sidebar and its editor. Configuration Manager supplies the runtime settings screen and history. Activity Log stores and displays status changes. Custom Java code handles only the shop's order workflow.

## 2 — Give the coding agent the documentation

[.mcp.json](.mcp.json) defines the public AppJars documentation MCP for clients that read that format.
**Codex does not automatically load `.mcp.json`**. Pass the server explicitly as in the next command, or configure it in Codex's TOML settings. No API key is required by the documentation server.

## 3 — Write small specs

Start with [00-principles](specs/00-principles.md), then [orders and look](specs/01-shell-and-orders.md), [roles and navigation](specs/02-users-and-navigation.md), [configuration and audit](specs/03-configuration-and-audit.md), and [delivery](specs/04-delivery.md).

The constraints matter: reuse the modules, stay within free mode, use fictional data and keep the workflow small. [AGENTS.md](AGENTS.md) preserves Craft's integration rules.

## 4 — Run a fresh coding session

From this repository:

```bash
codex exec --ignore-user-config --ephemeral --skip-git-repo-check -C "$PWD" -s workspace-write \
  -c 'mcp_servers.appjars-docs.command="npx"' \
  -c 'mcp_servers.appjars-docs.args=["-y","@serverless-dna/mkdocs-mcp","https://docs.appjars.com/","Official AppJars documentation"]' \
  -c 'mcp_servers.appjars-docs.startup_timeout_sec=60' \
  --json - < PROMPT.md > prompt-run.jsonl 2> prompt-run.err
```

**What actually happened here:** Craft generated the foundation. A fresh `codex exec` process was attempted, but failed before the coding agent started with `failed to initialize in-process app-server client: Operation not permitted`. The supervising coding agent then implemented the specs in the existing session. Its AppJars docs MCP request was also denied by the environment's approval policy, so it consulted the local AppJars documentation, module API sources and the previous BI starter. This repository must not be described as a successful autonomous headless build or as an MCP-assisted implementation yet. There is no measured successful headless duration.

## 5 — Run and test

Java 21+ and Maven 3.9+ are required. Vaadin 25.2.14 expects Node 24 for frontend compilation (it can download Node when permitted).

```bash
mvn test
mvn spring-boot:run
```

Open <http://localhost:8080>. The deliberately public local demo fixtures are `admin` / `admin` and `support` / `support`.

Try this on a fresh instance:

1. Sign in as admin. Search for `TS-1041`, reset, select a status, and narrow the date range. Check that the grid matches the filters.
2. Open `TS-1041`. Its items total $107.00. Change NEW to PROCESSING, save and reload the page.
3. Open **Administration → Activity log**. Find `Order TS-1041 | NEW → PROCESSING | actor=admin`, with its timestamp.
4. Open **System configuration**. Edit the value of `operations.priorityThreshold` from 250 to 100. Return to Orders and refresh: more orders have a Priority badge. Restore 250 afterward.
5. Sign out and sign in as support. Only Orders is visible. Support can process and ship orders, but cannot cancel them. Direct admin URLs such as `/cfg/system` and `/al/activitylog` must be denied.

The Java tests cover workflow restrictions, real H2 totals, status persistence and audit content, stale writes, runtime configuration changes, and the actual User Manager access-rule decisions. They do not replace browser acceptance.

[Browser capture script](scripts/capture.mjs) uses Node + Playwright headless. Install Playwright separately from Vaadin's generated `package.json`, and run against port 8093:

```bash
BASE_URL=http://localhost:8093 PLAYWRIGHT_MODULE=/absolute/path/to/node_modules/playwright node scripts/capture.mjs
```

The script is unverified because Chromium's macOS process bootstrap was denied in the sandbox. See [screenshot status](docs/screenshots/README.md). Do not publish placeholder images as screenshots.

## 6 — Run with Docker Compose

```bash
docker compose up -d --build
# Stop everything started for the demo:
docker compose down
```

Compose binds to `127.0.0.1:8080`. `APP_PORT` changes the host port. The Dockerfile builds a production frontend bundle and executable jar. Container execution has not been verified in this delivery.

The H2 database is **in memory**: restarting creates the original 40 December 2026 orders and resets settings, users and audit history. It is intentionally convenient for repeatable demonstrations. Before real deployment, add a persistent database, migrations, production authentication, backup and retention policies, and replace all public demo defaults. An audit trail in an ephemeral database is not a durable business record.

## Free mode and boundaries

No license is configured. The demo seeds two users (User Manager allows five), one custom navigation entry (Dynamic Menu allows five; module routes and groups do not count), and one setting (Configuration Manager allows five). Activity Log allows 100 records per day and has no live mode in free mode. Only successful order transitions intentionally generate audit entries.

Status changes use one Spring transaction for the order write and Activity Log service call. Illegal transitions and stale updates are rejected. This is a bounded 40-order demo; the list is loaded into memory, not designed for large datasets. No refunds, stock integration, payments, email, low-code editor, or real customer records are included.

## Versions and license

Spring Boot 4.1.3 · Vaadin 25.2.14 · User Manager 2.0.3 · Dynamic Menu 2.1.1 · Configuration Manager 2.0.1 · Activity Log 2.1.1.

Example application code: [Apache License 2.0](LICENSE). AppJars dependencies are commercial modules with a free evaluation mode. Documentation: [docs.appjars.com](https://docs.appjars.com/).

---

Retool is a trademark of its respective owner. This project and AppJars are not affiliated with or endorsed by Retool.
