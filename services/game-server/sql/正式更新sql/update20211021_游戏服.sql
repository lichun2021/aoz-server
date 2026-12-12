ALTER TABLE `team_racing_team_info`
ADD COLUMN `limit_lv` INT(11) NULL DEFAULT 0 COMMENT '限制加入的车辆等级' AFTER `update_time`,
ADD COLUMN `limit_color` INT(11) NULL DEFAULT 0 COMMENT '限制加入的车辆品质等级' AFTER `limit_lv`;

ALTER TABLE `topic_info`
ADD COLUMN `team` VARCHAR(2000) NULL DEFAULT '' COMMENT '队伍信息' AFTER `titan`;

ALTER TABLE `team_racing_team_info`
ADD COLUMN `total_color` DOUBLE NULL DEFAULT 0 COMMENT '队伍中个人车辆的grow的和的和' AFTER `limit_color`,
ADD COLUMN `total_lv` INT(11) NULL DEFAULT 0 COMMENT '队伍中个人车辆的等级的和' AFTER `total_color`;



ALTER TABLE `team_racing_team_info`
ADD COLUMN `server_id` INT(11) NULL DEFAULT 0 COMMENT 'team所属于服务器的Id' AFTER `total_lv`;

ALTER TABLE `team_racing_team_info`
ADD COLUMN `member_data` VARCHAR(3000) NULL COMMENT '成员数据' AFTER `server_id`;

ALTER TABLE `payment_record`
ADD COLUMN `flame` INT NOT NULL DEFAULT 0 AFTER `free_lucky_coins`,
ADD COLUMN `free_flame` INT NOT NULL DEFAULT 0 AFTER `flame`,
ADD COLUMN `gm_flame` INT NOT NULL DEFAULT 0 AFTER `free_flame`,
ADD COLUMN `currency_ammount_new` FLOAT NULL AFTER `gm_flame`;


ALTER TABLE `user_info`
ADD COLUMN `flame` INT(11) NULL DEFAULT 0 AFTER `pi`,
ADD COLUMN `free_flame` INT(11) NULL DEFAULT 0 AFTER `flame`,
ADD COLUMN `gm_flame` INT(11) NULL DEFAULT 0 AFTER `free_flame`;

CREATE TABLE `user_flame_log` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `flame` int(11) DEFAULT NULL,
   `free_flame` int(11) DEFAULT NULL,
   `gm_flame` int(11) DEFAULT NULL,
   `date_id` int(11) DEFAULT NULL,
   `create_time` bigint(20) DEFAULT NULL,
   `game_order_id` varchar(45) DEFAULT NULL,
   `server_id` int(11) DEFAULT NULL,
   `uuid_str` varchar(45) DEFAULT NULL,
   `sync_state` tinyint(1) DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE,
   KEY `date_id` (`date_id`) USING BTREE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `payment_refund_flame` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT,
   `user_id` bigint(20) DEFAULT NULL,
   `source_order_id` varchar(1000) DEFAULT '',
   `refund_time` bigint(20) DEFAULT NULL,
   `payment_channel` varchar(1000) DEFAULT '',
   `create_time` bigint(20) DEFAULT '0',
   `order_info` varchar(1000) DEFAULT '',
   `detail_info` varchar(1000) DEFAULT '',
   `extra_google` bigint(20) DEFAULT '0',
   `extra_mojo` bigint(20) DEFAULT '0',
   `extra_free_mojo` bigint(20) DEFAULT '0',
   `extra_food` bigint(20) DEFAULT '0',
   `extra_oil` bigint(20) DEFAULT '0',
   `extra_iron` bigint(20) DEFAULT '0',
   `extra_rareearth` bigint(20) DEFAULT '0',
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8;