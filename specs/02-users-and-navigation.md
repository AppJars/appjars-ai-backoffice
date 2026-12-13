# 02 — Two roles, one app
- admin is administrator; support is support staff. Use User Manager services, with documented local demo login only. No actual secrets.
- Both can browse/filter orders and change NEW to PROCESSING, PROCESSING to SHIPPED. Only admin can cancel. Enforce these in the order service.
- Dynamic Menu must generate the sidebar. Support sees Orders only (account/logout controls are fine); admin also sees a concise Administration group with Users, Roles, Menu items, System configuration, Activity log. Use real AppJar screens.
- Protect all admin module routes against support direct URL access, not merely navigation. Use User Manager access rules, consulting docs and the previous BI starter if useful.
- Keep generated layout access annotations. Seed menu after routes exist (generated UIInitListener).
Acceptance: login both roles, different menus, support direct admin URLs denied, support cannot cancel via service.
