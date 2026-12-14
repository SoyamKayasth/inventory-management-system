# Verification report · 14 December 2026

## Environment and commands

Windows 11 amd64, JDK 23.0.2 compiling for Java 21, Maven wrapper 3.10.2, Spring Boot 4.2.0, local PostgreSQL 18.7 binaries and ephemeral loopback ports. The test harness creates randomly password-protected clusters with initdb and pg_ctl, then stops and removes them. The tests do not require credentials for inventory_db. Docker was unavailable. The Testcontainers fallback was not exercised.

* `.\mvnw.cmd -v` succeeded with Maven cache access. The untouched `.\mvnw.cmd test -q` ran one context test and failed with “Failed to determine a suitable driver class”. No database had been configured.
* `.\mvnw.cmd test-compile -q` resolved the new dependencies. The initial test setup needed fixes for initdb password input on Windows, inherited pg_ctl handles and a locked output file. Interrupted disposable clusters were checked and removed. Subsequent Maven test runs passed the Spring context with Flyway and Hibernate validation.
* Initial workflow tests revealed a repository proxy field access error. The service now uses an accessor. The next run passed 5 of 5. The expanded suite caught HTTP 201 on a settings upsert. After correction, verify passed 10 of 10 including restore. Strict validation exposed incorrect HTTP 500 handling of fractional quantities. The corrected run passed 13 of 13.
* Final `.\mvnw.cmd verify -B` completed in 1 min 46 s. **15 tests passed, 0 failed, 0 errors, 0 skipped.** CapacityTests 1, InventoryManagementSystemApplicationTests 1, AllocationTest 1 and WorkflowTests 12. Surefire reports are under target/surefire-reports. Both fresh schemas applied V1 through V5. Two supplemental Maven metadata feeds returned HTTP 401 warnings. Dependency resolution and packaging succeeded.
* Spring Boot repackaged target/inventory-management-system-0.0.1-SNAPSHOT.jar, 63,890,360 bytes. SHA-256 `067D5B2642C1C3541F5AC670B599E282FEFA73FFE06830252848782541320036`. The application ran under the test harness with embedded Tomcat. A production JAR launch against a business database was not attempted.

## Acceptance evidence

Cases | Automated evidence
---|---
TC-01–02 | Valid and incorrect logins, logout, changed password, disabled account and invalidated sessions. A loopback HTTP client fetched CSRF, logged in, refreshed the token, submitted a category and read the rendered page with its session cookie.
TC-03–04 | Normalized duplicate SKU rejected, inventory initialized at zero.
TC-05–10 | Plan 100, accept 60, reject 5, confirm 35 remaining, accept 35, replay the UUID. Stock stays at 95. Concurrent identical output posts once. A conflicting replay fails.
TC-11–15 | Sell 40 to reach 55, reject 60, approve a return of 5 to reach 60, damage 10 to reach 50, sell 50 to reach zero. Balance and movement sums reconcile at each checkpoint.
TC-16 | Employee writes, approval, expense and profit access denied. CSRF required. Responses omit cost and finance fields.
TC-17 | Two transactions race for the final unit with separate sale IDs. One succeeds, one conflicts and exactly one sale-out remains. Both threads use an authenticated owner principal.
TC-18 | A second insufficient line after a valid first line rolls back prior postings and leaves the draft intact. This uses the specified multi-line failure variant. No database outage was simulated.
TC-19 | February fixture spans Kolkata midnight boundaries, a January sale reversed in February and a February return. Net sold 1, net revenue INR 10 and missing-cost profit unknown.
TC-20 | pg_dump custom archive restored with pg_restore into a fresh drill database in the disposable cluster. A separate connection verified 26 available units on the restored product. No operational backup, off-site restore or time objective certification.

Further checks include MVC production and multi-line sale forms, payment and receipt rendering, local WebJar assets, cancellation, rejections, late price changes, rounding, damaged returns, overpayment and over-refund limits, expense voids, role checks and page size.

## Capacity sample

CapacityTests inserts 10,000 synthetic products with zero stock in a separate disposable database. One warm-up inventory request precedes 20 simultaneous MockMvc inventory reads from distinct mock employee principals on different pages. All returned 200. Median 801 ms, p95 853 ms, maximum 869 ms. The database count took 46 ms. These results meet the proposed thresholds for this sample only. They exclude network and browser painting, login and sustained mixed write traffic. Repeat on target hardware before making a capacity commitment.

## Open checks

Exercise desktop and mobile browsers, keyboard use, JavaScript search, charts and print preview, Postman, JDK 21 execution and production TLS. Confirm owner acceptance, retention schedule and recovery objectives. No tests were disabled to produce the final build.
