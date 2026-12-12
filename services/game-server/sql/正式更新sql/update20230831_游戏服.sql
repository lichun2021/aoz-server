
ALTER TABLE `user_surprisebox_activity`
ADD COLUMN `last_pop_time` bigint(20) DEFAULT 0 NOT NULL AFTER `finish_time`;