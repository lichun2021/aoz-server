package com.camelgames.doomsdayserver.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.SystemPushNotificationConf;
import com.camelgames.doomsdayserver.bean.SystemPushNotificationConf.SystemNotificationL10nConf;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserPushCallback;
import com.camelgames.doomsdayserver.bean.UserPushCallbackLog;
import com.camelgames.doomsdayserver.bean.UserPushNotificaton;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class SystemPushNotificationService {

    public static SystemPushNotificationService instance;
    protected GameStorageManager storageManager;

    public SystemPushNotificationService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserPushCallbackLog log) {
        storageManager.create(log);
    }
    
    public void update(UserPushCallbackLog log) {
        storageManager.update(log);
    }
    
    public void create(UserPushNotificaton userpn) {
        storageManager.create(userpn);
    }

    public void update(UserPushNotificaton userpn) {
        storageManager.update(userpn);
    }

    public void delete(UserPushNotificaton userpn) {
        storageManager.delete(userpn);

    }

    public UserPushCallbackLog getLastUserPushCallbackLog(long userId){
        List<UserPushCallbackLog> list = storageManager.query(UserPushCallbackLog.class, userId);
        if(list == null || list.isEmpty()){
            return null;
        }
        UserPushCallbackLog log = list.get(0);
        for(UserPushCallbackLog l:list){
            if(l.getCreateTime() > log.getCreateTime()){
                log = l;
            }
        }
        return log;
    }
    
    public UserPushNotificaton getUserPushNotification(long userId) {
        return this.storageManager.getCross(UserPushNotificaton.class, userId);
    }

    public UserPushNotificaton getOrCreateUserPushNotificaton(UserInfo user) {
        UserPushNotificaton notification = this.getUserPushNotification(user.getId());
        if (notification == null) {
            notification = new UserPushNotificaton();
            notification.setUserId(user.getId());
            this.create(notification);
        }

        return notification;
    }

    public void update(UserPushCallback callback) {
        storageManager.update(callback);
    }
    
    public UserPushCallback getUserPushCallback(long userId) {
        return this.storageManager.getCross(UserPushCallback.class, userId);
    }

    public UserPushCallback getOrCreateUserPushCallback(long userId) {
    	UserPushCallback callback = this.getUserPushCallback(userId);
        if (callback == null) {
        	callback = new UserPushCallback();
        	callback.setId(userId);
        	callback.setPushDay(0);
        	callback.setPushRewardDay(0);
        	callback.setComebackState(0);
            this.storageManager.create(callback);
        }

        return callback;
    }
    
    public int getComebackState(long userId) {
        UserPushCallback pushCallback =  this.storageManager.getCross(UserPushCallback.class, userId);
        if(pushCallback == null){
            return 0;
        }
        return pushCallback.getComebackState();
    }

    
    private List<SystemPushNotificationConf> getCallbackSystemNotification() {
        String sql = "select * from push_notify,push_notify_server where push_notify.id=push_notify_server.push_id  and begin_time <=? and end_time>=? and is_send = 1 and type in (50,51,52) ";
        Object[] params = new Object[] { System.currentTimeMillis(), System.currentTimeMillis() };
        return getSystemPushNotification(sql, params);
    }

    private List<SystemPushNotificationConf> getCustomSystemNotification() {
        String sql = "select * from push_notify,push_notify_server where push_notify.id=push_notify_server.push_id and push_notify_server.server_id=? and begin_time <=? and end_time>=? and is_send = 1 and type=53 ";
        Object[] params = new Object[] { ConstantConfig.server_id, System.currentTimeMillis(), System.currentTimeMillis() };
        return getSystemPushNotification(sql, params);
    }

    private List<SystemPushNotificationConf> getSystemPushNotification(String sql, Object[] params) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        @SuppressWarnings("unchecked")
        List<SystemPushNotificationConf> list = (List<SystemPushNotificationConf>) dbTool.getJdbcTemplate().query(sql, params, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<SystemPushNotificationConf> resList = Lists.newArrayList();
                while (rs.next()) {
                    long id = rs.getLong("id");
                    String name = rs.getString("name");
                    SystemPushNotificationConf conf = new SystemPushNotificationConf();
                    try {
                        conf.processRow(rs);
                    } catch (Exception e) {
                        LoggerService.error("load push_notify from activity error, id=" + id + " name:" + name, e);
                        continue;
                    }
                    resList.add(conf);
                }
                return resList;
            }

        });
        List<Long> ids = new ArrayList<Long>();
        for (SystemPushNotificationConf conf : list) {
            ids.add(conf.getId());
        }
        List<SystemPushNotificationConf> newList = new ArrayList<SystemPushNotificationConf>();
        if (ids.size() > 0) {
            String l10nSql = "select * from push_notify_l10n where push_id in (" + StringUtils.join(ids, ",") + ")";
            @SuppressWarnings("unchecked")
            List<SystemNotificationL10nConf> l10nMailList = (List<SystemNotificationL10nConf>) dbTool.getJdbcTemplate().query(l10nSql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<SystemNotificationL10nConf> resList = new ArrayList<SystemNotificationL10nConf>();
                    while (rs.next()) {
                        try {
                            SystemNotificationL10nConf conf = new SystemPushNotificationConf.SystemNotificationL10nConf();
                            conf.processRow(rs);
                            resList.add(conf);
                        } catch (Exception e) {
                            LoggerService.error("load push_notify content from activity error, id=" + rs.getInt("id"), e);
                        }
                    }
                    return resList;
                }
            });

            for (SystemPushNotificationConf conf : list) {
                List<SystemNotificationL10nConf> l10nList = new ArrayList<SystemNotificationL10nConf>();
                for (SystemNotificationL10nConf l10nConf : l10nMailList) {
                    if (l10nConf.getPushId() == conf.getId()) {
                        l10nList.add(l10nConf);
                    }
                }
                conf.setL10nList(l10nList);
                newList.add(conf);
            }
        }

        return list;
    }

    public void checkAndSendCallBackNotification() {
        List<SystemPushNotificationConf> list = getCallbackSystemNotification();
        if (list.size() > 0) {
            List<UserInfo> userList = storageManager.getDbTool().getList("select * from user_info where last_sync_time< ?", new Object[] { Time.nowInt() - (3600 * 24) }, UserInfo.class);
            for (UserInfo userInfo : userList) {
                int lossDay = Math.abs((Time.nowInt() - userInfo.getLastSyncTime()) / (3600 * 24));
                UserPushNotificaton userPushNotification = getOrCreateUserPushNotificaton(userInfo);
                boolean isUpdate = false;
                for (SystemPushNotificationConf nconf : list) {
                    if (lossDay == 1 && nconf.isOneDayLossPush()) {
                        if (!Time.isSameDay(userPushNotification.getOneDayLossPushTime(), Time.nowInt())) {
                            SystemNotificationL10nConf txtConf = nconf.getL10nConfByLanguage(userInfo.getLanguage());
                            if (txtConf != null) {
                                OfflineMsgService.instance.recordSystemMessage(userInfo, nconf.getType(), txtConf.getTitle(), txtConf.getContent());
                                userPushNotification.setOneDayLossPushTime(Time.nowInt());
                                isUpdate = true;
                            }
                        }
                        break;
                    } else if (lossDay == 3 && nconf.isThreeDayLossPush()) {
                        if (!Time.isSameDay(userPushNotification.getThreeDayLossPushTime(), Time.nowInt())) {
                            SystemNotificationL10nConf txtConf = nconf.getL10nConfByLanguage(userInfo.getLanguage());
                            if (txtConf != null) {
                                OfflineMsgService.instance.recordSystemMessage(userInfo, nconf.getType(), txtConf.getTitle(), txtConf.getContent());
                                userPushNotification.setThreeDayLossPushTime(Time.nowInt());
                                isUpdate = true;
                            }
                        }
                        break;
                    } else if (lossDay > 3 && nconf.isOtherDayLossPush() && lossDay <= 3 * 10 + 3) {
                        if (!Time.isSameDay(userPushNotification.getOtherDayLossPushTime(), Time.nowInt()) && lossDay % 3 == 0) {
                            SystemNotificationL10nConf txtConf = nconf.getL10nConfByLanguage(userInfo.getLanguage());
                            if (txtConf != null) {
                                OfflineMsgService.instance.recordSystemMessage(userInfo, nconf.getType(), txtConf.getTitle(), txtConf.getContent());
                                userPushNotification.setOtherDayLossPushTime(Time.nowInt());
                                isUpdate = true;
                            }
                        }
                        break;
                    }

                }
                if (isUpdate) {
                    this.update(userPushNotification);
                }
            }

        }

    }

    public void checkAndSendCustomNotification() {
        List<SystemPushNotificationConf> allList = this.getCustomSystemNotification();
        if (allList.size() > 0) {
            List<Long> alreadyPushList = SystemConfigService.instance.getCusomPushNotificationList();
            List<SystemPushNotificationConf> sendList = new ArrayList<SystemPushNotificationConf>();
            for (SystemPushNotificationConf nconf : allList) {
                if (!alreadyPushList.contains(nconf.getId())) {
                    sendList.add(nconf);
                }
            }
            if (sendList.size() == 0) {
                return;
            }

            List<UserInfo> userList = storageManager.getDbTool().getList("select * from user_info ", new Object[] {}, UserInfo.class);
            for (SystemPushNotificationConf conf : sendList) {
                for (UserInfo user : userList) {
                    if (conf.getRegistDay() > 0) {
                        if ((Time.nowInt() - user.getCreateTime()) / (3600 * 24) > conf.getRegistDay()) {
                            continue;
                        }
                    }
                    if (!conf.isChannelMatch(user.getLoginChannel()) || !conf.isContryMatch(user.getCountryCode())) {
                        continue;
                    }
                    if (conf.getSubChannels().size() > 0) {
                        UserInfoExt userExt = AccountExtService.instance.findUserInfoExt(user.getId());
                        if (userExt == null || !conf.isSubChannelMatch(userExt.getSubChannel())) {
                            continue;
                        }

                    }
                    SystemNotificationL10nConf txtConf = conf.getL10nConfByLanguage(user.getLanguage());
                    if (txtConf != null) {
                    	LoggerService.debug("checkAndSendCustomNotification push id:{},user:{}", txtConf.getPushId(),user.getId());
                        OfflineMsgService.instance.recordSystemMessage(user, conf.getType(), txtConf.getTitle(), txtConf.getContent());
                    }
                }
                alreadyPushList.add(conf.getId());
            }
            if (alreadyPushList.size() > 30) {
                alreadyPushList.subList(0, alreadyPushList.size() - 30);
            }
            SystemConfigService.instance.setCusomPushNotificationList(alreadyPushList);
        }

    }

    public void setUserClientZeroTime(UserInfo user, Integer clientTime) {
        UserPushNotificaton userPushNotification = this.getOrCreateUserPushNotificaton(user);
        if (clientTime != null && clientTime != userPushNotification.getClientZeroTime()) {
            userPushNotification.setClientZeroTime(clientTime);
            this.update(userPushNotification);
        }
    }

    public boolean userClientIsNight(long userId) {
        UserPushNotificaton userPushNotification = this.getUserPushNotification(userId);
        if (userPushNotification == null) {
            return false;
        }
        int currentHour = userPushNotification.getClientTimeHour();
        return currentHour >= 23 || currentHour < 7;
    }
    
    public void checkAndSendCallBackNotificationByConf() {
        for (OfflineMsgPushManager.UserRecord r : OfflineMsgPushManager.userRecordMap.values()) {
            if (!WorldUserManager.getInstance().isLocalUser(r.userId)) {
                continue;
            }
            long userId = r.userId;
            int lastSyncTime = r.lastSyncTime;
            int cityLevel = r.cityLevel;
            int tempPushDay = r.pushDay;

            int lossDay = Math.abs((Time.nowInt() - lastSyncTime) / (3600 * 24));
            if(lossDay < 1){
            	continue;
            }

            UserPushCallback pushCallback = getOrCreateUserPushCallback(userId);
            int nextPushDay = getNextPushDay(lossDay, tempPushDay); //这个是用内存缓存里面的计算，先过滤一些用户,减轻同一个Transaction载入过多东西的内存压力
            if (lossDay >= nextPushDay) {
                nextPushDay = getNextPushDay(lossDay, pushCallback.getPushDay());
                boolean isUpdate = false;
                if(lossDay >= nextPushDay){
                    int targetCityLevel = getNextPushCityLevel(nextPushDay);
                    if (cityLevel >= targetCityLevel) {
                        OfflineMsgService.instance.recordMessage(userId, NoticeType.ComebackPush, 0);
                        pushCallback.setPushDay(nextPushDay);
                        isUpdate = true;
                    }
                }
                if (isUpdate) {
                    this.storageManager.update(pushCallback);
                    OfflineMsgPushManager.updateUserRecordPushday(pushCallback.getId(), pushCallback.getPushDay());
                }
            }
            
            int nextPushRewardDay = getNextPushRewardDay(lossDay, tempPushDay);
            if (lossDay >= nextPushRewardDay) {
                nextPushRewardDay = getNextPushRewardDay(lossDay, pushCallback.getPushRewardDay());
                boolean isUpdate = false;
                if(lossDay >= nextPushRewardDay){
                    int targetCityLevel = getNextPushRewardCityLevel(nextPushRewardDay);
                    if (cityLevel >= targetCityLevel) {
                        OfflineMsgService.instance.recordMessage(userId, NoticeType.ComebackRewardPush, 0);
                        pushCallback.setPushRewardDay(nextPushRewardDay);
                        isUpdate = true;
                    }
                }
                if (isUpdate) {
                    this.storageManager.update(pushCallback);
                    OfflineMsgPushManager.updateUserRecordPushday(pushCallback.getId(), pushCallback.getPushRewardDay());
                }
            }
        }
    }
    
    public int getMaxPushDay() {
        int maxDay = 0;
        for (Entry<Integer, Integer> entry:GlobalConf.instance.getComebackPushTimeMap().entrySet()) {
            if (maxDay < entry.getKey()) {
                maxDay = entry.getKey();
            }
        }
        for (Entry<Integer, Integer> entry:GlobalConf.instance.getComebackRewardPushTimeMap().entrySet()) {
            if (maxDay < entry.getKey()) {
                maxDay = entry.getKey();
            }
        }
        return maxDay;
    }
    
    private int getNextPushDay(int lossDay, int pushDay) {
        return pushDay == 0 ? getPushDay(lossDay) : getNextPushDay(pushDay);
    }

    private int getPushDay(int lossDay){
    	int pushDay = 0;
    	for(Entry<Integer, Integer> entry:GlobalConf.instance.getComebackPushTimeMap().entrySet()){
    		int day = entry.getKey();
    		if(lossDay >= day){
    			pushDay = day;
    		}
    	}
    	return pushDay;
    }
    
    private int getNextPushDay(int curPushDay){
    	for(Entry<Integer, Integer> entry:GlobalConf.instance.getComebackPushTimeMap().entrySet()){
    		int day = entry.getKey();
    		if(curPushDay < day){
    			return day;
    		}
    	}
    	//避免360天之后一直推送
    	return Integer.MAX_VALUE;
    }
    
    private int getNextPushRewardDay(int lossDay, int pushDay) {
        return pushDay == 0 ? getPushRewardDay(lossDay) : getNextPushRewardDay(pushDay);
    }
    
    private int getPushRewardDay(int lossDay){
        int pushDay = 0;
        for(Entry<Integer, Integer> entry:GlobalConf.instance.getComebackRewardPushTimeMap().entrySet()){
            int day = entry.getKey();
            if(lossDay >= day){
                pushDay = day;
            }
        }
        return pushDay;
    }
    
    private int getNextPushRewardDay(int curPushDay){
        for(Entry<Integer, Integer> entry:GlobalConf.instance.getComebackRewardPushTimeMap().entrySet()){
            int day = entry.getKey();
            if(curPushDay < day){
                return day;
            }
        }
        return Integer.MAX_VALUE;
    }
    
    private int getNextPushCityLevel(int day){
    	if(GlobalConf.instance.getComebackPushTimeMap().containsKey(day)){
    		return GlobalConf.instance.getComebackPushTimeMap().get(day);
    	}
    	return Integer.MAX_VALUE;
    }
    private int getNextPushRewardCityLevel(int day){
        if(GlobalConf.instance.getComebackRewardPushTimeMap().containsKey(day)){
            return GlobalConf.instance.getComebackRewardPushTimeMap().get(day);
        }
        return Integer.MAX_VALUE;
    }
}
