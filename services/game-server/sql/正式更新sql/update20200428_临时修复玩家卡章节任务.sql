update user_stage_task_new set cur_val=1 where task_id=31060 and cur_val=0 and user_id in (select user_id from tech_academy where locate('83886409',techs) > 0);
update user_stage_task_new set cur_val=1 where task_id=31050 and cur_val=0 and user_id in (select user_id from tech_academy where locate('83886410',techs) > 0);
