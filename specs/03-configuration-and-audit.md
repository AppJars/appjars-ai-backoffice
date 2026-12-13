# 03 — Runtime settings and audit
- Register one system setting through Configuration Manager: operations.priorityThreshold (numeric USD threshold, default 250). Admin can edit it through the stock System configurations view.
- Orders at or above this threshold display a Priority badge; re-read setting on refresh/navigation so changing it has a visible effect without restart. Include a short threshold explanation in Orders.
- Every saved status transition records actor, order number, old and new status and timestamp through Activity Log. Use its documented service or Log4j2 appender + extraction rules (look up before choosing). Keep enough context in the message to verify it in the stock Activity log view.
- Failed/forbidden transitions do not mutate an order or claim success in audit. Keep local app small; document any transaction limitations.
Acceptance: change status in browser, find exact event in Activity log; edit threshold in stock configuration UI, return to Orders and observe changed priority classification.
