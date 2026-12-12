delete from system_conf where `name` = 'stage_task_init_new_open';
INSERT INTO `system_conf` (server_id,`name`,long_value1,int_value1,string_value1,text_value1) VALUES (null, 'stage_task_init_new_open', '0', '1', null, null);

CREATE TABLE user_stage_task_bk2 LIKE user_stage_task;
INSERT INTO user_stage_task_bk2 SELECT * FROM user_stage_task;
