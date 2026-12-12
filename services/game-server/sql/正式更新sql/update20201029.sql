CREATE TABLE `alliance_buff` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `alliance_id` bigint(20) DEFAULT NULL COMMENT '联盟id',
  `gid` int(11) DEFAULT NULL COMMENT 'buff的gid',
  `level` int(11) DEFAULT NULL,
  `expire_time` bigint(20) DEFAULT NULL COMMENT 'buff结束时间，单位是毫秒',
  `default_skin` tinyint(4) DEFAULT NULL COMMENT '是否是当前生效的皮肤',
  PRIMARY KEY (`id`),
  UNIQUE KEY `alliance` (`alliance_id`,`gid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

create table `user_alliance_treasure` (
`id` bigint unsigned NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0' COMMENT '玩家id',
`activity_id` bigint unsigned NOT NULL COMMENT '活动id',
`enter_time` bigint unsigned NOT NULL COMMENT '创建时间',
`bound_alliance_id` bigint DEFAULT '0' COMMENT '玩家绑定的联盟id',
`bound_status` int DEFAULT '0' COMMENT '玩家的绑定状态 0：已正常绑定联盟 1：已有联盟但人数已满 2：未加入联盟且未绑定联盟 3：已绑定联盟，但身处非绑定的其他盟中',
`mojo_total` bigint DEFAULT '0' COMMENT '玩家购买的总黄金',
`mojo_alliance` bigint DEFAULT '0' COMMENT '绑定联盟后购买的黄金',
`amount` float DEFAULT '0' COMMENT '玩家的付费量',
`thumb_number` int DEFAULT '0' COMMENT '主键的user_id被点赞数',
`quest_score` int NOT NULL DEFAULT '0' COMMENT '通过完成每日任务获得的联盟积分贡献',
`quest_1_process` int NOT NULL DEFAULT '0' COMMENT '完成任务1的次数',
`quest_1_reward_status` int DEFAULT '0' COMMENT '领取任务1奖励的状态, 0：未完成不可领 1:可以领取 2：已领取',
`quest_2_process` int NOT NULL DEFAULT '0' COMMENT '完成任务2的次数',
`quest_2_reward_status` int DEFAULT '0' COMMENT '领取任务2奖励的状态, 0：未完成不可领 1:可以领取 2：已领取',
`latest_quest_time` int NOT NULL DEFAULT '0' COMMENT '最近一次完成每日任务的时间戳,单位是秒',
`personal_reward_level` int DEFAULT '0' COMMENT '当前所达到的个人奖励的等级',
`alliance_reward_level` int DEFAULT '0' COMMENT '当前所达到的联盟奖励的等级',
`personal_reward_status` varchar(100) DEFAULT '0' COMMENT '领取个人奖励的状态,0：未完成不可领 1:可以领取 2：已领取',
`alliance_reward_status` varchar(100) DEFAULT '0' COMMENT '是否已领取该等级的联盟奖励,0：未完成不可领 1:可以领取 2：已领取',
`first_appear` tinyint NOT NULL DEFAULT '1' COMMENT '是否第一次点进主界面',
PRIMARY KEY (`id`),
UNIQUE KEY `user_activity` (`user_id`,`activity_id`),
KEY `activity_id` (`activity_id`),
KEY `bound_alliance_id` (`bound_alliance_id`)
) DEFAULT CHARSET=utf8;

create table `alliance_treasure_info` (
`id` bigint unsigned NOT NULL AUTO_INCREMENT,
`alliance_id` bigint NOT NULL DEFAULT '0' COMMENT '联盟id',
`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
`create_time` bigint NOT NULL DEFAULT '0' COMMENT '联盟寻宝的开始时间戳',
`bound_total_members` int DEFAULT '0' COMMENT '绑定的总玩家数',
`bound_mojo_members` int DEFAULT '0' COMMENT '绑定的付费玩家数',
`basic_score` bigint DEFAULT '0' COMMENT '联盟基础积分',
`total_score` bigint DEFAULT '0' COMMENT '联盟总积分',
`total_amount` float DEFAULT '0' COMMENT '总付费量',
`quest_1` int DEFAULT '0' COMMENT '任务1完成人数',
`quest_2` int DEFAULT '0' COMMENT '任务2完成人数',
`max_members` int DEFAULT '0' COMMENT '联盟人数上限,活动绑定的人数上限等于联盟人数上限',
`treasure_level` int DEFAULT '0' COMMENT '联盟寻宝的等级',
PRIMARY KEY(`id`),
UNIQUE KEY `alliance_activity` (`alliance_id`, `activity_id`),
KEY `activity_id` (`activity_id`)
) DEFAULT CHARSET=utf8;

