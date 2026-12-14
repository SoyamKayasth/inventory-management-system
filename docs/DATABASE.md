# PostgreSQL design

Flyway migrations in src/main/resources/db/migration are authoritative. V1 creates the core tables with identity keys, checked money, quantities and statuses, unique identifiers, timestamptz events and foreign keys with no cascading deletion. V2 indexes normalized keys and joins. V3 computes sale balances. V4 projects product status and a union of dated operational flows. V5 adds expense voids and database guards against rewriting append-only history. Apply new changes as higher numbered migrations. Hibernate validates at startup.

```mermaid
erDiagram
    categories ||--o{ products : groups
    products ||--|| inventory : holds
    products ||--o{ stock_movements : changes
    products ||--o{ production_batches : schedules
    production_batches ||--o{ production_entries : records
    production_batches o|--o{ expenses : associates
    expenses ||--o| expense_voids : corrects
    customers o|--o{ sales : purchases
    sales ||--|{ sale_items : includes
    products ||--o{ sale_items : identifies
    sales ||--o{ payments : settles
    sales ||--o{ product_returns : credits
    product_returns ||--|{ return_items : classifies
    sale_items ||--o{ return_items : references
    return_items o|--o| damage_records : explains
    products ||--o{ damage_records : suffers
    users ||--o{ operation_requests : submits
    users ||--o{ system_settings : updates
    users ||--o{ audit_logs : performs
    users ||--o{ stock_movements : posts
```

Operations creates a UUID registry row with INSERT ON CONFLICT DO NOTHING. A competing submission waits for the winner. The subsequent statement sees the committed actor, fingerprint and result under READ COMMITTED. A different payload or actor conflicts. A rollback releases the UUID. Password-bearing commands use a salted BCrypt digest of the request hash. Never store the incoming payload in audit records.

Lock a parent sale or batch before changing it. Returns take the original sale before the pending request. Sales process products in ascending ID, taking a product lock before its inventory lock. The same lock serializes product edits with confirmation. InventoryService is the only writer of balances and movements. The database checks signed before/after deltas and per-source uniqueness. A rollback removes the full operation including audit. Reports use a repeatable read snapshot. The reconciliation query in BACKUP_RESTORE.md checks ledger sums.

Events reference production entries, sales, returns, damage records or operation requests by reference_type and reference_id. No movement is created for a rejection, a damaged return, a draft or a payment. An inventory row at zero does not imply an opening movement.
