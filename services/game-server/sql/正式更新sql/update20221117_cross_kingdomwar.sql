ALTER TABLE `cross_star_user_rank`
    CHANGE `score` `score` BIGINT (20) DEFAULT 0 NOT NULL COMMENT '排序关键字',
    ADD COLUMN `score2` BIGINT (20) DEFAULT 0 NULL COMMENT '排序关键字' AFTER `score` ;

ALTER TABLE `cross_star_user_rank` ADD INDEX `index_rank_type` (`rank_type`);