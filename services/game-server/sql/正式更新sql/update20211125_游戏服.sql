alter table `user_info` 
add column `gmtag` INT(11) DEFAULT 0,
ALGORITHM=INPLACE, LOCK=NONE;

