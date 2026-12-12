CREATE TABLE `mail_prosper_level_change` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `sender` bigint(20) DEFAULT NULL,
  `receiver` bigint(20) DEFAULT NULL,
  `mail_type` int(11) DEFAULT NULL,
  `title` bigint(20) NOT NULL DEFAULT '0',
  `content` bigint(20) NOT NULL DEFAULT '0',
  `reward` varchar(1000) DEFAULT NULL,
  `send_time` int(11) DEFAULT NULL,
  `old_level` int(11) DEFAULT '0',
  `new_level` int(11) DEFAULT '0',  
  PRIMARY KEY (`id`),
  KEY `user_id_normal` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


update user_stage_task a ,user_refugee r set a.cur_val = 
CASE
WHEN r.count >= 0 and r.count < 200 THEN 0
WHEN r.count >= 200 and r.count < 500 THEN 1
WHEN r.count >= 500 and r.count < 1000 THEN 2
WHEN r.count >= 1000 and r.count < 2000 THEN 3
WHEN r.count >= 2000 and r.count < 3200 THEN 4
WHEN r.count >= 3200 and r.count < 4900 THEN 5
WHEN r.count >= 4900 and r.count < 6800 THEN 6
WHEN r.count >= 6800 and r.count < 9100 THEN 7
WHEN r.count >= 9100 and r.count < 11800 THEN 8
WHEN r.count >= 11800 and r.count < 14800 THEN 9
WHEN r.count >= 14800 and r.count < 18100 THEN 10
WHEN r.count >= 18100 and r.count < 21700 THEN 11
WHEN r.count >= 21700 and r.count < 25700 THEN 12
WHEN r.count >= 25700 and r.count < 30000 THEN 13
WHEN r.count >= 30000 and r.count < 34600 THEN 14
WHEN r.count >= 34600 THEN 15
 END
  ,a.tar_val = 3 where a.user_id = r.user_id and  a.task_r = 0 and a.task_id = 7050;