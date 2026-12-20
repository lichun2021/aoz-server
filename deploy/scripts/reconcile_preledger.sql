-- V009+ before opening_event_order exists. Every historical order lacks an explicit binding.
-- Read only. A candidate match is not proof of a purchase and must not be auto-adopted.
START TRANSACTION READ ONLY;
SELECT user_id,buy_status,buy_time,claimed_mask,'review-unbound-flag' AS disposition
FROM user_first_purchase_kaidi WHERE buy_status<>0 OR claimed_mask<>0 OR buy_time<>0;
SELECT id,user_id,activity_id,gid,levels,'review-existing-entitlement' AS disposition
FROM user_open_fund_activity WHERE gid>0 OR LENGTH(levels)>0;
SELECT p.id,p.user_id,p.gid,p.payment_type,p.status,COUNT(r.id) AS matching_records,
       'review-unbound' AS disposition
FROM payment_order p LEFT JOIN payment_record r
 ON r.game_order_id=p.order_id AND r.user_id=p.user_id AND r.gid=p.gid
WHERE p.payment_type IN (3,133) OR p.gid=10001
GROUP BY p.id,p.user_id,p.gid,p.payment_type,p.status;
SELECT r.id,r.user_id,r.gid,r.package_activity,COUNT(p.id) AS candidate_orders,
       CASE WHEN COUNT(p.id)=1 AND MAX(IF(p.user_id=r.user_id AND p.gid=r.gid AND p.payment_type=r.type
                AND BINARY p.order_id=BINARY r.game_order_id,1,0))=0 THEN 'review-owner-product'
            WHEN COUNT(p.id)>1 THEN 'review-ambiguous-order-number'
            WHEN COUNT(p.id)=0 THEN 'review-orphan-record'
            ELSE 'review-unbound-record' END AS disposition
FROM payment_record r LEFT JOIN payment_order p ON p.order_id=r.game_order_id
WHERE r.type IN (3,133) OR r.gid=10001 OR EXISTS(
    SELECT 1 FROM payment_order x WHERE x.order_id=r.game_order_id AND x.payment_type IN (3,133))
GROUP BY r.id,r.user_id,r.gid,r.package_activity;
SELECT l.id,l.user_id,l.act_id,'review-line-only' AS disposition FROM user_accl_line_data l
LEFT JOIN user_accl_task_act t ON t.user_id=l.user_id AND t.act_id=l.act_id WHERE t.id IS NULL
UNION ALL
SELECT t.id,t.user_id,t.act_id,'review-task-only' FROM user_accl_task_act t
LEFT JOIN user_accl_line_data l ON l.user_id=t.user_id AND l.act_id=t.act_id WHERE l.id IS NULL;
SELECT id,user_id,gid,'review-legacy-token' AS disposition FROM payment_order WHERE payment_type=3 AND status=-3;
-- On a partial upgrade the activity ledger may already exist. Execute only SELECT.
SET @gift_read=IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema='doomsday_activity'
   AND table_name='opening_gift_debit'), 'WITH local_server AS (
    SELECT CAST(SUBSTRING_INDEX(DATABASE(),''game'',-1) AS UNSIGNED) AS sid
)
SELECT p.id,p.user_id,p.status,''review-gift-order'' AS disposition
FROM payment_order p CROSS JOIN local_server s
LEFT JOIN doomsday_activity.opening_gift_debit d ON d.server_id=s.sid AND d.order_pk=p.id
WHERE p.source=''giftcard'' AND (p.status IS NULL OR p.status<>3 OR d.order_pk IS NULL OR NOT (d.user_id<=>p.user_id)
      OR d.refunded<>0 OR d.amount<=0 OR NOT (d.amount<=>ROUND(p.ammount,2)))
UNION ALL
SELECT d.order_pk,d.user_id,p.status,''review-gift-debit''
FROM doomsday_activity.opening_gift_debit d JOIN local_server s ON s.sid=d.server_id
LEFT JOIN payment_order p ON p.id=d.order_pk
WHERE p.id IS NULL OR NOT (d.user_id<=>p.user_id) OR d.amount<=0 OR NOT (d.amount<=>ROUND(p.ammount,2))
   OR NOT (((d.refunded=0 AND p.status=3 AND BINARY p.source=''giftcard'')
        OR (d.refunded=1 AND p.status=0)) IS TRUE)',
   'SELECT id,user_id,status,''review-preledger-gift'' AS disposition FROM payment_order WHERE source=''giftcard''');
PREPARE gift_audit FROM @gift_read;
EXECUTE gift_audit;
DEALLOCATE PREPARE gift_audit;
ROLLBACK;
