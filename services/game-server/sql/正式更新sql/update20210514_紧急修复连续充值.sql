-- 1. 更新14日00：00-09:05分的充值mojo数量
update user_continue_pay_activity a, (select p.user_id, sum(p.mojo) m from payment_record p where create_time>=1620950400000 and create_time<1620983100000 GROUP BY user_id) b 
set a.cur_pay = a.cur_pay + b.m
where a.user_id=b.user_id and a.activity_id=4184 and a.start_time=1620983100000;

-- 更新活动数据中start_time偏移了9小时5分的所有数据
update 
user_continue_pay_activity a,
(select id, (start_time - (9*3600 + 5*60) * 1000) st, (end_time - (9*3600 + 5*60) * 1000) et from user_continue_pay_activity where activity_id=4184 and start_time mod (24 * 3600 * 1000) = (9*3600 + 5*60) * 1000) b
set a.start_time = b.st, a.end_time=b.et 
where a.id=b.id;