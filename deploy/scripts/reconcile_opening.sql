-- MySQL 8. Run with SELECT-only grants. Never infer a purchase from a flag or a PID.
START TRANSACTION READ ONLY;

WITH owners AS (
    SELECT user_id FROM user_first_purchase_kaidi WHERE buy_status<>0 OR claimed_mask<>0 OR buy_time<>0
    UNION SELECT user_id FROM payment_order WHERE (payment_type=133 OR gid=10001) AND status<>0
    UNION SELECT user_id FROM opening_event_order WHERE activity_id=9100030 AND paid_at IS NOT NULL
    UNION SELECT user_id FROM opening_event_claim WHERE activity_id=9100030
    UNION SELECT user_id FROM payment_record WHERE type=133 OR gid=10001
)
SELECT o.user_id,k.buy_status,k.claimed_mask,
    CASE WHEN k.buy_status=1 AND k.buy_time>0 AND k.claimed_mask BETWEEN 1 AND 7 AND (k.claimed_mask & 1)=1
      AND (SELECT COUNT(*) FROM payment_order x WHERE x.user_id=o.user_id AND (x.payment_type=133 OR x.gid=10001) AND x.status<>0)=1
      AND EXISTS (
        SELECT 1 FROM opening_event_order e JOIN payment_order p ON p.id=e.order_pk
        WHERE e.user_id=o.user_id AND e.activity_id=9100030 AND e.gid=10001 AND e.paid_at DIV 1000=k.buy_time
          AND p.user_id=e.user_id AND p.gid=e.gid AND p.payment_type=133 AND LENGTH(TRIM(p.order_id))>0
          AND LENGTH(TRIM(p.source))>0 AND LENGTH(TRIM(p.source_order_id))>0
          AND (SELECT COUNT(*) FROM payment_order x WHERE x.order_id=p.order_id)=1
          AND (SELECT COUNT(*) FROM payment_order x WHERE x.source_order_id=p.source_order_id)=1
          AND (SELECT COUNT(*) FROM payment_record z WHERE z.game_order_id=p.order_id OR z.source_order_id=p.source_order_id)=1
          AND p.status=2 AND p.source NOT IN ('sandbox_test','giftcard') AND p.payment_channel<>'sandbox'
          AND LENGTH(TRIM(p.payment_channel))>0
          AND (SELECT COUNT(*) FROM payment_record r WHERE r.user_id=p.user_id AND (r.type=133 OR r.gid=10001))=1
          AND EXISTS(SELECT 1 FROM payment_record r WHERE r.user_id=p.user_id AND r.gid=p.gid AND r.type=133
              AND BINARY r.game_order_id=BINARY p.order_id AND BINARY r.source=BINARY p.source
              AND BINARY r.source_order_id=BINARY p.source_order_id))
      AND NOT EXISTS(SELECT 1 FROM opening_event_claim c WHERE c.user_id=o.user_id AND c.activity_id=9100030
            AND (c.reward_kind<>'day' OR c.tier NOT BETWEEN 1 AND 3 OR (k.claimed_mask & (1 << (c.tier-1)))=0))
    THEN 'preserve-evidence'
    WHEN k.buy_status=1 AND k.buy_time>0 AND k.claimed_mask BETWEEN 1 AND 7 AND (k.claimed_mask & 1)=1
      AND (SELECT COUNT(*) FROM payment_order z WHERE z.user_id=k.user_id AND z.payment_type=133 AND z.status<>0)=1
      AND EXISTS(SELECT 1 FROM payment_order p JOIN opening_event_order e ON e.order_pk=p.id
        WHERE e.user_id=k.user_id AND p.user_id=k.user_id AND e.activity_id=9100030 AND p.gid=e.gid AND p.gid=10001
        AND e.paid_at DIV 1000=k.buy_time AND p.payment_type=133 AND p.status=3 AND BINARY p.source='sandbox_test'
        AND p.payment_channel='sandbox' AND BINARY p.source_order_id=BINARY CONCAT('sandbox_test_',p.order_id)
        AND (SELECT COUNT(*) FROM payment_order z WHERE z.order_id=p.order_id OR z.source_order_id=p.source_order_id)=1)
    THEN 'sandbox-local' ELSE 'review-unverified-flag'  END AS disposition
