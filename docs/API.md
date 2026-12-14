# Session API

Use the Postman collection with a private local environment and cookie jar. Set baseUrl, username and password locally. Get login token uses GET /api/csrf. POST the login form with X-CSRF-TOKEN. Run Refresh CSRF after login and after session changes. Check for a redirect to /dashboard. Supply this new token in the same header on all JSON writes and POST /logout. Do not share the cookie, environment or tokens. Keep CSRF enabled. Use an isolated development database for examples. Send requests individually after adapting IDs and amounts. Running all examples would change records.

Write bodies use camelCase. Include requestId as a UUID. Postman generates a fresh value on each send. Replace it with a fixed UUID before testing a retry. Reuse the exact body, path and account for a replay. A changed command under that UUID conflicts. The id in a successful response identifies the resource or parent aggregate. Detail responses use database-style snake_case field names. Sales items include the sale item id for a return. A return request covers one line and condition. Send another request for a different condition. Use kind REFUND for a negative due balance, with a positive amount. The server calculates credits and totals.

Lists use zero-based page, size 1–100, sort asc or descending ID by default, q, active, category_id, customer_id, product_id, category and status where applicable. The list envelope contains rows, page, size and hasNext. Reports share a combined operational and product summary. period accepts day, week, month, year or custom. Use ISO dates from and to inclusive. Dates override presets. Current stock always represents now. Employees receive no finance section.

Admin writes cover product/category changes, cancellations, adjustments, approval/rejection, refunds, staff, settings and expenses. Operational staff may read catalog/stock, create and post output, draft and confirm sales, record receipts, request returns, register damage and maintain customers. HTTP 400 indicates input errors, 401/403 authentication or permission issues, 404 missing records and 409 conflicting state. Controller errors include a correlation ID.

## Routes

- `GET /api/products`
- `GET /api/products/{id}`
- `POST /api/products`
- `PUT /api/products/{id}`
- `PATCH /api/products/{id}/status`
- `GET /api/categories`
- `POST /api/categories`
- `PUT /api/categories/{id}`
- `GET /api/production`
- `GET /api/production/{id}`
- `POST /api/production`
- `PATCH /api/production/{id}/start`
- `POST /api/production/{id}/entries`
- `PATCH /api/production/{id}/cancel`
- `GET /api/inventory`
- `GET /api/inventory/{id}`
- `GET /api/inventory/low-stock`
- `GET /api/inventory/out-of-stock`
- `GET /api/inventory/movements`
- `POST /api/inventory/opening-stock`
- `POST /api/inventory/adjustments`
- `GET /api/sales`
- `GET /api/sales/{id}`
- `POST /api/sales`
- `POST /api/sales/{id}/confirm`
- `POST /api/sales/{id}/cancel`
- `POST /api/sales/{id}/payments`
- `GET /api/returns`
- `POST /api/returns`
- `PATCH /api/returns/{id}/approve`
- `PATCH /api/returns/{id}/reject`
- `GET /api/damages`
- `POST /api/damages`
- `GET /api/customers`
- `POST /api/customers`
- `PUT /api/customers/{id}`
- `GET /api/expenses`
- `POST /api/expenses`
- `GET /api/dashboard`
- `GET /api/reports/production`
- `GET /api/reports/sales`
- `GET /api/reports/inventory`
- `GET /api/reports/expenses`
- `GET /api/reports/profit`
- `GET /api/users`
- `POST /api/users`
- `PATCH /api/users/{id}/status`
- `POST /api/users/{id}/reset`
- `POST /api/account/password`
- `GET /api/audit`
- `GET /api/settings`
- `POST /api/settings`
- `POST /api/expenses/{id}/void`
