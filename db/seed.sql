-- Sample schema to test the optimizer against a realistic-ish dataset.

CREATE TABLE IF NOT EXISTS customers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(150),
    country VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS orders (
    id SERIAL PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    status VARCHAR(20),
    total_amount NUMERIC(10,2)
);

-- Seed customers
INSERT INTO customers (name, email, country)
SELECT
    'Customer ' || i,
    'customer' || i || '@example.com',
    (ARRAY['US','UK','IN','DE','FR'])[1 + floor(random() * 5)]
FROM generate_series(1, 20000) AS i
ON CONFLICT DO NOTHING;

-- Seed orders (deliberately large + unindexed customer_id/order_date to demonstrate the tool)
INSERT INTO orders (customer_id, order_date, status, total_amount)
SELECT
    1 + floor(random() * 20000),
    DATE '2023-01-01' + (floor(random() * 1000) || ' days')::interval,
    (ARRAY['PENDING','SHIPPED','DELIVERED','CANCELLED'])[1 + floor(random() * 4)],
    round((random() * 500)::numeric, 2)
FROM generate_series(1, 500000) AS i
ON CONFLICT DO NOTHING;

ANALYZE customers;
ANALYZE orders;
