-- Chay mot lan tren database hien tai de bo sung cac phan con thieu.
-- Cac bang da ton tai se duoc bo qua, khong xoa du lieu cu.

CREATE TABLE IF NOT EXISTS stored_images (
    image_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    content_type VARCHAR(50) NOT NULL,
    data BYTEA NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE support_requests
    ADD COLUMN IF NOT EXISTS target_note VARCHAR(250);

CREATE TABLE IF NOT EXISTS product_reviews (
    product_review_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_item_id BIGINT NOT NULL REFERENCES order_items(order_item_id),
    product_id BIGINT NOT NULL REFERENCES products(product_id),
    reviewer_id BIGINT NOT NULL REFERENCES users(user_id),
    rating SMALLINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (order_item_id, reviewer_id)
);

CREATE INDEX IF NOT EXISTS idx_product_reviews_product
    ON product_reviews(product_id);
CREATE INDEX IF NOT EXISTS idx_product_reviews_reviewer
    ON product_reviews(reviewer_id);