FROM owners o LEFT JOIN user_first_purchase_kaidi k ON k.user_id=o.user_id;

-- One disposition per owner and period. Unresolved paid orders taint all candidates for this owner.
-- Exact fund_payment.xml pairs. Only the MaJia order path writes a login alias
-- to payment_record (PaymentService.buildCommonPaymentRecord, ChannelUtil).
WITH fund_products(gid,channel) AS (
    VALUES ROW(134219108,'camel_google'),
        ROW(134219109,'camel_ios'),
        ROW(134220442,'camel_google_arab'),
        ROW(134220443,'camel_ios_arab'),
        ROW(134221212,'camel_google_arabic'),
        ROW(134220526,'camel_google_zhaoz'),
        ROW(134220527,'camel_ios_zhaoz'),
        ROW(134220571,'camel_onestore'),
        ROW(134220593,'camel_google_taiqi'),
        ROW(134220620,'camel_ios_taiqi'),
        ROW(134220647,'camel_ios_cn'),
        ROW(134224296,'camel_google_vn'),
        ROW(134220684,'camel_appgallery'),
        ROW(134219110,'camel_cn_ios'),
        ROW(134219111,'camel_jk_ios'),
        ROW(134219112,'camel_amazon'),
        ROW(134219113,'camel_zh_ios'),
        ROW(134219114,'camel_taiqi'),
        ROW(134219115,'camel_cn_google'),
        ROW(134220982,'camel_zh2_ios'),
        ROW(134223102,'camel_ch_ios')
), fund_channels(gid,order_channel,record_channel) AS (
    SELECT gid,channel,channel FROM fund_products
    UNION ALL
    SELECT gid,channel,alias_name FROM fund_products CROSS JOIN (
        VALUES ROW('camel_google_cn'),
        ROW('camel_google_cn_taptap'),
        ROW('camel_google_cn_baidu'),
        ROW('camel_google_cn_tencent'),
        ROW('camel_google_cn_3839'),
        ROW('camel_google_cn_baiduyuansheng'),
        ROW('camel_google_cn_kuaishou'),
        ROW('camel_google_cn_xingtu'),
        ROW('camel_google_yuyitt'),
        ROW('camel_google_cn_tiktok'),
        ROW('camel_google_cn_wenming')
    ) AS aliases(alias_name) WHERE channel='camel_google_zhaoz'
), keys_to_check AS (
    SELECT user_id,activity_id FROM user_open_fund_activity WHERE gid<>0 OR LENGTH(levels)>0
    UNION SELECT user_id,activity_id FROM opening_event_order WHERE activity_id<>9100030 AND paid_at IS NOT NULL
    UNION SELECT user_id,activity_id FROM opening_fund_terms WHERE purchase_kind IS NOT NULL
    UNION SELECT user_id,activity_id FROM opening_event_claim WHERE reward_kind='fund'
    UNION SELECT user_id,COALESCE(package_activity,0) FROM payment_record WHERE type=3
    UNION SELECT p.user_id,COALESCE(e.activity_id,0) FROM payment_order p
      LEFT JOIN opening_event_order e ON e.order_pk=p.id WHERE p.payment_type=3 AND p.status<>0
), receipts AS (
    SELECT p.user_id,p.gid,e.activity_id,p.id,t.purchase_kind
    FROM payment_order p JOIN opening_event_order e ON e.order_pk=p.id AND e.user_id=p.user_id AND e.gid=p.gid
    JOIN opening_fund_receipt f ON f.order_pk=p.id AND f.source_order=BINARY p.source_order_id AND BINARY f.source=BINARY p.source
    JOIN opening_channel_receipt h ON h.order_pk=p.id AND h.source_order=BINARY p.source_order_id AND h.source=BINARY p.source
    JOIN opening_fund_terms t ON t.order_pk=p.id AND t.user_id=p.user_id AND t.activity_id=e.activity_id
    JOIN payment_record r ON r.user_id=p.user_id AND r.gid=p.gid AND r.package_activity=e.activity_id
      AND BINARY r.game_order_id=BINARY p.order_id AND BINARY r.source=BINARY p.source AND BINARY r.source_order_id=BINARY p.source_order_id
    JOIN fund_channels fc ON fc.gid=p.gid AND BINARY fc.order_channel=BINARY p.payment_channel
      AND BINARY fc.record_channel=BINARY r.payment_channel
    WHERE e.paid_at>0 AND e.activity_id>0 AND p.payment_type=3 AND r.type=3 AND p.gid>0
      AND p.create_time>=1000*t.begin_sec AND p.create_time<1000*t.end_sec
      AND LENGTH(TRIM(p.order_id))>0 AND LENGTH(TRIM(p.source_order_id))>0 AND LENGTH(TRIM(p.source))>0
      AND (SELECT COUNT(*) FROM payment_order x WHERE x.order_id=p.order_id)=1
      AND (SELECT COUNT(*) FROM payment_order x WHERE x.source_order_id=p.source_order_id)=1
      AND (SELECT COUNT(*) FROM payment_record x WHERE x.game_order_id=p.order_id)=1
      AND (SELECT COUNT(*) FROM payment_record x WHERE x.source_order_id=p.source_order_id)=1
      AND ((BINARY p.source IN ('google','app_store','onestore','amazon','appgallery','cnalipay','wechatpay','taiqi','douyin_pay','payflame')
             AND ((p.status=2 AND BINARY t.purchase_kind='store') OR (p.status=3 AND BINARY t.purchase_kind='store-test')))
        OR (p.status=3 AND BINARY p.source='sandbox_test' AND BINARY t.purchase_kind='local')
        OR (p.status=3 AND BINARY p.source='giftcard' AND BINARY t.purchase_kind='gift'
           AND EXISTS(SELECT 1 FROM doomsday_activity.opening_gift_debit d WHERE d.order_pk=p.id
             AND d.server_id=CAST(SUBSTRING_INDEX(DATABASE(),'game',-1) AS UNSIGNED) AND d.user_id=p.user_id
             AND d.amount=ROUND(p.ammount,2) AND d.amount>0 AND d.refunded=0)))
)
SELECT k.user_id,k.activity_id,a.gid,a.levels,
  CASE WHEN a.gid>0 AND k.activity_id>0
    AND (SELECT COUNT(*) FROM receipts r WHERE r.user_id=k.user_id AND r.activity_id=k.activity_id AND r.gid=a.gid)=1
    AND NOT EXISTS (SELECT 1 FROM payment_order p LEFT JOIN opening_event_order e ON e.order_pk=p.id
      WHERE p.user_id=k.user_id AND p.payment_type=3 AND p.status<>0
      AND (COALESCE(e.activity_id,0)=0 OR e.user_id<>p.user_id OR e.gid<>p.gid
        OR (e.activity_id=k.activity_id AND NOT EXISTS(SELECT 1 FROM receipts r WHERE r.id=p.id))))
    AND NOT EXISTS (SELECT 1 FROM payment_record r WHERE r.user_id=k.user_id AND r.type=3 AND COALESCE(r.package_activity,0)=0)
    AND (SELECT COUNT(*) FROM payment_record r WHERE r.user_id=k.user_id AND r.type=3 AND r.package_activity=k.activity_id)=1
    AND (COALESCE(a.levels,'')='' OR a.levels REGEXP '^[1-9][0-9]*(,[1-9][0-9]*)*$')
    AND (SELECT COUNT(*) FROM opening_event_claim c WHERE c.user_id=k.user_id AND c.activity_id=k.activity_id AND c.reward_kind='fund')
      =IF(COALESCE(a.levels,'')='',0,1+LENGTH(a.levels)-LENGTH(REPLACE(a.levels,',','')))
    AND NOT EXISTS (SELECT 1 FROM opening_event_claim c WHERE c.user_id=k.user_id AND c.activity_id=k.activity_id
        AND c.reward_kind='fund' AND COALESCE(FIND_IN_SET(c.tier,a.levels),0)=0)
  THEN CASE WHEN EXISTS(SELECT 1 FROM receipts x WHERE x.user_id=k.user_id AND x.activity_id=k.activity_id
                  AND x.purchase_kind IN ('local','store-test')) THEN 'sandbox-local' ELSE 'preserve-evidence' END
  ELSE 'review-ambiguous' END AS disposition
