-- STEP 3 (optional): about 800 sample stock movements spread over the last 400 days,
-- so the report charts have something to show. Run it AFTER step 2, and ideally after you
-- have created a few staff accounts, because the movements are spread across enabled users.
-- More of the sample history is recent than old, so the daily and weekly charts look busy.
-- It only adds history rows; it does not change any product's current quantity.
-- To remove it later:  DELETE FROM inventory.stock_movements;

INSERT INTO inventory.stock_movements (product_id, user_id, change_amount, created_at)
WITH RECURSIVE n AS (
    SELECT 1 AS i
    UNION ALL
    SELECT i + 1 FROM n WHERE i < 800
),
p AS (SELECT id, ROW_NUMBER() OVER (ORDER BY id) AS rn FROM inventory.products),
pc AS (SELECT COUNT(*) AS c FROM inventory.products),
u AS (SELECT id, ROW_NUMBER() OVER (ORDER BY id) AS rn FROM inventory.users WHERE enabled = 1),
uc AS (SELECT COUNT(*) AS c FROM inventory.users WHERE enabled = 1)
SELECT p.id,
       u.id,
       CASE WHEN RAND() < 0.4 THEN FLOOR(5 + RAND() * 40) ELSE -FLOOR(1 + RAND() * 15) END,
       NOW() - INTERVAL FLOOR(POW(RAND(), 2) * 400) DAY - INTERVAL FLOOR(RAND() * 86400) SECOND
FROM n
JOIN pc
JOIN uc
JOIN p ON p.rn = 1 + (n.i + n.i DIV 3) % pc.c
JOIN u ON u.rn = 1 + (n.i + n.i DIV 5) % uc.c;
