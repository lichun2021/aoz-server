CREATE TABLE `royal_war_score_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `war_id` bigint(20) NOT NULL,
  `battle_id` bigint(20) NOT NULL,
  `battle_field` bigint(20) NOT NULL,
  `war_status` int(11) NOT NULL,
  `score` int(11) NOT NULL,
  `score_type` int(11) NOT NULL,
   PRIMARY KEY (`id`),
   KEY `user_id` (`user_id`) USING BTREE,
   KEY `war_id` (`war_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;