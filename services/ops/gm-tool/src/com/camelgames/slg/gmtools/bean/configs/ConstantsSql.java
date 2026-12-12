package com.camelgames.slg.gmtools.bean.configs;

public class ConstantsSql {
    public final static String get_all_activity_brief = " select act.*,(select server_id from activity_server where activity_id=act.id limit 1) server_status from activity act ";// 获取所有活动基本列表
    public final static String get_activity_data = "select  *  from activity_data ";// 获取所有活动基本列表
    public final static String update_activity = "update activity set  name = ?,begin_time = ?,end_time = ?,status = 0,visible = ?, ind = ?, file_name = ?,random_file_name=?,preview_time=?,endview_time=?,last_change_time=?,is_notice=?,recommend=?,recommend_begin_time=?,recommend_end_time=? where id = ? ";// 修改活动
    public final static String insert_activity = "insert into activity (type,name,begin_time,end_time,status, visible, ind, file_name, random_file_name,preview_time,endview_time,last_change_time,is_notice,recommend,recommend_begin_time,recommend_end_time) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";// 创建新活动
    public final static String approve_activity = "update activity set status = 1,last_change_time=? where id = ?";// 审批活动
    public final static String update_activity_status_unapprove = "update activity set status = 0,last_change_time=? where id = ?";// 修改活动状态
    public final static String get_activity_by_activity_id = "select * from activity where id = ?";// 根据活动id获取
    
    
    public final static String get_activity_data_by_activity_id = "select * from activity_data where activity_id = ?";// 根据活动id获取
    public final static String update_activity_data = "update activity_data set xml_data=?,last_change_time=? where activity_id = ?";// 修改活动规则
    public final static String insert_activity_data = "insert into activity_data (activity_id,xml_data,last_change_time) values (?,?,?)";// 新增活动规则
    public final static String delete_activity_data = "delete from activity_data where activity_id = ?";// 删除活动规则

    public final static String get_activity_effect_servers = "select * from activity_server where activity_id = ? order by server_id";// 根据活动id获取
    public final static String create_activity_effect = "insert into activity_server (activity_id,server_id,enable) values (?,?,?)";// 新增活动规则
    public final static String update_activity_effect = "update activity_server set activity_id=?, server_id=?,enable=?  where id = ?";// 修改活动规则
    public final static String update_activity_effect_enable = "update activity_server set enable=? where activity_id=? and server_id = ?";// 修改活动规则
    public final static String delete_activity_effect = "delete from activity_server where activity_id = ? and server_id=?";// 删除活动规则
    public final static String get_server_effect_activitys = "select * from activity_server where server_id = ? order by activity_id";// 根据活动id获取
    
    public final static String update_activity_effect_server = "update activity set servers = ? where id = ?";// 修改活动effectserver

    public final static String load_all_server_loop_open_time = "select server_id,open_time from server_loop_open_time";
    public final static String remove_server_loop_open_time = "delete from server_loop_open_time where server_id = ?";
    public final static String update_server_loop_open_time = "update server_loop_open_time set open_time = ? where server_id = ?";
    public final static String add_server_loop_open_time = "insert into server_loop_open_time (server_id, open_time) values (?,?)";
    public final static String search_server_loop_open_time = "select * from server_loop_open_time where server_id=?";
    
    public final static String insert_broadcast = "insert into system_mail(server_id,end_time,rewards,is_popup,begin_time,android_client_url,android_client_version,ios_client_url,ios_client_version,web_client_url,web_client_version,url,level_reward) values (?,?,?,?,?,?,?,?,?,?,?,?,?)";// 插入mail信息
    public final static String intsert_broadcast_l10n = "insert into system_mail_l10n (mail_id,language_code,title,content,sender_name) values (?,?,?,?,?)";// 插入邮件本地化信息
    
    public final static String insert_gift_code_config="insert into code_type (exchange_count,servers,min_level,max_level,earlist_create_time,latest_create_time,channel,begin_time,end_time,rewards,serise,max_use_count, sub_channel, name) values(?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
    public final static String insert_gift_code = "insert into activation_code (code,code_type,status) values (?,?,?)";//插入礼包码
    public final static String get_gift_code_info="select a.name,a.code_type, a.serise,exchange_count,servers, min_level, max_level, earlist_create_time, latest_create_time, channel, sub_channel, begin_time, end_time, rewards, a.max_use_count,b.total as count, b.total*a.max_use_count as total, b.total*a.max_use_count-b.free  as used from code_type a left join (select code_type, count(id) as total, sum(status) as free from activation_code group by code_type) b ON a.code_type = b.code_type;";//查询礼包码情况
    public final static String get_gift_code_serise="select a.serise,count(a.code_type) c,b.total,b.used from code_type a left join(select code_type,count(id) as total,sum(if(status=0,1,0))  as used from activation_code group by code_type)b on a.code_type = b.code_type group by a.serise;";//查询礼包批次情况
    public final static String get_gift_code_type_count_by_serise = "select count(*) from code_type where serise = ?";//按serise查询code_type是否存在
    
    public final static String get_user_request_log = "select id,time_stamp,from_unixtime(time_stamp/1000) as time_str,time,user_id,method,token,level,ip,input,gold,reward_detail,mojo,xp,data from request_@@dateStr4 where user_id = ?";//查询玩家日志
    public final static String get_user_reward_log = "select id,user_id,method,xp,level,mojo,free_mojo,gold,time,reward,from_unixtime(time/1000) as time_str from reward_@@dateStr4 where user_id = ?";//查询玩家奖励日志
    public final static String get_user_activity_log = "select id,time_stamp,user_id,method,action,input,activity_id,rule_id,type,gift_id,data,from_unixtime(time_stamp/1000)  as time_str from activity_log where user_id = ? ";//查询玩家奖励日志
    

