ALTER TABLE `bundle_config` 
ADD COLUMN `prior_country_code` VARCHAR(45) NULL COMMENT '匹配结果排序中放前面的国家/地区' AFTER `country_code`;
