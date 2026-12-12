package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPopularity;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

import java.util.List;
import java.util.Map;

@Deprecated
public class ClearUserPopularityEvent extends ScheduleEvent {
	
	private static final int MAX_UPDATE_COUNT = 1000;
	private int offset ;
    public ClearUserPopularityEvent(int offset) {
        super(0);
        this.offset = offset;
    }
	
	
    @SuppressWarnings("rawtypes")
    @Override
    public void exec() {
//        try {
//            long now = Time.nowLong();
//            long firstDayOfMonth = Time.getFirstDayOfMonth();
//            firstDayOfMonth += offset*Time.Day;
//            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
//            if(now > firstDayOfMonth+ Time.Hour*3 && now < firstDayOfMonth + Time.Day) {
//            	List<Map> idCountList = (List<Map>) dbTool.getJdbcTemplate()
//                        .queryForList("select user_id, cur_popularity from " + UserPopularity.EntryTableName  + " where last_month_clear_time <= " + (Time.nowLong() - Time.Day * 27)
//                               +  " limit " + MAX_UPDATE_COUNT);
//            	
//	        	for (Map m : idCountList) {
//	                long userId = Long.parseLong(m.get("user_id").toString());
//	                int count = Integer.parseInt(m.get("cur_popularity").toString());
//	                UserPopularity userPopularity = PopularityService.instance.get(userId);
//	                UserInfo user = AccountService.instance.getUserInfo(userId);
//	                if(userPopularity != null && user != null) {
//	                	userPopularity.setLastMonthClearTime(now);
//	                	userPopularity.setCurPopularity(0);
//	                	PopularityService.instance.updateUserPopularity(userPopularity);
//	                	PopularityService.instance.refreshUserPopularity(userId);
//	                	if(user.hasAlliance()) {
//	                		PopularityService.instance.refreshAlliancePopularity(user.getAllianceId());
//	                	}
//	                	LoggerService.debug("ClearUserPopularityEvent monthclear user:{},count:{}",userId,count);
//	                }
//	                
//	            }
//            	
//            }
//            
//            long firstDatOfYear =  Time.getFirstDayOfYear();
//            firstDatOfYear += offset * Time.Day;
//            if(now > firstDatOfYear && now < firstDatOfYear + Time.Day) {
//
//            	List<Map> idCountList = (List<Map>) dbTool.getJdbcTemplate()
//                        .queryForList("select user_id, max_popularity from " + UserPopularity.EntryTableName  + " where last_year_clear_time <= " + (Time.nowLong() - Time.Day * 360)
//                               +  " limit " + MAX_UPDATE_COUNT);
//            	
//	        	for (Map m : idCountList) {
//	                long userId = Long.parseLong(m.get("user_id").toString());
//	                int count = Integer.parseInt(m.get("max_popularity").toString());
//	                UserPopularity userPopularity = PopularityService.instance.get(userId);
//	                UserInfo user = AccountService.instance.getUserInfo(userId);
//	                if(userPopularity != null && user != null) {
//	                	userPopularity.setLastYearClearTime(now);
//	                	userPopularity.setMaxPopularity(0);
//	                	PopularityService.instance.updateUserPopularity(userPopularity);
//	                	PopularityService.instance.refreshUserPopularity(userId);
//	                	if(user.hasAlliance()) {
//	                		PopularityService.instance.refreshAlliancePopularity(user.getAllianceId());
//	                	}
//	                	LoggerService.debug("ClearUserPopularityEvent yearclear user:{},count:{}",userId,count);
//	                }
//	                
//	            }
//            }
//            
//        } catch (Exception e) {
//            LoggerService.error(this.getClass() + " error!", e);
//        }
    }

    @Override
    public String getId() {
        return getEventId();
    }

    public static String getEventId() {
        return ClearUserPopularityEvent.class.getSimpleName();
    }
}
