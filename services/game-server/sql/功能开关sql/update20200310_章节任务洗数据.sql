CREATE TABLE user_stage_task_bk LIKE user_stage_task;

INSERT INTO user_stage_task_bk SELECT * FROM user_stage_task;

DELETE FROM user_stage_task;