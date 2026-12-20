-- Run with an audited SELECT-only account. Exports internal row IDs, no channel receipt data.
START TRANSACTION READ ONLY;
SELECT k.user_id,k.buy_status,k.claimed_mask,
       CASE WHEN COUNT(p.id)=1 AND MAX(p.status)=2 THEN 'preserve-evidence'
            WHEN MAX(p.status)=3 THEN 'review-sandbox' ELSE 'review-unverified-flag' END AS disposition
FROM user_first_purchase_kaidi k
LEFT JOIN opening_event_order e ON e.user_id=k.user_id AND e.activity_id=9100030 AND e.paid_at IS NOT NULL
LEFT JOIN payment_order p ON p.id=e.order_pk AND p.user_id=k.user_id AND p.payment_type=133
 AND e.paid_at DIV 1000=k.buy_time AND p.gid=e.gid AND p.gid=10001 AND p.status IN (2,3) AND LENGTH(p.source_order_id)>0
WHERE k.buy_status<>0 OR k.claimed_mask<>0
GROUP BY k.user_id,k.buy_status,k.claimed_mask;

SELECT f.id,f.user_id,f.activity_id,f.gid,f.levels,
       CASE WHEN COUNT(p.id)=1 AND MAX(p.status)=2 THEN 'preserve-evidence'
            WHEN MAX(p.status)=3 THEN 'review-sandbox' ELSE 'review-ambiguous' END AS disposition
FROM user_open_fund_activity f
LEFT JOIN payment_record r ON r.user_id=f.user_id AND r.gid=f.gid AND r.package_activity=f.activity_id
LEFT JOIN payment_order p ON p.user_id=f.user_id AND p.gid=f.gid AND p.order_id=r.game_order_id
 AND p.payment_type=3 AND p.status IN (2,3,-3)
WHERE f.gid>0 OR LENGTH(f.levels)>0
GROUP BY f.id,f.user_id,f.activity_id,f.gid,f.levels;

SELECT p.id,p.user_id,p.gid,p.payment_type,p.status,'review-unbound' AS disposition
FROM payment_order p LEFT JOIN opening_event_order e
 ON e.order_pk=p.id AND e.user_id=p.user_id AND e.gid=p.gid
WHERE (p.payment_type IN (3,133) OR p.gid=10001)
 AND (e.order_pk IS NULL OR (p.status IN (2,3,-3) AND e.paid_at IS NULL));
SELECT p.id,p.user_id,p.gid,p.status,'review-ambiguous-order-number' AS disposition
FROM payment_order p JOIN (SELECT order_id FROM payment_order WHERE order_id IS NOT NULL
GROUP BY order_id HAVING COUNT(*)>1) d ON d.order_id=p.order_id
WHERE p.payment_type IN (3,133) OR p.gid=10001;
ROLLBACK;
