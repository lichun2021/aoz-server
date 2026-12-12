UPDATE user_stage_task SET cur_val = 1 WHERE cur_val = 0 AND task_id = 11040 AND user_id IN (SELECT user_id FROM zombie_pet WHERE health_level >=2);
UPDATE user_stage_task SET cur_val = 1 WHERE cur_val = 0 AND task_id = 14050 AND user_id IN (SELECT user_id FROM zombie_pet WHERE health_level >=3);
UPDATE user_stage_task SET cur_val = 1 WHERE cur_val = 0 AND task_id = 17040 AND user_id IN (SELECT user_id FROM zombie_pet WHERE health_level >=4);
UPDATE user_stage_task SET cur_val = 1 WHERE cur_val = 0 AND task_id = 22040 AND user_id IN (SELECT user_id FROM zombie_pet WHERE health_level >=5);
UPDATE user_stage_task SET cur_val = 1 WHERE cur_val = 0 AND task_id = 28030 AND user_id IN (SELECT user_id FROM zombie_pet WHERE health_level >=6);
UPDATE user_stage_task SET cur_val = 1 WHERE cur_val = 0 AND task_id = 33050 AND user_id IN (SELECT user_id FROM zombie_pet WHERE health_level >=7);
UPDATE user_stage_task SET cur_val = 1 WHERE cur_val = 0 AND task_id = 36030 AND user_id IN (SELECT user_id FROM zombie_pet WHERE health_level >=8);