
ALTER TABLE `user_achieve`
ADD COLUMN `cc1` bigint(20) DEFAULT '0' AFTER `t1`,
ADD COLUMN `tc1` bigint(20) DEFAULT '0' AFTER `cc1`,
ADD COLUMN `cc2` bigint(20) DEFAULT '0' AFTER `t2`,
ADD COLUMN `tc2` bigint(20) DEFAULT '0' AFTER `cc2`,
ADD COLUMN `cc3` bigint(20) DEFAULT '0' AFTER `t3`,
ADD COLUMN `tc3` bigint(20) DEFAULT '0' AFTER `cc3`,
ADD COLUMN `cc4` bigint(20) DEFAULT '0' AFTER `t4`,
ADD COLUMN `tc4` bigint(20) DEFAULT '0' AFTER `cc4`,
ADD COLUMN `cc5` bigint(20) DEFAULT '0' AFTER `t5`,
ADD COLUMN `tc5` bigint(20) DEFAULT '0' AFTER `cc5`;