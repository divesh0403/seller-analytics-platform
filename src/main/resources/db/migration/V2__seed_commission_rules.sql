INSERT INTO commission_rule (category, seller_tier, commission_rate, effective_from, effective_to) VALUES
    ('ELECTRONICS', 'BEGINNER', 8.0,  CURRENT_DATE, NULL),
    ('ELECTRONICS', 'PREMIUM',  6.0,  CURRENT_DATE, NULL),
    ('ELECTRONICS', 'ELITE',    5.0,  CURRENT_DATE, NULL),
    ('FASHION',     'BEGINNER', 12.0, CURRENT_DATE, NULL),
    ('FASHION',     'PREMIUM',  10.0, CURRENT_DATE, NULL),
    ('FASHION',     'ELITE',    8.0,  CURRENT_DATE, NULL),
    ('GROCERY',     'BEGINNER', 3.0,  CURRENT_DATE, NULL),
    ('GROCERY',     'PREMIUM',  2.0,  CURRENT_DATE, NULL),
    ('GROCERY',     'ELITE',    1.5,  CURRENT_DATE, NULL);
