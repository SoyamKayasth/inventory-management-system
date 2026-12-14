create table users (
    id bigint generated always as identity primary key,
    username varchar(50) not null unique,
    password_hash varchar(100) not null,
    display_name varchar(150) not null,
    role varchar(20) not null check(role in ('ADMIN','EMPLOYEE')),
    active boolean not null default true,
    revision bigint not null default 0,
    created_at timestamptz not null default clock_timestamp(),
    updated_at timestamptz not null default clock_timestamp()
);

create table categories (
    id bigint generated always as identity primary key,
    name varchar(150) not null unique,
    description text,
    active boolean not null default true,
    created_at timestamptz not null default clock_timestamp(),
    updated_at timestamptz not null default clock_timestamp()
);

create table products (
    id bigint generated always as identity primary key,
    sku varchar(50) not null unique,
    name varchar(150) not null,
    category_id bigint not null references categories(id),
    description text,
    unit varchar(30) not null,
    manufacturing_cost numeric(14,2) check(manufacturing_cost>=0),
    selling_price numeric(14,2) not null check(selling_price>=0) default 0,
    minimum_stock integer not null check(minimum_stock>=0) default 0,
    active boolean not null default true,
    created_at timestamptz not null default clock_timestamp(),
    updated_at timestamptz not null default clock_timestamp()
);

create table inventory (
    id bigint generated always as identity primary key,
    product_id bigint not null unique references products(id),
    available_quantity integer not null check(available_quantity>=0) default 0,
    version bigint not null default 0,
    last_updated timestamptz not null default clock_timestamp()
);

create table production_batches (
    id bigint generated always as identity primary key,
    batch_number varchar(50) not null unique,
    product_id bigint not null references products(id),
    planned_quantity integer not null check(planned_quantity>0) default 0,
    completed_quantity integer not null check(completed_quantity>=0) default 0,
    rejected_quantity integer not null check(rejected_quantity>=0) default 0,
    cancelled_quantity integer not null check(cancelled_quantity>=0) default 0,
    production_status varchar(30) not null check(production_status in ('PLANNED','IN_PROGRESS','PARTIALLY_COMPLETED','COMPLETED','CANCELLED')),
    scheduled_date date,
    start_date date,
    completion_date date,
    total_cost numeric(14,2) check(total_cost>=0),
    reason text,
    created_by bigint not null references users(id),
    created_at timestamptz not null default clock_timestamp(),
    updated_at timestamptz not null default clock_timestamp(),
    check(completed_quantity::bigint+rejected_quantity+cancelled_quantity<=planned_quantity)
);

create table production_entries (
    id bigint generated always as identity primary key,
    batch_id bigint not null references production_batches(id),
    request_id uuid not null unique,
    accepted_quantity integer not null check(accepted_quantity>=0) default 0,
    rejected_quantity integer not null check(rejected_quantity>=0) default 0,
    recorded_by bigint not null references users(id),
    recorded_at timestamptz not null default clock_timestamp(),
    check(accepted_quantity::bigint+rejected_quantity>0)
);

create table customers (
    id bigint generated always as identity primary key,
    name varchar(150) not null,
    phone varchar(30),
    email varchar(150),
    address text,
    active boolean not null default true,
    created_at timestamptz not null default clock_timestamp(),
    updated_at timestamptz not null default clock_timestamp()
);

create table sales (
    id bigint generated always as identity primary key,
    invoice_number varchar(50) not null unique,
    request_id uuid not null unique,
    customer_id bigint references customers(id),
    subtotal numeric(14,2) not null check(subtotal>=0) default 0,
    discount numeric(14,2) not null check(discount>=0) default 0,
    tax_amount numeric(14,2) not null check(tax_amount>=0) default 0,
    total_amount numeric(14,2) not null check(total_amount>=0) default 0,
    sale_status varchar(30) not null check(sale_status in ('DRAFT','COMPLETED','PARTIALLY_RETURNED','RETURNED','CANCELLED')),
    payment_status varchar(30) not null check(payment_status in ('PENDING','PARTIALLY_PAID','PAID','REFUNDED')),
    sold_by bigint not null references users(id),
    sale_date timestamptz,
    cancelled_at timestamptz,
    reason text,
    created_at timestamptz not null default clock_timestamp(),
    updated_at timestamptz not null default clock_timestamp(),
    check(discount<=subtotal and total_amount=subtotal-discount+tax_amount)
);

