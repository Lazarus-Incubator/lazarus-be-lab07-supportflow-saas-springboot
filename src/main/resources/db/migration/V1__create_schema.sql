create sequence if not exists ticket_number_seq start with 1 increment by 1;

create table customers (
    id bigserial primary key,
    legal_name varchar(180) not null,
    trade_name varchar(180) not null,
    ruc_or_tax_id varchar(40) not null unique,
    status varchar(30) not null,
    support_plan varchar(30) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table products (
    id bigserial primary key,
    name varchar(150) not null,
    code varchar(50) not null unique,
    status varchar(30) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table users (
    id bigserial primary key,
    full_name varchar(150) not null,
    email varchar(180) not null unique,
    password_hash varchar(255) not null,
    role varchar(30) not null,
    status varchar(30) not null,
    customer_id bigint null references customers (id),
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table customer_environments (
    id bigserial primary key,
    customer_id bigint not null references customers (id),
    product_id bigint not null references products (id),
    name varchar(150) not null,
    type varchar(30) not null,
    status varchar(30) not null,
    external_url varchar(255),
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table tickets (
    id bigserial primary key,
    code varchar(30) not null unique,
    customer_id bigint not null references customers (id),
    product_id bigint not null references products (id),
    environment_id bigint null references customer_environments (id),
    created_by_id bigint not null references users (id),
    assigned_to_id bigint null references users (id),
    title varchar(180) not null,
    description varchar(4000) not null,
    type varchar(30) not null,
    priority varchar(30) not null,
    status varchar(30) not null,
    first_response_due_at timestamptz not null,
    resolution_due_at timestamptz not null,
    first_responded_at timestamptz null,
    resolved_at timestamptz null,
    closed_at timestamptz null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table ticket_comments (
    id bigserial primary key,
    ticket_id bigint not null references tickets (id),
    author_id bigint not null references users (id),
    visibility varchar(20) not null,
    body varchar(4000) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create index idx_tickets_customer_id on tickets (customer_id);
create index idx_tickets_assigned_to_id on tickets (assigned_to_id);
create index idx_tickets_status on tickets (status);
create index idx_tickets_priority on tickets (priority);
create index idx_environments_customer_id on customer_environments (customer_id);
create index idx_environments_product_id on customer_environments (product_id);
