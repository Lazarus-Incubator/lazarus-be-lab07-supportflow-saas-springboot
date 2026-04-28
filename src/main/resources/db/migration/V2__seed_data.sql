insert into customers (id, legal_name, trade_name, ruc_or_tax_id, status, support_plan, created_at, updated_at)
values
    (1, 'ACME Corp S.A.', 'ACME Corp', '20111111111', 'ACTIVE', 'ENTERPRISE', '2026-01-10T12:00:00Z', '2026-01-10T12:00:00Z'),
    (2, 'Globex Peru S.A.C.', 'GLOBEX Peru', '20222222222', 'ACTIVE', 'BUSINESS', '2026-01-10T12:05:00Z', '2026-01-10T12:05:00Z'),
    (3, 'Innova Retail S.A.', 'INNOVA Retail', '20333333333', 'SUSPENDED', 'BASIC', '2026-01-10T12:10:00Z', '2026-01-10T12:10:00Z');

insert into products (id, name, code, status, created_at, updated_at)
values
    (1, 'Billing Cloud', 'BILLING_CLOUD', 'ACTIVE', '2026-01-10T13:00:00Z', '2026-01-10T13:00:00Z'),
    (2, 'Inventory Hub', 'INVENTORY_HUB', 'ACTIVE', '2026-01-10T13:05:00Z', '2026-01-10T13:05:00Z'),
    (3, 'Legacy Reports', 'LEGACY_REPORTS', 'DEPRECATED', '2026-01-10T13:10:00Z', '2026-01-10T13:10:00Z');

insert into users (id, full_name, email, password_hash, role, status, customer_id, created_at, updated_at)
values
    (1, 'System Administrator', 'admin@supportflow.com', '$2a$10$2/0W8yw2rnkYK5JtlzTY5ugwGwCX.luHCuP0rLAkMt1J7iMYWX5Dq', 'ADMIN', 'ACTIVE', null, '2026-01-10T14:00:00Z', '2026-01-10T14:00:00Z'),
    (2, 'Support Manager', 'manager@supportflow.com', '$2a$10$2/0W8yw2rnkYK5JtlzTY5ugwGwCX.luHCuP0rLAkMt1J7iMYWX5Dq', 'SUPPORT_MANAGER', 'ACTIVE', null, '2026-01-10T14:00:00Z', '2026-01-10T14:00:00Z'),
    (3, 'Ana Torres', 'agent.ana@supportflow.com', '$2a$10$2/0W8yw2rnkYK5JtlzTY5ugwGwCX.luHCuP0rLAkMt1J7iMYWX5Dq', 'SUPPORT_AGENT', 'ACTIVE', null, '2026-01-10T14:00:00Z', '2026-01-10T14:00:00Z'),
    (4, 'Luis Perez', 'agent.luis@supportflow.com', '$2a$10$2/0W8yw2rnkYK5JtlzTY5ugwGwCX.luHCuP0rLAkMt1J7iMYWX5Dq', 'SUPPORT_AGENT', 'ACTIVE', null, '2026-01-10T14:00:00Z', '2026-01-10T14:00:00Z'),
    (5, 'Carla ACME', 'cliente.acme@acme.com', '$2a$10$2/0W8yw2rnkYK5JtlzTY5ugwGwCX.luHCuP0rLAkMt1J7iMYWX5Dq', 'CUSTOMER_USER', 'ACTIVE', 1, '2026-01-10T14:00:00Z', '2026-01-10T14:00:00Z'),
    (6, 'Bruno GLOBEX', 'cliente.globex@globex.com', '$2a$10$2/0W8yw2rnkYK5JtlzTY5ugwGwCX.luHCuP0rLAkMt1J7iMYWX5Dq', 'CUSTOMER_USER', 'ACTIVE', 2, '2026-01-10T14:00:00Z', '2026-01-10T14:00:00Z');

insert into customer_environments (id, customer_id, product_id, name, type, status, external_url, created_at, updated_at)
values
    (1, 1, 1, 'ACME Production', 'PRODUCTION', 'ACTIVE', 'https://acme-prod.example.com', '2026-01-11T09:00:00Z', '2026-01-11T09:00:00Z'),
    (2, 1, 1, 'ACME Staging', 'STAGING', 'ACTIVE', 'https://acme-staging.example.com', '2026-01-11T09:05:00Z', '2026-01-11T09:05:00Z'),
    (3, 2, 2, 'GLOBEX Production', 'PRODUCTION', 'ACTIVE', 'https://globex-prod.example.com', '2026-01-11T09:10:00Z', '2026-01-11T09:10:00Z'),
    (4, 3, 1, 'INNOVA Production', 'PRODUCTION', 'INACTIVE', 'https://innova-prod.example.com', '2026-01-11T09:15:00Z', '2026-01-11T09:15:00Z'),
    (5, 3, 1, 'INNOVA Staging', 'STAGING', 'ACTIVE', 'https://innova-staging.example.com', '2026-01-11T09:20:00Z', '2026-01-11T09:20:00Z');