FROM keys_to_check k LEFT JOIN user_open_fund_activity a ON a.user_id=k.user_id AND a.activity_id=k.activity_id
UNION ALL
SELECT r.user_id,COALESCE(r.package_activity,0),r.gid,NULL,CONCAT('review-channel-record ',r.id)
FROM payment_record r JOIN payment_order p ON p.order_id=r.game_order_id AND p.user_id=r.user_id AND p.gid=r.gid
LEFT JOIN fund_channels fc ON fc.gid=r.gid AND BINARY fc.order_channel=BINARY p.payment_channel
  AND BINARY fc.record_channel=BINARY r.payment_channel
WHERE r.type=3 AND p.payment_type=3 AND fc.gid IS NULL;

SELECT p.id,p.user_id,p.gid,p.status,'review-unbound' AS disposition
FROM payment_order p LEFT JOIN opening_event_order e ON e.order_pk=p.id AND e.user_id=p.user_id AND e.gid=p.gid
WHERE (p.payment_type IN (3,133) OR p.gid=10001) AND (e.order_pk IS NULL OR ((p.status=0)<>(e.paid_at IS NULL))
    OR (SELECT COUNT(*) FROM payment_order x WHERE x.order_id=p.order_id)<>1);
WITH refs AS (
    SELECT order_pk FROM opening_event_order UNION SELECT order_pk FROM opening_fund_terms
    UNION SELECT order_pk FROM opening_fund_receipt UNION SELECT order_pk FROM opening_channel_receipt
)
SELECT b.order_pk,'review-orphan-binding' AS disposition FROM refs b
LEFT JOIN payment_order p ON p.id=b.order_pk LEFT JOIN opening_event_order e ON e.order_pk=b.order_pk
LEFT JOIN opening_fund_terms t ON t.order_pk=b.order_pk LEFT JOIN opening_fund_receipt f ON f.order_pk=b.order_pk
WHERE p.id IS NULL OR ((p.payment_type IN (3,133) OR e.order_pk IS NOT NULL OR t.order_pk IS NOT NULL OR f.order_pk IS NOT NULL)
 AND (e.order_pk IS NULL OR e.gid<>p.gid OR e.user_id<>p.user_id OR (t.order_pk IS NOT NULL AND (t.activity_id<>e.activity_id OR t.user_id<>p.user_id))
 OR (f.order_pk IS NOT NULL AND (p.payment_type<>3 OR e.paid_at IS NULL OR NOT (f.source_order<=>BINARY p.source_order_id)))));
