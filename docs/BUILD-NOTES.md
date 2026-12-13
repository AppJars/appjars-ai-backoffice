# Build notes

Workflow: Craft → specs → coding agent (Codex) with AppJars docs → runtime tests → browser checks with `scripts/capture.mjs`.

Verified on 2026-12-13: `mvn package -Pproduction` with six Java tests, startup in production mode, and the browser script (search by order number, detail dialog, NEW → PROCESSING, Activity Log entry, Configuration Manager setting, Dynamic Menu items, and the support role denied the admin routes).
