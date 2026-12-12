update user_achieve a,(select user_id, kill_count from user_battle_stat) t
set c1=t.kill_count,c2=t.kill_count,c3=t.kill_count,c4=t.kill_count,c5=t.kill_count
where a.user_id=t.user_id and a.cate=67829766 and c1<t.kill_count;