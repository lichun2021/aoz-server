-- V009+ before opening_event_order exists. Every historical order lacks an explicit binding.
-- Read only. A candidate match is not proof of a purchase and must not be auto-adopted.
START TRANSACTION READ ONLY;
SELECT user_id,buy_status,buy_time,claimed_mask,'review-unbound-flag' AS disposition
FROM user_first_purchase_kaidi WHERE buy_status<>0 OR claimed_mask<>0;
SELECT id,user_id,activity_id,gid,levels,'review-existing-entitlement' AS disposition
FROM user_open_fund_activity WHERE gid>0 OR LENGTH(levels)>0;
SELECT p.id,p.user_id,p.gid,p.payment_type,p.status,COUNT(r.id) AS matching_records,
       'review-unbound' AS disposition
FROM payment_order p LEFT JOIN payment_record r
 ON r.game_order_id=p.order_id AND r.user_id=p.user_id AND r.gid=p.gid
WHERE p.payment_type IN (3,133) OR p.gid=10001
GROUP BY p.id,p.user_id,p.gid,p.payment_type,p.status;
SELECT r.id,r.user_id,r.gid,r.package_activity,COUNT(p.id) AS candidate_orders,
       CASE WHEN COUNT(p.id)>1 THEN 'review-ambiguous-order-number'
            WHEN COUNT(p.id)=0 THEN 'review-orphan-record'
            ELSE 'review-unbound-record' END AS disposition
FROM payment_record r LEFT JOIN payment_order p ON p.order_id=r.game_order_id
WHERE r.type IN (3,133) OR r.gid=10001 OR EXISTS(
    SELECT 1 FROM payment_order x WHERE x.order_id=r.game_order_id AND x.payment_type IN (3,133))
GROUP BY r.id,r.user_id,r.gid,r.package_activity;
ROLLBACK;