-- Verify orphan / multiple candidates even if the user entitlement never materialized.
SELECT r.id,r.user_id,r.gid,COUNT(p.id) AS candidate_orders,'review-unmatched-record' AS disposition
FROM payment_record r LEFT JOIN payment_order p ON p.order_id=r.game_order_id
WHERE r.type IN (3,133) OR r.gid=10001
GROUP BY r.id,r.user_id,r.gid
HAVING COUNT(p.id)<>1 OR SUM(IF(p.user_id=r.user_id AND p.gid=r.gid AND p.payment_type=r.type
    AND BINARY p.order_id=BINARY r.game_order_id AND BINARY p.source=BINARY r.source
    AND (r.type<>3 OR (LENGTH(TRIM(p.payment_channel))>0 AND LENGTH(TRIM(r.payment_channel))>0))
    AND BINARY p.source_order_id=BINARY r.source_order_id AND p.status IN (2,3,-3),1,0))<>1;

SELECT b.task_id,b.user_id,b.activity_id,'review-unverified-task' AS disposition
FROM opening_link_binding b LEFT JOIN user_accl_task_act t ON t.id=b.task_id
WHERE t.id IS NULL OR t.user_id<>b.user_id OR t.act_id<>b.activity_id OR t.start<>b.start_sec
   OR b.begin_sec>b.start_sec OR t.end>b.end_sec OR LENGTH(TRIM(b.config_xml))=0