    public final static String get_ban_user_operate_record = "select * from ban_user_record order by time desc";//查封禁玩家账号的日志
    
    
    public final static String get_payment_record_by_userid =  "select a.server,'合计',a.user_id,'',sum((select cny_rate * a.amount from exchange_rate where a.currency = currency)), sum(a.mojo),sum(a.free_mojo),'','','',a.server_id,b.user_channel,b.user_name,'',b.country_code,'','',a.status  from success_record_detail a  left join success_record_extend b on a.source_order_id = b.source_order_id   where a.user_id = ? union select  a.server,a.source_order_id,a.user_id,a.source, (select cny_rate * a.amount from exchange_rate where a.currency = currency), a.mojo,a.free_mojo,a.time,a.currency,a.originalAmount,a.server_id,b.user_channel,b.user_name,b.level,b.country_code,b.mojo_total,b.free_mojo_total,a.status from  success_record_detail a  left join success_record_extend b on a.source_order_id = b.source_order_id  where a.user_id = ?;";//按用户id查询订单
    
    public final static String get_payment_record_by_order_id = "select a.server,a.source_order_id,a.user_id,a.source,a.amount,a.mojo,a.free_mojo,a.time,a.currency,a.originalAmount,a.server_id,b.user_channel,b.user_name,b.level,b.country_code,b.mojo_total,b.free_mojo_total,a.status from success_record_detail a  left join success_record_extend b on a.source_order_id = b.source_order_id  where a.game_order_id = ? or a.source_order_id = ?";
    
    public final static String get_all_payment_record_detail = "select a.server,a.source_order_id,a.user_id,a.source,(select cny_rate * a.amount from exchange_rate where a.currency = currency),a.mojo,a.free_mojo,a.time,a.currency,a.originalAmount,a.server_id,b.user_channel,b.user_name,b.level,b.country_code,b.mojo_total,b.free_mojo_total from success_record_detail a  left join success_record_extend b on a.source_order_id = b.source_order_id  where a.status=1 and a.time > ? and a.time < ?";
    public final static String get_all_payment_summary = "select 'all_server' as server_id,'all_source' as source,count(distinct user_id),count(id),sum((select cny_rate * a.amount from exchange_rate where a.currency = currency)) from success_record_detail a where status=1 and time > ? and time < ? union select server_id,'all_source',count(distinct user_id),count(id),sum((select cny_rate * a.amount from exchange_rate where a.currency = currency)) from success_record_detail a where status=1 and time > ? and time < ? group by  server_id  union select server_id,source,count(distinct user_id),count(id),sum((select cny_rate * a.amount from exchange_rate where a.currency = currency)) from success_record_detail a where status=1 and time > ? and time < ? group by  server_id,source;";

    public final static String get_user_unfinished_payment_order = "select user_id,gid,order_id,channel,create_time from payment_order where user_id = ? and status = 0 order by create_time desc";//用户未完成订单
    
    public final static String save_workinggroup_config = "insert into working_group (`time`,`data`) values (?,?);";//保存workinggroup配置
    public final static String load_last_workinggroup_config = "select data from working_group order by id desc limit 1";//读取最后一次成功保存的workinggroup配置;
    
    public final static String save_querygroup_config = "insert into query_group (`time`,`data`) values (?,?);";//保存workinggroup配置
    public final static String load_last_querygroup_config = "select data from query_group order by id desc limit 1";//读取最后一次成功保存的workinggroup配置;
   
    
    public final static String load_method_dictionary = "select type,method,name from method_dictionary ";//方法名对照表
    
    public final static String date_replace_string_4 = "@@dateStr4";//4位日期替代符
    public final static String date_replace_string_6 = "@@dateStr6";//6位日期替代符
    public final static String get_last_insert_id = "SELECT LAST_INSERT_ID()";
    
    public final static String query_slg_payment_by_user="select * from success_record record where user_id=?;";
    public final static String query_slg_payment_by_order = "select * from success_record record where source_order_id=? or game_order_id=?";
    
    
    public final static String waoOverseas_query_sheet1_everyCost = 
        "SELECT M,install_date,media_source,platform,install_count,total_cost,lv5,(CASE WHEN lv5 = '0' THEN '0' WHEN lv5 != '0' THEN total_cost/lv5 end) AS 'lv5%' FROM market_daily_report where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')),INTERVAL 4 DAY)";
    public final static String waoOverseas_query_sheet1_everyCostTotal = 
       "SELECT t.install_date, ROUND(SUM(t.install_count),0) as installs ,ROUND(SUM(t.total_cost),2) as total_cost ,ROUND(SUM(t.lv5),0) as lv5 ,ROUND(SUM(t.total_cost)/SUM(t.lv5),2) as lv5Precent,sum(t.login_count) as login_count " + 
       ",CONCAT(ROUND(sum(t.lv5)/ sum(t.install_count) * 100,2),'%') as lv5Rate , CONCAT(ROUND(sum(t.currency)/ sum(t.total_cost) * 100,2),'%') as roi,CONCAT(ROUND(sum(t.pay_user)/ sum(t.install_count) * 100,2),'%') as payPre FROM ( SELECT M,install_date,media_source,platform,install_count,total_cost,lv5,(CASE WHEN lv5 = '0' THEN 0 WHEN lv5 != '0' THEN total_cost / lv5 END ) AS 'lv5Precent' , login_count,currency,pay_user " + 
       " FROM market_daily_report WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 4 DAY)) as t where  total_cost > 0 and media_source not in ('91ava_int','Organic' ,'Youtubeofficalvideo' ,'LECross','YoutubeC2AVideo')  GROUP BY t.install_date";
    
