-- AOZ 1.3.885 Official TimeLimitGroupTask (TLOZ 泰坦计划限时倒计时任务)
CREATE TABLE IF NOT EXISTS user_time_limit_group_task (
    user_id BIGINT NOT NULL,
    task_type INT NOT NULL,
    create_time BIGINT NOT NULL,
    reward_status INT NOT NULL DEFAULT 1,
    subtasks_json VARCHAR(2048) NOT NULL,
    updated_at BIGINT NOT NULL,
    PRIMARY KEY (user_id, task_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO schema_migrations (version, description)
VALUES ('V008', 'AOZ 1.3.885 Official TimeLimitGroupTask (泰坦计划倒计时与后端810100协议)');
