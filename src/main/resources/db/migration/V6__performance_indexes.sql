-- Composite indexes for common seller-scoped filter/sort patterns
-- (e.g. list orders by seller + status, seller dashboards by seller + date,
-- product listings by seller + status).
CREATE INDEX ix_orders_seller_status ON orders (seller_id, status);
CREATE INDEX ix_orders_seller_placed ON orders (seller_id, placed_at);
CREATE INDEX ix_products_seller_status ON products (seller_id, status);
