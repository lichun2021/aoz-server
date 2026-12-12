select 
    sum.Date as Date,
    sum.DNU as DNU,
    (select 
            sum(new_user)
        from
            daily_summary total_sum
        where
            unix_timestamp(total_sum.stat_date) <= unix_timestamp(sum.date)  and os<>'taiqi') as total_user,
    sum.Lv2User as Lv2User,
    retention.d2ru as ReloginUser,
    retention.d2ru / sum.DNU as Retention,
    sum.DAU as DAU,
    FORMAT(sum.Amount, 2) as Amount,

    Format((select sum(amount) from daily_summary where unix_timestamp(daily_summary.stat_date) <=unix_timestamp(sum.date) and os<>'taiqi'),2) as total_payment,
    sum.Pay_user as Pay_user,
    sum.NPU as New_PU,
    sum.TPU as Total_PU,
    FORMAT(sum.Arpu, 2) as Arpu,
    FORMAT(sum.Arppu, 2) as Arppu,
	sum.Pay_user/sum.DAU as Pay_rate
from
    (select 
        stat_date as Date,
            sum(new_user) as DNU,
            sum(lv2_user) as Lv2User,
            sum(login_count) as Login,
            sum(lv2_user) + sum(old_user) as DAU,
            sum(amount) as Amount,
            sum(pay_user) as Pay_user,
            sum(pay_new_user) as NPU,
            sum(total_pay_user) as TPU,
            sum(amount) / (sum(lv2_user) + sum(old_user)) as Arpu,
            sum(amount) / sum(pay_user) as Arppu
    from
        daily_summary
    where
        unix_timestamp(stat_date) >= unix_timestamp('@@start')
            and unix_timestamp(stat_date) < unix_timestamp('@@end')
	    and os<>'taiqi' 
    group by stat_date) as sum,
    (select 
        stat_date as date, sum(d2) as d2ru
    from
        daily_retention
    where
        unix_timestamp(stat_date) >= unix_timestamp('@@start')
            and unix_timestamp(stat_date) < unix_timestamp('@@end')
	      and os<>'taiqi' 
    group by stat_date) as retention
where
    sum.Date = retention.date 
group by sum.Date  order by sum.Date ;