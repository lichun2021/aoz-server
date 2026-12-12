ALTER TABLE `topic_info`
ADD COLUMN `diamonds` varchar(30) NOT NULL DEFAULT '' AFTER `v1`;

ALTER TABLE `alliance_chat`
ADD COLUMN `diamonds` varchar(30) NOT NULL DEFAULT '' AFTER `share_hero`;
