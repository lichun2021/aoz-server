-- 删除非盟主的member信息
delete from alliance_member where user_id not in (select id from user_info) and member_rank<>5;

-- 删除非法成员建立的联盟的联盟成员信息
delete from alliance_member where user_id in (
select u.id from user_info u, (select alliance_id from alliance_member 
where user_id not in (select id from user_info) and member_rank=5) t where u.alliance_id =t.alliance_id);

-- 修改这部分玩家的联盟信息，退盟
update user_info u,
(select alliance_id from alliance_member where user_id not in (select id from user_info) and member_rank=5) t set u.alliance_id=0 where u.alliance_id=t.alliance_id;

update alliance_building set demolished=1 where alliance_id in
(select alliance_id from alliance_member where user_id not in (select id from user_info) and member_rank=5) and demolished=0;

-- 删除非法玩家的联盟信息
delete from alliance where id in (select alliance_id from alliance_member where user_id not in (select id from user_info) and member_rank=5);

-- 删除非法玩家的成员信息
delete from alliance_member where user_id not in (select id from user_info) and member_rank=5;