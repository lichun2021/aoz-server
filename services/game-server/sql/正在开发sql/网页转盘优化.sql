ALTER TABLE user_web_payment_lottery_activity DROP COLUMN jack_pot_tag;
ALTER TABLE user_web_payment_lottery_activity DROP COLUMN jack_pot_count;
ALTER TABLE user_web_payment_lottery_activity ADD draw_count varchar(1000) NULL;