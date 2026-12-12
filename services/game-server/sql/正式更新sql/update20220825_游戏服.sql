CREATE TABLE `hero_super_attri_crystal_supply` (
  `id`            BIGINT(20)        NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT(20)        NOT NULL,
  `hero_gids`     VARCHAR(255)  DEFAULT NULL COMMENT '补发道具的英雄',
  `item_gid_num`  VARCHAR(255)  DEFAULT NULL COMMENT '补发道具的数量',
  `create_time`   BIGINT(20)    DEFAULT NULL COMMENT '补发时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=INNODB DEFAULT CHARSET=utf8 COMMENT='超凡属性道具补发情况';


CREATE TABLE `mail_hero_super_attri_crystal` (
  `id`            BIGINT(20)        NOT NULL,
  `user_id`       BIGINT(20)        NOT NULL,
  `sender`        BIGINT(20)    DEFAULT NULL,
  `receiver`      BIGINT(20)    DEFAULT NULL,
  `mail_type`     INT(11)       DEFAULT NULL,
  `send_time`     INT(11)       DEFAULT NULL,
  `title`         BIGINT(20)        NOT NULL DEFAULT '0',
  `content`       BIGINT(20)        NOT NULL DEFAULT '0',
  `reward`        VARCHAR(1000) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8;

ALTER TABLE `user_info_ext`
  ADD COLUMN `hero_self_select_super_attri_guide` INT (11) DEFAULT 0 NULL COMMENT '副官超凡属性自选引导' AFTER `user_name_cd`;