    public final static String waoOverseas_query_sheet1_1_everyCostTotal = 
        "SELECT t.install_date, ROUND(SUM(t.install_count),0) as installs ,ROUND(SUM(t.total_cost),2) as total_cost ,ROUND(SUM(t.lv5),0) as lv5 ,ROUND(SUM(t.total_cost)/SUM(t.lv5),2) as lv5Precent , CONCAT(round((ROUND(sum(t.login_count)/(SUM(t.install_count)),3)) * 100,2),'%') as login_count" + 
        " ,  CONCAT(ROUND(sum(t.lv5)/ sum(t.install_count) * 100,2),'%') as lv5Rate, CONCAT(ROUND(sum(t.currency)/ sum(t.total_cost) * 100,2),'%') as roi,CONCAT(ROUND(sum(t.pay_user)/ sum(t.install_count) * 100,2),'%') as payPre FROM ( SELECT M,install_date,media_source,platform,install_count,total_cost,lv5,(CASE WHEN lv5 = '0' THEN 0 WHEN lv5 != '0' THEN total_cost / lv5 END ) AS 'lv5Precent',login_count" + 
        ",currency,pay_user FROM market_daily_report WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 8 DAY)) as t  GROUP BY t.install_date";

    public final static String waoOverseas_query_sheet1_everyCostNext = 
        "select t.install_date ,t.media_source,t.platform,sum(t.install_count) as installs ,ROUND(sum(t.total_cost),2) as total_cost,SUM(t.lv5) as lv5,ROUND(SUM(t.total_cost)/SUM(t.lv5),2)  as lv5Per,sum(t.login_count) as login_count ,CONCAT(ROUND(sum(t.lv5)/ sum(t.install_count) * 100,2),'%') as lv5Rate" +
        ", CONCAT(ROUND(sum(t.currency)/ sum(t.total_cost) * 100,2),'%') as roi,CONCAT(ROUND(sum(t.pay_user)/ sum(t.install_count) * 100,2),'%') as payPre from(" +
        "SELECT M,install_date,media_source,platform,install_count,total_cost,lv5,(CASE WHEN lv5 = '0' THEN '0' WHEN lv5 != '0' THEN total_cost/lv5 end) AS 'lv5per' ,login_count , c1 as currency,pay_user FROM market_daily_report" +
        " where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')),INTERVAL 4 DAY)) AS t where total_cost > 0 and media_source not in ('91ava_int','Organic' ,'Youtubeofficalvideo' ,'LECross','YoutubeC2AVideo')  group by t.install_date,t.media_source,t.platform" ;
    
    public final static String waoOverseas_query_sheet1_everyCostNextTotal = 
        " select t.install_date,t.media_source, sum(t.install_count) as installs,SUM(t.total_cost) as total_cost,sum(t.lv5) as lv5 ,ROUND(SUM(t.total_cost)/SUM(t.lv5),2) as lv5per,t.login_count ,CONCAT(ROUND(sum(t.lv5)/ sum(t.install_count) * 100,2),'%') as lv5Rate , CONCAT(ROUND(sum(t.currency)/ sum(t.total_cost) * 100,2),'%') as roi,CONCAT(ROUND(sum(t.pay_user)/ sum(t.install_count) * 100,2),'%') as payPre from (" + 
        " select t.install_date ,t.media_source,t.platform,sum(t.install_count) as install_count ,ROUND(sum(t.total_cost),2) as total_cost,SUM(t.lv5) as lv5,ROUND(sum(t.lv5per),2)  as lv5Per ,sum(login_count) as login_count  ,sum(currency) as currency, sum(pay_user) as pay_user  " + "" +
        " from (  SELECT M,install_date,media_source,platform,install_count,total_cost,lv5,(CASE WHEN lv5 = '0' THEN '0' WHEN lv5 != '0' THEN total_cost/lv5 end) AS 'lv5per' ,login_count ,currency,pay_user FROM market_daily_report" +
        " where install_date > DATE_SUB(NOW(),INTERVAL 4 DAY)) AS t group by t.install_date,t.media_source,t.platform ) as t  where total_cost > 0 and  media_source not in ('91ava_int','Organic' ,'Youtubeofficalvideo' ,'LECross','YoutubeC2AVideo')" + " GROUP BY t.install_date,t.media_source   ORDER By t.install_date,sum(t.install_count) desc";
    
    
    public final static String WAOOVERSEAS_QUERY_SHEET1_FACEBOOK =
        "SELECT t.install_date, ROUND(SUM(t.install_count),0) as installs ,ROUND(SUM(t.total_cost),2) as total_cost ,ROUND(SUM(t.lv5),0) as lv5 ,ROUND(SUM(t.total_cost)/SUM(t.lv5),2) as lv5Precent,t.login_count ,CONCAT(ROUND(sum(t.lv5)/ sum(t.install_count) * 100,2),'%') as lv5Rate " + 
        " FROM ( SELECT M,install_date,media_source,platform,install_count,total_cost,lv5,(CASE WHEN lv5 = '0' THEN 0 WHEN lv5 != '0' THEN total_cost / lv5 END ) AS 'lv5Precent' , login_count " + 
        " FROM market_daily_report WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 4 DAY)) as t where t.media_source = 'Facebook Ads'  GROUP BY t.install_date;";
    public final static String WAOOVERSEAS_QUERY_SHEET1_FACEBOOK_agency =
        "select t.install_date ,t.media_source,t.agency,sum(t.install_count) as installs ,ROUND(sum(t.total_cost),2) as total_cost,SUM(t.lv5) as lv5,ROUND(SUM(t.total_cost)/SUM(t.lv5),2)  as lv5Per,t.login_count,CONCAT(ROUND(sum(t.lv5)/ sum(t.install_count) * 100,2),'%') as lv5Rate from ( " +
        "SELECT M,install_date,media_source,agency,platform,install_count,total_cost,lv5,(CASE WHEN lv5 = '0' THEN '0' WHEN lv5 != '0' THEN total_cost/lv5 end) AS 'lv5per' ,login_count FROM market_daily_report "+
        "where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')),INTERVAL 4 DAY)) AS t where media_source  = 'Facebook Ads' group by t.install_date,t.media_source,t.agency order by t.install_date,sum(t.install_count) desc;";
    public final static String WAOOVERSEAS_QUERY_SHEET1_FACEBOOK_agency_platform =
        "select t.install_date ,t.media_source,t.platform,t.agency,sum(t.install_count) as installs ,ROUND(sum(t.total_cost),2) as total_cost,SUM(t.lv5) as lv5,ROUND(SUM(t.total_cost)/SUM(t.lv5),2)  as lv5Per,t.login_count ,CONCAT(ROUND(sum(t.lv5)/ sum(t.install_count) * 100,2),'%') as lv5Rate from( "+
        "SELECT M,install_date,media_source,agency,platform,install_count,total_cost,lv5,(CASE WHEN lv5 = '0' THEN '0' WHEN lv5 != '0' THEN total_cost/lv5 end) AS 'lv5per' ,login_count FROM market_daily_report " +
        " where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')),INTERVAL 4 DAY)) AS t where media_source  = 'Facebook Ads' group by t.install_date,t.media_source,t.agency,t.platform;";
    
    
    public final static String waoOverseas_query_sheet1_everyCostNextTotalPlatform = 
        " select t.install_date ,t.media_source,t.platform,sum(t.install_count) as installs ,ROUND(sum(t.total_cost),2) as total_cost,SUM(t.lv5) as lv5,ROUND(SUM(t.total_cost)/SUM(t.lv5),2)  as lv5Per from( " + 
        " SELECT M,install_date,media_source,platform,install_count,total_cost,lv5,(CASE WHEN lv5 = '0' THEN '0' WHEN lv5 != '0' THEN total_cost/lv5 end) AS 'lv5per' FROM market_daily_report " + 
        " where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')),INTERVAL 4 DAY)) AS t where total_cost > 0 group by t.install_date,t.platform;";
    
