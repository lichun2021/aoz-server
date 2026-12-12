ALTER TABLE `super_cycle_war` 
DROP COLUMN `carnival3_et`,
DROP COLUMN `carnival3_st`,
DROP COLUMN `carnival2_et`,
DROP COLUMN `carnival2_st`;

ALTER TABLE `super_cycle_war_alli` 
DROP COLUMN `carnival3_score`,
DROP COLUMN `carnival2_score`;

ALTER TABLE `super_cycle_war_realm` 
DROP COLUMN `carnival3_reward`,
DROP COLUMN `carnival3_score`,
DROP COLUMN `carnival2_reward`,
DROP COLUMN `carnival2_score`;

ALTER TABLE `super_cycle_war_user` 
DROP COLUMN `carnival3_box5`,
DROP COLUMN `carnival3_box4`,
DROP COLUMN `carnival3_box3`,
DROP COLUMN `carnival3_box2`,
DROP COLUMN `carnival3_box1`,
DROP COLUMN `carnival3_score`,
DROP COLUMN `carnival2_box5`,
DROP COLUMN `carnival2_box4`,
DROP COLUMN `carnival2_box3`,
DROP COLUMN `carnival2_box2`,
DROP COLUMN `carnival2_box1`,
DROP COLUMN `carnival2_score`;
