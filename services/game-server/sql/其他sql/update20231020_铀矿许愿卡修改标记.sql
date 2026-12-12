-- 红点
UPDATE user_uranium_wish_card
SET daily_count_used = daily_count , extra_count_used = extra_count
WHERE activity_id = 6504 AND DATE(FROM_UNIXTIME(end_time / 1000)) = '2023-10-20' AND mail = 1 AND (daily_count <> daily_count_used OR extra_count <> extra_count_used);
-- 每日次数
UPDATE user_uranium_wish_card
SET daily_reset_time = end_time
WHERE activity_id = 6504 AND DATE(FROM_UNIXTIME(end_time / 1000)) = '2023-10-20' AND mail = 0;