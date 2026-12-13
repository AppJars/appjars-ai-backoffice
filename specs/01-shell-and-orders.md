# 01 — Operations workspace
Goal: a compact internal order backoffice, evoking the functional feel of Retool without copying its assets.
- App name Operations; fictional merchant Trailhead Supply. Neutral gray sidebar, white work area, blue #2563EB actions, small typography, fine borders, compact data grid. No violet or third-party logos. System fonts, plain CSS.
- Orders is the landing page and primary Dynamic Menu entry. Show a clear title, brief context and 3 useful counts; a searchable grid with order number, customer, date, total USD and status.
- Filters: text search (order/customer/email), status and optional date range; clear/reset. Empty state.
- Selecting an order opens a detail dialog or page showing customer, shipping address, ordered products with quantities/prices, total and status. Save an allowed status transition and show confirmation. Keep the workflow simple: NEW -> PROCESSING -> SHIPPED; cancellation before shipment allowed. Never ship cancelled orders.
- Persist own tables in H2. Fixed seed of ~40 realistic orders from December 2026, 1–3 items each, @example.com addresses; totals match items. Idempotent seed. Demo data must not require external calls.
Acceptance: search/status filter work, detail agrees with list, valid changes persist on refresh and invalid transitions are rejected by the service.
