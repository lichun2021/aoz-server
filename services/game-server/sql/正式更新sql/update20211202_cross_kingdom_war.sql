ALTER TABLE `battle_chat_topic` 
ADD COLUMN `emoji` INT(11) NULL DEFAULT 0;

ALTER TABLE `battle_chat_comment` 
ADD COLUMN `emoji` INT(11) NULL DEFAULT 0;