create table `alliance_treasure_thumb` (
`id` bigint unsigned NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0' COMMENT '玩家id',
`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
`thumb_user_id` bigint NOT NULL DEFAULT '0' COMMENT '被点赞的玩家id',
`last_thumb_time` bigint DEFAULT '0' COMMENT '被点赞的玩家id最近一次被点赞的时间戳',
`thumb_number` int DEFAULT '0' COMMENT '主键的user_id被点赞数',
PRIMARY KEY(`id`),
UNIQUE KEY `combination` (`user_id`, `thumb_user_id`, `activity_id`) COMMENT '一次活动中，玩家只能给每个玩家每天点赞一次',
KEY (`activity_id`)
) DEFAULT CHARSET=utf8;

create table `alliance_treasure_user_mojo_log` (
`id` bigint unsigned NOT NULL AUTO_INCREMENT,
`user_id` bigint NOT NULL DEFAULT '0' COMMENT '玩家id',
`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
`alliance_id` bigint NOT NULL DEFAULT '0' COMMENT '联盟id',
`mojo` bigint NOT NULL DEFAULT '0' COMMENT '购买的黄金数',
`payment_id` bigint NOT NULL DEFAULT '0' COMMENT 'payment_order表中的id',
`payment_time` bigint NOT NULL COMMENT '订单支付时间',
`order_id` varchar(50) NOT NULL DEFAULT '' COMMENT 'payment_order表中的order_id',
PRIMARY KEY(`id`),
KEY `user_id` (`user_id`),
KEY `alliance_id`  (`alliance_id`),
KEY `activity_id` (`activity_id`)
) DEFAULT CHARSET=utf8;

create table `mail_alliance_treasure_activity_reward` (
`id` bigint unsigned NOT NULL COMMENT 'id和mail_co的邮件id一致',
`user_id` bigint NOT NULL COMMENT '玩家id',
`activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
`sender` bigint NOT NULL DEFAULT '0' COMMENT '发送者',
`receiver` bigint NOT NULL DEFAULT '0' COMMENT '接收者',
`mail_type` int NOT NULL DEFAULT '0' COMMENT '邮件类型',
`send_time` bigint NOT NULL DEFAULT '0' COMMENT '邮件发送时间',
`title` bigint unsigned NOT NULL COMMENT '邮件标题id',
`content` bigint unsigned NOT NULL COMMENT '邮件内容id',
`reward` varchar(1000) NOT NULL COMMENT '邮件奖励',
`reward_time` bigint NOT NULL DEFAULT '0' COMMENT '奖励发放时间',
`title_str` varchar(1000) DEFAULT '' COMMENT '邮件的标题字符串',
`content_str` varchar(1000) DEFAULT '' COMMENT '邮件的内容字符串',
`reward_level_gold` bigint DEFAULT '0' COMMENT '未领取的个人奖励档位的黄金数',
`milestone_level` int DEFAULT '0' COMMENT '未领取的联盟奖励的档位',
`hall_boost_gid` int DEFAULT '0' COMMENT '联盟主城buff的gid',
`flag_boost_gid` int DEFAULT '0' COMMENT '联盟旗帜buff的gid',
PRIMARY KEY(`id`),
KEY(`user_id`)
) DEFAULT CHARSET=utf8;
