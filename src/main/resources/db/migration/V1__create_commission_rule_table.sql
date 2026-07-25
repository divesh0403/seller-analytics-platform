CREATE TABLE commission_rule (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    category        VARCHAR(255) NOT NULL,
    seller_tier     VARCHAR(255) NOT NULL,
    commission_rate DOUBLE       NOT NULL,
    effective_from  DATE         NOT NULL,
    effective_to    DATE,
    -- MySQL has no partial indexes; this generated column is 1 only for the
    -- open-ended (currently-active) row and NULL otherwise. Because MySQL
    -- treats NULLs as distinct in a unique index, the constraint below allows
    -- many historical rows but at most one open-ended rule per category/tier.
    is_active_flag  TINYINT GENERATED ALWAYS AS (IF(effective_to IS NULL, 1, NULL)) STORED,
    CONSTRAINT ux_commission_rule_active UNIQUE (category, seller_tier, is_active_flag)
);