insert into tickets (
    id, code, customer_id, product_id, environment_id, created_by_id, assigned_to_id, title, description, type, priority, status,
    first_response_due_at, resolution_due_at, first_responded_at, resolved_at, closed_at, created_at, updated_at
)
values
    (1, 'TCK-2026-000001', 1, 1, 1, 5, null, 'Error al descargar facturas', 'El usuario no puede descargar archivos PDF desde Billing Cloud.', 'INCIDENT', 'P2_HIGH', 'OPEN', '2026-02-03T11:00:00Z', '2026-02-03T18:00:00Z', null, null, null, '2026-02-03T10:00:00Z', '2026-02-03T10:00:00Z'),
    (2, 'TCK-2026-000002', 2, 2, 3, 6, null, 'Consulta sobre permisos de inventario', 'El cliente solicita aclaración sobre permisos en Inventory Hub.', 'QUESTION', 'P3_MEDIUM', 'TRIAGED', '2026-02-04T13:00:00Z', '2026-02-05T09:00:00Z', null, null, null, '2026-02-04T09:00:00Z', '2026-02-04T09:30:00Z'),
    (3, 'TCK-2026-000003', 1, 1, 2, 5, 3, 'Creación de usuario auditor', 'Se requiere alta de un usuario auditor en ambiente staging.', 'SERVICE_REQUEST', 'P1_CRITICAL', 'ASSIGNED', '2026-02-05T08:15:00Z', '2026-02-05T12:00:00Z', null, null, null, '2026-02-05T08:00:00Z', '2026-02-05T08:20:00Z'),
    (4, 'TCK-2026-000004', 2, 2, 3, 6, 4, 'Inventario desincronizado', 'Los saldos del dashboard no coinciden con los movimientos recientes.', 'INCIDENT', 'P2_HIGH', 'IN_PROGRESS', '2026-02-06T11:00:00Z', '2026-02-06T18:00:00Z', '2026-02-06T10:20:00Z', null, null, '2026-02-06T10:00:00Z', '2026-02-06T10:25:00Z'),
    (5, 'TCK-2026-000005', 1, 1, 1, 5, 3, 'Validación pendiente de configuración', 'Se requiere confirmación del cliente sobre parámetros fiscales antes de continuar.', 'CHANGE_REQUEST', 'P3_MEDIUM', 'WAITING_CUSTOMER', '2026-02-07T12:00:00Z', '2026-02-08T08:00:00Z', '2026-02-07T09:30:00Z', null, null, '2026-02-07T08:00:00Z', '2026-02-07T10:00:00Z'),
    (6, 'TCK-2026-000006', 2, 2, 3, 6, 4, 'Ajuste de roles en almacén', 'Se aplicó una corrección de permisos y se comparte el detalle.', 'SERVICE_REQUEST', 'P4_LOW', 'RESOLVED', '2026-02-08T17:00:00Z', '2026-02-11T09:00:00Z', '2026-02-08T10:10:00Z', '2026-02-08T15:00:00Z', null, '2026-02-08T09:00:00Z', '2026-02-08T15:00:00Z'),
    (7, 'TCK-2026-000007', 1, 1, 1, 5, 3, 'Incidencia histórica cerrada', 'Caso cerrado utilizado como referencia de flujo.', 'QUESTION', 'P4_LOW', 'CLOSED', '2026-02-09T17:00:00Z', '2026-02-12T09:00:00Z', '2026-02-09T10:00:00Z', '2026-02-09T14:30:00Z', '2026-02-10T08:00:00Z', '2026-02-09T09:00:00Z', '2026-02-10T08:00:00Z');

insert into ticket_comments (id, ticket_id, author_id, visibility, body, created_at, updated_at)
values
    (1, 2, 2, 'INTERNAL', 'Se validó la clasificación del ticket y quedó listo para asignación.', '2026-02-04T09:20:00Z', '2026-02-04T09:20:00Z'),
    (2, 4, 4, 'PUBLIC', 'Estamos revisando los movimientos recientes del inventario para aislar el problema.', '2026-02-06T10:25:00Z', '2026-02-06T10:25:00Z'),
    (3, 5, 3, 'PUBLIC', 'Necesitamos que el cliente confirme los parámetros fiscales aplicables antes de seguir.', '2026-02-07T10:00:00Z', '2026-02-07T10:00:00Z'),
    (4, 6, 4, 'PUBLIC', 'Se ajustaron los permisos del almacén y el cambio quedó desplegado.', '2026-02-08T15:00:00Z', '2026-02-08T15:00:00Z'),
    (5, 7, 3, 'PUBLIC', 'La incidencia quedó solucionada y validada con el equipo del cliente.', '2026-02-09T14:30:00Z', '2026-02-09T14:30:00Z');

select setval(pg_get_serial_sequence('customers', 'id'), 3, true);
select setval(pg_get_serial_sequence('products', 'id'), 3, true);
select setval(pg_get_serial_sequence('users', 'id'), 6, true);
select setval(pg_get_serial_sequence('customer_environments', 'id'), 5, true);
select setval(pg_get_serial_sequence('tickets', 'id'), 7, true);
select setval(pg_get_serial_sequence('ticket_comments', 'id'), 5, true);
select setval('ticket_number_seq', 7, true);