    public final static String waoOverseas_query_sheet1_1_everyCostNextTotalPlatform = 
        " select t.install_date ,t.media_source,t.platform,sum(t.install_count) as installs ,ROUND(sum(t.total_cost),2) as total_cost,SUM(t.lv5) as lv5,ROUND(SUM(t.total_cost)/SUM(t.lv5),2)  as lv5Per, CONCAT(round((ROUND(sum(t.login_count)/(SUM(t.install_count)),3)) * 100,2),'%') as login_count,CONCAT(ROUND(sum(t.lv5)/ sum(t.install_count) * 100,2),'%') as lv5Rate  " +
        " , CONCAT(ROUND(sum(t.currency)/ sum(t.total_cost) * 100,2),'%') as roi,CONCAT(ROUND(sum(t.pay_user)/ sum(t.install_count) * 100,2),'%') as payPre  from( " + 
        " SELECT M,install_date,media_source,platform,install_count,total_cost,lv5,(CASE WHEN lv5 = '0' THEN '0' WHEN lv5 != '0' THEN total_cost/lv5 end) AS 'lv5per' ,login_count ,currency,pay_user FROM market_daily_report " + 
        " where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')),INTERVAL 8 DAY)) AS t  group by t.install_date,t.platform;";
    
    public final static String waoOverseas_query_sheet2_Rio1 = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(total_cost)) AS Roi_day1,(sum(c2) / sum(total_cost)) AS Roi_day2,(sum(c3) / sum(total_cost)) AS Roi_day3,(sum(c4) / sum(total_cost)) AS Roi_day4," +
        "(sum(c5) / sum(total_cost)) AS Roi_day5,(sum(c6) / sum(total_cost)) AS Roi_day6,(sum(c7) / sum(total_cost)) AS Roi_day7,(sum(c14) / sum(total_cost)) AS Roi_day14,(sum(c20) / sum(total_cost)) AS Roi_day20,(sum(c30) / sum(total_cost)    ) AS Roi_day30  ," +
        " (sum(c45) / sum(total_cost)    ) AS Roi_day45  , (sum(c60) / sum(total_cost)    ) AS Roi_day60  FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 90 DAY)GROUP BY install_date";
    
    public final static String waoOverseas_query_sheet2_Rio1_Android = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(total_cost)) AS Roi_day1,(sum(c2) / sum(total_cost)) AS Roi_day2,(sum(c3) / sum(total_cost)) AS Roi_day3,(sum(c4) / sum(total_cost)) AS Roi_day4," +
        "(sum(c5) / sum(total_cost)) AS Roi_day5,(sum(c6) / sum(total_cost)) AS Roi_day6,(sum(c7) / sum(total_cost)) AS Roi_day7,(sum(c14) / sum(total_cost)) AS Roi_day14,(sum(c20) / sum(total_cost)) AS Roi_day20,(sum(c30) / sum(total_cost)    ) AS Roi_day30  " +
        " ,(sum(c45) / sum(total_cost)) AS Roi_day45  , (sum(c60) / sum(total_cost)    ) AS Roi_day60  FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 90 DAY) and platform ='android'  GROUP BY install_date";
    
    public final static String waoOverseas_query_sheet2_Rio1_ios = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(total_cost)) AS Roi_day1,(sum(c2) / sum(total_cost)) AS Roi_day2,(sum(c3) / sum(total_cost)) AS Roi_day3,(sum(c4) / sum(total_cost)) AS Roi_day4," +
        "(sum(c5) / sum(total_cost)) AS Roi_day5,(sum(c6) / sum(total_cost)) AS Roi_day6,(sum(c7) / sum(total_cost)) AS Roi_day7,(sum(c14) / sum(total_cost)) AS Roi_day14,(sum(c20) / sum(total_cost)) AS Roi_day20,(sum(c30) / sum(total_cost)    ) AS Roi_day30  " +
        "  ,(sum(c45) / sum(total_cost)) AS Roi_day45  , (sum(c60) / sum(total_cost)    ) AS Roi_day60  FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 90 DAY) and platform ='ios'  GROUP BY install_date";
    public final static String waoOverseas_query_sheet2_Rio1_bigger = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(total_cost)) AS Roi_day1,(sum(c2) / sum(total_cost)) AS Roi_day2,(sum(c3) / sum(total_cost)) AS Roi_day3,(sum(c4) / sum(total_cost)) AS Roi_day4," +
        "(sum(c5) / sum(total_cost)) AS Roi_day5,(sum(c6) / sum(total_cost)) AS Roi_day6,(sum(c7) / sum(total_cost)) AS Roi_day7,(sum(c14) / sum(total_cost)) AS Roi_day14,(sum(c20) / sum(total_cost)) AS Roi_day20,(sum(c30) / sum(total_cost)    ) AS Roi_day30  " +
        " , (sum(c45) / sum(total_cost)) AS Roi_day45  , (sum(c60) / sum(total_cost)    ) AS Roi_day60  FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 90 DAY) and media_source not in ('91ava_int','Organic' ,'Youtubeofficalvideo' ,'LECross','YoutubeC2AVideo')  GROUP BY install_date";
    
    public final static String waoOverseas_query_sheet2_Rio1_bigger_Android = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(total_cost)) AS Roi_day1,(sum(c2) / sum(total_cost)) AS Roi_day2,(sum(c3) / sum(total_cost)) AS Roi_day3,(sum(c4) / sum(total_cost)) AS Roi_day4," +
        "(sum(c5) / sum(total_cost)) AS Roi_day5,(sum(c6) / sum(total_cost)) AS Roi_day6,(sum(c7) / sum(total_cost)) AS Roi_day7,(sum(c14) / sum(total_cost)) AS Roi_day14,(sum(c20) / sum(total_cost)) AS Roi_day20,(sum(c30) / sum(total_cost)    ) AS Roi_day30  " +
        ", (sum(c45) / sum(total_cost)) AS Roi_day45  , (sum(c60) / sum(total_cost)    ) AS Roi_day60   FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 90 DAY) and platform ='android' and media_source not in ('91ava_int','Organic' ,'Youtubeofficalvideo' ,'LECross','YoutubeC2AVideo')  GROUP BY install_date";
    public final static String waoOverseas_query_sheet2_Rio1_bigger_ios = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(total_cost)) AS Roi_day1,(sum(c2) / sum(total_cost)) AS Roi_day2,(sum(c3) / sum(total_cost)) AS Roi_day3,(sum(c4) / sum(total_cost)) AS Roi_day4," +
        "(sum(c5) / sum(total_cost)) AS Roi_day5,(sum(c6) / sum(total_cost)) AS Roi_day6,(sum(c7) / sum(total_cost)) AS Roi_day7,(sum(c14) / sum(total_cost)) AS Roi_day14,(sum(c20) / sum(total_cost)) AS Roi_day20,(sum(c30) / sum(total_cost)    ) AS Roi_day30  " +
        " ,(sum(c45) / sum(total_cost)) AS Roi_day45  , (sum(c60) / sum(total_cost)    ) AS Roi_day60 FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 90 DAY) and platform ='ios' and media_source not in ('91ava_int','Organic' ,'Youtubeofficalvideo' ,'LECross','YoutubeC2AVideo')  GROUP BY install_date";
    public final static String waoOverseas_query_sheet2_Rio1_1 = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(install_count)) AS Rev_day1,(sum(c2) / sum(install_count)) AS Rev_day2,(sum(c3) / sum(install_count)) AS Rev_day3,(sum(c4) / sum(install_count)) AS Rev_day4," +
        "(sum(c5) / sum(install_count)) AS Rev_day5,(sum(c6) / sum(install_count)) AS Rev_day6,(sum(c7) / sum(install_count)) AS Rev_day7,(sum(c14) / sum(install_count)) AS Rev_day14,(sum(c20) / sum(install_count)) AS Rev_day20,(sum(c30) / sum(install_count)    ) AS Rev_day30  " +
        "   FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 50 DAY)GROUP BY install_date";
    
    public final static String waoOverseas_query_sheet2_Rio1_1_Android = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(install_count)) AS Rev_day1,(sum(c2) / sum(install_count)) AS Rev_day2,(sum(c3) / sum(install_count)) AS Rev_day3,(sum(c4) / sum(install_count)) AS Rev_day4," +
        "(sum(c5) / sum(install_count)) AS Rev_day5,(sum(c6) / sum(install_count)) AS Rev_day6,(sum(c7) / sum(install_count)) AS Rev_day7,(sum(c14) / sum(install_count)) AS Rev_day14,(sum(c20) / sum(install_count)) AS Rev_day20,(sum(c30) / sum(install_count)    ) AS Rev_day30  " +
        "   FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 50 DAY) and platform ='android' GROUP BY install_date";
    
    public final static String waoOverseas_query_sheet2_Rio1_1_ios = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(install_count)) AS Rev_day1,(sum(c2) / sum(install_count)) AS Rev_day2,(sum(c3) / sum(install_count)) AS Rev_day3,(sum(c4) / sum(install_count)) AS Rev_day4," +
        "(sum(c5) / sum(install_count)) AS Rev_day5,(sum(c6) / sum(install_count)) AS Rev_day6,(sum(c7) / sum(install_count)) AS Rev_day7,(sum(c14) / sum(install_count)) AS Rev_day14,(sum(c20) / sum(install_count)) AS Rev_day20,(sum(c30) / sum(install_count)    ) AS Rev_day30  " +
        "   FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 50 DAY) and platform ='ios' GROUP BY install_date";
    public final static String waoOverseas_query_sheet4_channelCountryInstalls = 
        "SELECT country,platform, media_source ,SUM(install_count) as installs,install_date FROM market_daily_report  WHERE country in " +
        " ( SELECT t.country FROM ( SELECT country, sum(install_count) AS install_count FROM market_daily_report where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')),INTERVAL 8 DAY) GROUP BY country ORDER BY install_count DESC LIMIT 5 ) AS t )" + 
        " and install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')),INTERVAL 8 DAY) GROUP BY country,platform,install_date,media_source ORDER BY  country,platform, SUM(install_count) desc";
    public final static String waoOverseas_query_sheet4_channelCountryInstallsTotal = 
        "SELECT country,SUM(install_count) as installs,install_date FROM market_daily_report WHERE country in " +
        " ( SELECT t.country FROM ( SELECT country, sum(install_count) AS install_count FROM market_daily_report where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')),INTERVAL 8 DAY) GROUP BY country ORDER BY install_count DESC LIMIT 5 ) AS t )" + 
        " and install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')),INTERVAL 8 DAY) GROUP BY country,install_date ORDER BY  country, SUM(install_count) desc";
    
    
    
    
    public final static String waoOverseas_query_sheet2_Rio1_1_filtterMed = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(install_count)) AS Rev_day1,(sum(c2) / sum(install_count)) AS Rev_day2,(sum(c3) / sum(install_count)) AS Rev_day3,(sum(c4) / sum(install_count)) AS Rev_day4," +
        "(sum(c5) / sum(install_count)) AS Rev_day5,(sum(c6) / sum(install_count)) AS Rev_day6,(sum(c7) / sum(install_count)) AS Rev_day7,(sum(c14) / sum(install_count)) AS Rev_day14,(sum(c20) / sum(install_count)) AS Rev_day20,(sum(c30) / sum(install_count)    ) AS Rev_day30  " +
        "   FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 50 DAY) and media_source not in ('91ava_int','Organic' ,'Youtubeofficalvideo' ,'LECross','YoutubeC2AVideo') GROUP BY install_date";
    
    public final static String waoOverseas_query_sheet2_Rio1_1_filtterMed_Android = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(install_count)) AS Rev_day1,(sum(c2) / sum(install_count)) AS Rev_day2,(sum(c3) / sum(install_count)) AS Rev_day3,(sum(c4) / sum(install_count)) AS Rev_day4," +
        "(sum(c5) / sum(install_count)) AS Rev_day5,(sum(c6) / sum(install_count)) AS Rev_day6,(sum(c7) / sum(install_count)) AS Rev_day7,(sum(c14) / sum(install_count)) AS Rev_day14,(sum(c20) / sum(install_count)) AS Rev_day20,(sum(c30) / sum(install_count)    ) AS Rev_day30  " +
        "   FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 50 DAY) and platform ='android' and media_source not in ('91ava_int','Organic' ,'Youtubeofficalvideo' ,'LECross','YoutubeC2AVideo') GROUP BY install_date";
    public final static String waoOverseas_query_sheet2_Rio1_1_filtterMed_ios = 
        "SELECT install_date, sum(total_cost) AS total_cost,(sum(c1) / sum(install_count)) AS Rev_day1,(sum(c2) / sum(install_count)) AS Rev_day2,(sum(c3) / sum(install_count)) AS Rev_day3,(sum(c4) / sum(install_count)) AS Rev_day4," +
        "(sum(c5) / sum(install_count)) AS Rev_day5,(sum(c6) / sum(install_count)) AS Rev_day6,(sum(c7) / sum(install_count)) AS Rev_day7,(sum(c14) / sum(install_count)) AS Rev_day14,(sum(c20) / sum(install_count)) AS Rev_day20,(sum(c30) / sum(install_count)    ) AS Rev_day30  " +
        "   FROM market_daily_report  WHERE install_date > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 50 DAY) and platform ='ios' and media_source not in ('91ava_int','Organic' ,'Youtubeofficalvideo' ,'LECross','YoutubeC2AVideo') GROUP BY install_date";
    
    
    
    
    public final static String waoOverseas_query_sheet4_channelCountryInstallsTotalFinsh = 
        "select a.country,SUM(a.installs) from (" + waoOverseas_query_sheet4_channelCountryInstallsTotal + ") a   GROUP BY a.country  ORDER BY SUM(a.installs) desc";
    
    public final static String waoOverseas_query_sheet4_getAlldates = 
        "select install_date from (" + waoOverseas_query_sheet4_channelCountryInstalls + ") t group by t.install_date";
    public final static String WAOOVERSEAS_QUERY_SHEET4_CHANNELCOUNTRYINSTALLSTOTAL_STRING = 
        "select doi.country,doi.platform, doi.media_source ,sum(doi.installs) as totalDaySInstalls from ( " +waoOverseas_query_sheet4_channelCountryInstalls+") as doi GROUP BY doi.country,doi.platform, doi.media_source";    
    public final static String waoOverSeas_query_getAllDate = 
        "SELECT install_date  from   market_daily_report  GROUP BY install_date;";  
    public final static String waoOverseas_query_sheet3_Rio1 = 
        "SELECT M,install_date,sum(total_cost) as total_cost,ROUND((sum(c1) / sum(total_cost)), 5) as Rev_day1,ROUND((sum(c2) / sum(total_cost)), 5) as Rev_day2,ROUND((sum(c3) / sum(total_cost)), 5) as Rev_day3," +
        "  ROUND((sum(c4) / sum(total_cost)), 5) as Rev_day4,ROUND((sum(c5) / sum(total_cost)), 5) as Rev_day5,ROUND((sum(c6) / sum(total_cost)), 5) as Rev_day6,ROUND((sum(c7) / sum(total_cost)), 5) as Rev_day7,ROUND((sum(c14) / sum(total_cost)), 5) as Rev_day14,ROUND((sum(c20) / sum(total_cost)), 5) as Rev_day20," +
        "ROUND((sum(c30) / sum(total_cost)), 5) as Rev_day30 FROM  market_daily_report  GROUP BY install_date";
    public final static String waoOverseas_query_sheet5_dateOrigin = 
        "SELECT install_date,sum(install_count) as totalInstalls,t.platform,country_tier  FROM  market_daily_report t where t.install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 8 DAY) GROUP BY install_date,t.platform,country_tier;";
    
    public final static String waoOverseas_query_sheet5_total = 
        "SELECT install_date,sum(install_count) as totalInstalls FROM market_daily_report t where t.install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 8 DAY)  and country not in ('IN')  GROUP BY install_date";
    
    public final static String waoOverseas_query_sheet5_result = 
        "select t.install_date,t.totalInstalls,a.totalInstalls_a,a.country_tier, (a.totalInstalls_a/t.totalInstalls) as installsOFP ,b.platform,b.totalInstalls_b  " +
        ", (b.totalInstalls_b / t.totalInstalls) as installsOfPlatform from ( SELECT install_date,sum(install_count) as totalInstalls FROM market_daily_report t where t.install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 8 DAY) AND country NOT IN ('IN') " +
        " GROUP BY install_date) t, ( SELECT install_date, sum(install_count) as totalInstalls_a, country_tier FROM market_daily_report t where t.install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 8 DAY) " +
        "  and country not in ('IN') GROUP BY  install_date,country_tier) a ,( SELECT install_date, sum(install_count) as totalInstalls_b, t.platform, country_tier FROM market_daily_report t where t.install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 8 DAY)" +
        "   and country not in ('IN') GROUP BY install_date, t.platform,country_tier) b where t.install_date = a.install_date and a.install_date = b.install_date and a.country_tier = b.country_tier" ;
    
    public final static String waoOverseas_query_sheet5_dates=
        "select a.install_date from ( " + waoOverseas_query_sheet5_result + " ) a group by a.install_date";
    public final static String waoOverseas_query_sheet5_1Tier =
        "select a.install_date,a.totalLv5,a.country_tier,b.totalLv5Total,(a.totalLv5/a.totoalInstalss_tier) as lv5Pre from (" +
        " (SELECT install_date,sum(lv5) as totalLv5,country_tier,  SUM(install_count) as totoalInstalss_tier FROM market_daily_report  where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 8 DAY)  and country not in ('IN') GROUP BY install_date,country_tier) a," +
        " (SELECT install_date,sum(lv5) as totalLv5Total FROM market_daily_report  where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 8 DAY)  and country not in ('IN') GROUP BY install_date) b" +
        " ) where a.install_date = b.install_date;";
    public final static String waoOverseas_query_sheet5_1PlatForm =
        "select a.install_date,a.totalLv5Day,b.totalLv5Platfrom,a.country_tier,b.platform ,(totalLv5Platfrom/totalInstalss) as lv5Pre from (" + 
        " (SELECT install_date,sum(lv5) as totalLv5Day,country_tier FROM market_daily_report where install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 8 DAY) and country not in ('IN') GROUP BY install_date,country_tier) a," + 
        "(SELECT install_date,sum(lv5) as totalLv5Platfrom,country_tier, sum(install_count) as totalInstalss,platform FROM market_daily_report t where t.install_date > DATE_SUB((DATE_FORMAT(NOW(),'%Y-%m-%d')), INTERVAL 8 DAY) and country not in ('IN') GROUP BY install_date,t.platform,country_tier) b" +
        
        ") where a.install_date = b.install_date  and a.country_tier = b.country_tier";
    
    
    public final static String waoOverseas_query_sheet5_1Day= 
        "SELECT install_date,sum(lv5) AS totalLv5,SUM(install_count),(sum(lv5)/SUM(install_count) ) as lv5Pre from market_daily_report "+
        " WHERE install_date > DATE_SUB(    (DATE_FORMAT(NOW(), '%Y-%m-%d')  ),INTERVAL 8 DAY) AND country NOT IN ('IN') GROUP BY install_date";
    
    public final static String WAOOVERSEAS_QUERY_MOUNTH_STRING =
        "select t.media_source,t.partner,t.platform,t.utc8_install_ym,t.cost,t.m0/t.cost as m0Pre," + 
        "t.m1/t.cost as m1Pre,t.m2/t.cost as m2Pre,t.m3/t.cost as m3Pre,t.m4/t.cost as m4Pre,t.m5/t.cost as m5Pre," +
        "t.m6/t.cost as m6Pre,t.m7/t.cost as m7Pre,t.m8/t.cost as m8Pre,t.m9/t.cost as m9Pre,t.m10/t.cost as m10Pre" +
        " from market_month_report t  ORDER BY media_source,partner,platform,utc8_install_ym;";
    public final static String WAOOVERSEAS_QUERY_MOUNTH_STRINGGROUPBY =
        "select t.media_source,t.platform,t.utc8_install_ym,round(sum(t.cost),2) as cost ,CONCAT(ROUND(SUM(t.m0)/sum(t.cost) *100,2),'%') as m0Pre," + 
        "concat(ROUND(SUM(t.m1)/sum(t.cost) *100,2),'%') as m1Pre,concat(ROUND(SUM(t.m2)/sum(t.cost) *100,2),'%') as m2Pre," + 
        "concat(ROUND(SUM(t.m3)/sum(t.cost) *100,2),'%') as m3Pre,concat(ROUND(SUM(t.m4)/sum(t.cost) *100,2),'%') as m4Pre,concat(ROUND(SUM(t.m5)/sum(t.cost) *100,2),'%') as m5Pre," +
        "concat(ROUND(SUM(t.m6)/sum(t.cost) *100,2),'%') as m6Pre,concat(ROUND(SUM(t.m7)/sum(t.cost)*100,2),'%') as m7Pre,concat(ROUND(SUM(t.m8)/sum(t.cost) *100,2),'%') as m8Pre,concat(ROUND(SUM(t.m9)/sum(t.cost) *100,2),'%') as m9Pre,concat(ROUND(SUM(t.m10)/sum(t.cost) *100,2),'%') as m10Pre " +
        " from market_month_report t  GROUP BY media_source,platform,utc8_install_ym ORDER BY media_source,platform,utc8_install_ym;";
    public final static String WAOOVERSEAS_QUERY_MOUNTH_STRING_Total = 
        "select media_source,round(sum(cost),2) as cost  from market_month_report  group by media_source;";
    public final static String WAOOVERSEAS_QUERY_MOUNTH_STRING_PLATFORM_Total =
        "select media_source,round(sum(cost),2) as cost ,platform from market_month_report  group by media_source,platform;";
    public final static String WAOOVERSEAS_QUERY_MOUNTH_STRINGORDERBY = 
        "select media_source,platform, utc8_install_ym from market_month_report  group by media_source,platform,utc8_install_ym;";
    
    public final static String WAOOVERSEAS_QUERY_MOUNTH_STRING_Total_SHEET2 =
        "select t.media_source,ROUND(sum(t.cost),2) as cost ,CONCAT(ROUND(SUM(t.m0)/sum(t.cost) *100,2),'%') as m0Pre," +
        "concat(ROUND(SUM(t.m1)/sum(t.cost) *100,2),'%') as m1Pre,concat(ROUND(SUM(t.m2)/sum(t.cost) *100,2),'%') as m2Pre," +
        "concat(ROUND(SUM(t.m3)/sum(t.cost) *100,2),'%') as m3Pre,concat(ROUND(SUM(t.m4)/sum(t.cost) *100,2),'%') as m4Pre,"+
        "concat(ROUND(SUM(t.m5)/sum(t.cost) *100,2),'%') as m5Pre,"+
        "concat(ROUND(SUM(t.m6)/sum(t.cost) *100,2),'%') as m6Pre,concat(ROUND(SUM(t.m7)/sum(t.cost)*100,2),'%')  as m7Pre,"+
        "concat(ROUND(SUM(t.m8)/sum(t.cost) *100,2),'%') as m8Pre,"+
        "concat(ROUND(SUM(t.m9)/sum(t.cost) *100,2),'%') as m9Pre,concat(ROUND(SUM(t.m10)/sum(t.cost) *100,2),'%') as m10Pre"+
        " from market_month_report t  GROUP BY media_source";
    
    public final static String WAOOVERSEAS_QUERY_MOUNTH_STRING_PLATFORM_Total_SHEET2 =
        "select t.media_source,ROUND(sum(t.cost),2) as cost ,platform,CONCAT(ROUND(SUM(t.m0)/sum(t.cost) *100,2),'%') as m0Pre," +
        "concat(ROUND(SUM(t.m1)/sum(t.cost) *100,2),'%') as m1Pre,concat(ROUND(SUM(t.m2)/sum(t.cost) *100,2),'%') as m2Pre," +
        "concat(ROUND(SUM(t.m3)/sum(t.cost) *100,2),'%') as m3Pre,concat(ROUND(SUM(t.m4)/sum(t.cost) *100,2),'%') as m4Pre,"+
        "concat(ROUND(SUM(t.m5)/sum(t.cost) *100,2),'%') as m5Pre,"+
        "concat(ROUND(SUM(t.m6)/sum(t.cost) *100,2),'%') as m6Pre,concat(ROUND(SUM(t.m7)/sum(t.cost)*100,2),'%')  as m7Pre,"+
        "concat(ROUND(SUM(t.m8)/sum(t.cost) *100,2),'%') as m8Pre,"+
        "concat(ROUND(SUM(t.m9)/sum(t.cost) *100,2),'%') as m9Pre,concat(ROUND(SUM(t.m10)/sum(t.cost) *100,2),'%') as m10Pre"+
        " from market_month_report t  GROUP BY media_source,platform";
    
    
    public final static String fiveRankAlarm = " select " +
    "( " + 
    "  COUNT((case when b.city_level >= 4 then 'fenzi1' end) ) " +
    " / " +
    " COUNT((case when b.city_level >= 0 then 'fenzi1' end) ) " +
    ") as result,COUNT((case when b.city_level >= 4 then 'fenzi1' end) ) as lv5Users ,COUNT((case when b.city_level >= 0 then 'fenzi1' end) ) as allUsers " +
    "from `advertiser`.`appsflyer_info_new`  a,`aoz_sso`.`user_account` b "+
    "where a.install_record=1 " +
    " and a.user_id = b.id " +
    " and DATE_FORMAT(DATE_ADD(a.install_time,INTERVAL 8 hour), '%Y-%m-%d %H:%i:%S') >  DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 0 MINUTE)" +
    " and DATE_FORMAT(DATE_ADD(a.install_time,INTERVAL 8 hour), '%Y-%m-%d %H:%i:%S') <  DATE_SUB((DATE_FORMAT(DATE_ADD(NOW(),INTERVAL 8 hour), '%Y-%m-%d %H:%i:%S' )),INTERVAL 5 MINUTE) " +
    "and a.platform = ? ";
}


