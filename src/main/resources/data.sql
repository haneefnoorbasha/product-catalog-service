-- Seed data for local development / H2
INSERT INTO products (name, sku, description, price, stock_quantity, category, created_at, updated_at)
VALUES
  ('Wireless Headphones Pro',  'WHP-2024-BLK', 'Premium noise-cancelling wireless headphones',  129.99, 50,  'Electronics',   CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('Ergonomic Office Chair',   'EOC-2024-GRY', 'Lumbar-support mesh chair for long work hours',  349.00, 20,  'Furniture',     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('Stainless Steel Water Bottle', 'SSWB-500-SLV', '500ml insulated bottle, keeps cold 24 hrs', 24.99,  200, 'Kitchen',       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('Running Shoes X1',         'RSX1-42-RED',  'Lightweight running shoes, size 42',             89.95,  35,  'Sports',        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('4K Monitor 27"',           'MON-27-4K-BLK','27-inch IPS 4K display, 144Hz refresh rate',    499.00, 15,  'Electronics',   CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('Bamboo Cutting Board',     'BCB-LRG-NAT',  'Large eco-friendly bamboo cutting board',        32.50,  80,  'Kitchen',       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
