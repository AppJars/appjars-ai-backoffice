# 00 — Principles
1. Reuse before writing: User Manager owns login/roles; Dynamic Menu owns database-driven navigation; Configuration Manager owns editable runtime settings; Activity Log owns audit storage and viewing. Consult appjars-docs MCP before coding integrations. Do not replace these with lookalike screens.
2. Small and running beats complete. This is an educational starter, not a Retool clone or production product. Drop optional features and explain them in STATUS.md.
3. Follow generated AGENTS.md: Vaadin 25 plain CSS, no @Theme, preserve layout access annotation and allowed packages. Maven only, Java 21+.
4. No external services, API keys, actual credentials or real customer data. Fixed demo accounts are deliberately public local fixtures. No license. Run in free mode using an empty APPJARS_LICENSE_FOLDER, never read local license files.
5. Stay below free limits: two users (admin/support), one custom navigation entry (Orders; module entries and groups are exempt), one system configuration (five total allowed). Activity Log: log only meaningful order changes, no debug flood; no licensed live mode. Confirm current limits through docs.
6. Use AppJar service APIs for their data; JDBC is fine for our own order tables. Enforce authorization at routes AND service writes, not just hidden menus.
7. Done means Maven build, actual boot, functional checks; never claim browser checks you did not run. Update STATUS.md with results and limitations.
