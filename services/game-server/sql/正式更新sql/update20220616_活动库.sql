ALTER TABLE `server_valve`
ADD COLUMN `is_open_attack_flag` INT(11) NULL DEFAULT 0 AFTER `google_trans_url`;
