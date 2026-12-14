create table expense_voids (
    id bigint generated always as identity primary key,
    expense_id bigint not null unique references expenses(id),
    reason text not null check (length(trim(reason))>0),
    actor_id bigint not null references users(id),
    created_at timestamptz not null default clock_timestamp()
);

create function protect_history() returns trigger language plpgsql as $$
begin
    raise exception 'History is append-only';
end;
$$;
create trigger immutable_audit_logs before update or delete on audit_logs
    for each row execute function protect_history();
create trigger immutable_production_entries before update or delete on production_entries
    for each row execute function protect_history();
create trigger immutable_stock_movements before update or delete on stock_movements
    for each row execute function protect_history();
create trigger immutable_payments before update or delete on payments
    for each row execute function protect_history();
create trigger immutable_damage_records before update or delete on damage_records
    for each row execute function protect_history();
create trigger immutable_expenses before update or delete on expenses
    for each row execute function protect_history();
create trigger immutable_expense_voids before update or delete on expense_voids
    for each row execute function protect_history();

create unique index one_admin on users(role) where role='ADMIN';