create table sale_items (
    id bigint generated always as identity primary key,
    sale_id bigint not null references sales(id),
    product_id bigint not null references products(id),
    quantity integer not null check(quantity>0) default 0,
    unit_price numeric(14,2) not null check(unit_price>=0) default 0,
    unit_cost numeric(14,2) check(unit_cost>=0),
    subtotal numeric(14,2) not null check(subtotal>=0) default 0,
    allocated_discount numeric(14,2) not null check(allocated_discount>=0) default 0,
    unique(sale_id,product_id), check(allocated_discount<=subtotal)
);

create table payments (
    id bigint generated always as identity primary key,
    sale_id bigint not null references sales(id),
    request_id uuid not null unique,
    amount numeric(14,2) not null check(amount>0) default 0,
    method varchar(30) not null check(method in ('CASH','UPI','CARD','BANK_TRANSFER','OTHER')),
    kind varchar(10) not null check(kind in ('RECEIPT','REFUND')),
    reference varchar(100),
    recorded_by bigint not null references users(id),
    recorded_at timestamptz not null default clock_timestamp()
);

create table product_returns (
    id bigint generated always as identity primary key,
    sale_id bigint not null references sales(id),
    request_id uuid not null unique,
    return_status varchar(20) not null check(return_status in ('PENDING','APPROVED','REJECTED')),
    reason text not null,
    refund_amount numeric(14,2) not null check(refund_amount>=0) default 0,
    requested_by bigint not null references users(id),
    approved_by bigint references users(id),
    created_at timestamptz not null default clock_timestamp(),
    approved_at timestamptz
);

create table return_items (
    id bigint generated always as identity primary key,
    return_id bigint not null references product_returns(id),
    sale_item_id bigint not null references sale_items(id),
    quantity integer not null check(quantity>0) default 0,
    condition varchar(20) not null check(condition in ('RESELLABLE','DAMAGED')),
    allocated_refund numeric(14,2) not null check(allocated_refund>=0) default 0
);

create table damage_records (
    id bigint generated always as identity primary key,
    product_id bigint not null references products(id),
    quantity integer not null check(quantity>0) default 0,
    source varchar(20) not null check(source in ('ON_HAND','RETURN')),
    return_item_id bigint unique references return_items(id),
    reason text not null,
    recorded_by bigint not null references users(id),
    recorded_at timestamptz not null default clock_timestamp(),
    request_id uuid not null unique
);

create table expenses (
    id bigint generated always as identity primary key,
    category varchar(100) not null,
    amount numeric(14,2) not null check(amount>0) default 0,
    expense_date date not null,
    description text not null,
    production_batch_id bigint references production_batches(id),
    cost_treatment varchar(30) not null check(cost_treatment in ('OPERATING','IN_COGS')),
    created_by bigint not null references users(id),
    created_at timestamptz not null default clock_timestamp()
);

create table audit_logs (
    id bigint generated always as identity primary key,
    actor_id bigint references users(id),
    action varchar(100) not null,
    entity_type varchar(50) not null,
    entity_id bigint not null default 0,
    details text not null,
    created_at timestamptz not null default clock_timestamp()
);

create table system_settings (
    id bigint generated always as identity primary key,
    key varchar(50) not null unique,
    value varchar(150) not null,
    updated_by bigint not null references users(id),
    updated_at timestamptz not null default clock_timestamp()
);

create table operation_requests (
    id bigint generated always as identity primary key,
    request_id uuid not null unique,
    actor_id bigint not null references users(id),
    fingerprint varchar(100) not null,
    result_id bigint,
    created_at timestamptz not null default clock_timestamp()
);

create table stock_movements (
    id bigint generated always as identity primary key,
    product_id bigint not null references products(id),
    movement_type varchar(30) not null check(movement_type in ('OPENING_STOCK','PRODUCTION_IN','SALE_OUT','RETURN_IN','DAMAGE_OUT','ADJUSTMENT_IN','ADJUSTMENT_OUT','SALE_REVERSAL')),
    quantity integer not null check(quantity>0) default 0,
    stock_before integer not null check(stock_before>=0) default 0,
    stock_after integer not null check(stock_after>=0) default 0,
    reference_type varchar(30) not null,
    reference_id bigint not null default 0,
    remarks text,
    performed_by bigint not null references users(id),
    created_at timestamptz not null default clock_timestamp(),
    unique(product_id,movement_type,reference_type,reference_id),
    check(stock_after-stock_before=case when movement_type in ('SALE_OUT','DAMAGE_OUT','ADJUSTMENT_OUT') then -quantity else quantity end)
);
