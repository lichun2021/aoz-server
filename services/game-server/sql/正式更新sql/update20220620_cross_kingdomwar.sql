ALTER TABLE `battle_chat_topic_content_text_translate`
ADD COLUMN `from_client` TINYINT NULL DEFAULT 0 AFTER `tran_text`;