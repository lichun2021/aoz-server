ALTER TABLE `user_bind_idcard_vn` 
ADD COLUMN `email` VARCHAR(45) NULL AFTER `verify`,
ADD COLUMN `phone` VARCHAR(45) NULL AFTER `email`;