UNION ALL
SELECT t.id,t.user_id,t.act_id,'review-unbound-task' FROM user_accl_task_act t
LEFT JOIN opening_link_binding b ON b.task_id=t.id WHERE b.task_id IS NULL;
SELECT l.id,l.user_id,l.act_id,'review-line-only' AS disposition FROM user_accl_line_data l
LEFT JOIN user_accl_task_act t ON t.user_id=l.user_id AND t.act_id=l.act_id WHERE t.id IS NULL
UNION ALL
SELECT t.id,t.user_id,t.act_id,'review-task-only' FROM user_accl_task_act t
LEFT JOIN user_accl_line_data l ON l.user_id=t.user_id AND l.act_id=t.act_id WHERE l.id IS NULL;
SELECT id,user_id,gid,'review-legacy-token' AS disposition FROM payment_order WHERE payment_type=3 AND status=-3;
SELECT p.id,p.user_id,e.activity_id,'review-pending-period' AS disposition
FROM payment_order p LEFT JOIN opening_event_order e ON e.order_pk=p.id
LEFT JOIN opening_fund_terms t ON t.order_pk=p.id
LEFT JOIN user_open_fund_activity a ON a.user_id=p.user_id AND a.activity_id=e.activity_id
WHERE p.payment_type=3 AND p.status=0 AND (e.order_pk IS NULL OR e.activity_id<=0 OR NOT (p.gid<=>e.gid)
   OR NOT (e.user_id<=>p.user_id) OR e.paid_at IS NOT NULL OR t.order_pk IS NULL OR t.user_id<>p.user_id
   OR t.activity_id<>e.activity_id OR a.id IS NULL OR t.purchase_kind IS NOT NULL OR p.create_time IS NULL
   OR p.create_time<1000*t.begin_sec OR p.create_time>=1000*t.end_sec OR LENGTH(t.config_xml)=0);
WITH local_server AS (
    SELECT CAST(SUBSTRING_INDEX(DATABASE(),'game',-1) AS UNSIGNED) AS sid
)
SELECT p.id,p.user_id,p.status,'review-gift-order' AS disposition
FROM payment_order p CROSS JOIN local_server s
LEFT JOIN doomsday_activity.opening_gift_debit d ON d.server_id=s.sid AND d.order_pk=p.id
WHERE p.source='giftcard' AND (p.status IS NULL OR p.status<>3 OR d.order_pk IS NULL OR NOT (d.user_id<=>p.user_id)
      OR d.refunded<>0 OR d.amount<=0 OR NOT (d.amount<=>ROUND(p.ammount,2)))
UNION ALL
SELECT d.order_pk,d.user_id,p.status,'review-gift-debit'
FROM doomsday_activity.opening_gift_debit d JOIN local_server s ON s.sid=d.server_id
LEFT JOIN payment_order p ON p.id=d.order_pk
WHERE p.id IS NULL OR NOT (d.user_id<=>p.user_id) OR d.amount<=0 OR NOT (d.amount<=>ROUND(p.ammount,2))
   OR NOT (((d.refunded=0 AND p.status=3 AND BINARY p.source='giftcard')
        OR (d.refunded=1 AND p.status=0)) IS TRUE);
ROLLBACK;
