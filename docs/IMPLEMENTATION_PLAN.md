# Delivery sequence

Existing Boot 4.2.0, Java 21 target, Maven wrapper, empty Initializr application. Preserve these and test on isolated PostgreSQL. Run Maven tests per phase and verify at handover.

## 0 Inspect and plan

Inspect project, actual pom, dependencies and existing SRS or instructions. Record assumptions, file layout, baseline build result, requirement matrix and implementation plan.

## 1 Foundation, database and security

Configure Maven, profiles, Flyway, domain schema foundation, error handling, local assets and app shell. Implement initial admin bootstrap, login, logout, role controls, password change and user tests.

## 2 Catalog and inventory foundation

Category/product pages, REST endpoints, inventory row initialization, movement ledger, opening stock, adjustments, low-stock calculation. Add validation, repository constraints, authorization and tests.

## 3 Manufacturing

Production batches, start, partial output, rejected quantities, completion, cancellation, history. Atomic accepted stock posting, request deduplication, UI/API and PostgreSQL integration tests.

## 4 Sales

Draft/multi-item sales, confirmation, receipts, payments foundation, cancellations. Atomic locking, overselling/rollback/idempotency tests, UI/API.

## 5 Returns and damage

Return registration and admin approval/rejection, damaged vs resellable conditions, on-hand damage and history. Refund/credit and sale-status consistency, duplicate and over-return tests.

## 6 Dashboard and basic reporting

Real KPI queries, alerts, reports and local Chart.js charts; role-sensitive data and time filtering. Run MVP acceptance scenario and reconciliation; document MVP gate.

## 7 Remaining Should features

Customer management, expense management, advanced payment history, financial estimates, filters, employee administration, audit and settings; complete any earlier Should gaps. Implement tests and reconcile all requirement IDs.

## 8 Hardening and handover

Run full test suite and build; test clean disposable database migration, authentication, end-to-end workflows and UI when possible. Complete README, Eclipse setup, deployment, user guide, API docs, Postman collection, backup/restore instructions, requirement coverage and status report. Implement optional Could features only after core quality gate; otherwise document deferred scope.
