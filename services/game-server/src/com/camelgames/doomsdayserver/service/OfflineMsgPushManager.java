package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarResult;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPushCallback;
import com.camelgames.doomsdayserver.bean.UserPushCallbackLog;
import com.camelgames.doomsdayserver.configs.ComebackGameRewardConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.RamCache;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class OfflineMsgPushManager {

    private static RamCache cache = new RamCache("OfflineMsgPushManager");

    public static Map<Long,UserRecord> userRecordMap = Maps.newConcurrentMap();
    
    public final static int MIN_CALL_BACK_LEVEL = 2;

    public static class UserRecord {
        long userId;
        int lastSyncTime;
        int cityLevel;
        int pushDay;

        public UserRecord(long userId, int lastSyncTime, int cityLevel) {
            this.userId = userId;
            this.lastSyncTime = lastSyncTime;
            this.cityLevel = cityLevel;
        }
    }

    private static void init() {
        long t = System.currentTimeMillis();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Map> resultMap = dbTool.getList(
                "select u.id as id, u.last_sync_time as last_sync_time, b.level as citylevel  from user_info u, user_building b where u.id=b.user_id and b.gid=? and b.level>=? ",
                new Object[] { GlobalType.cityMajorCity.id(), MIN_CALL_BACK_LEVEL });
        int maxDay = 10 + SystemPushNotificationService.instance.getMaxPushDay();
        for (Map row : resultMap) {
            long userId = ((Number) row.get("id")).longValue();
            int last_sync_time = ((Number) row.get("last_sync_time")).intValue();
            int cityLevel = ((Number) row.get("citylevel")).intValue();
            int lossDay = Math.abs((Time.nowInt() - last_sync_time) / (3600 * 24));
            if (lossDay <= maxDay) {
                userRecordMap.put(userId, new UserRecord(userId, last_sync_time, cityLevel));
            }
        }
        LoggerService.debug("OfflineMsgPushManager maxLossDay="+maxDay+" userRecordMap.size="+userRecordMap.size());
        LoggerService.debug("finish init OfflineMsgPushManager.userRecordMap, used {} ms.", System.currentTimeMillis() - t);
    }

    public static void onBootstrap() {
        //非关键业务数据，改成启动完成以后再通过event获取,加快启动速度
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                init();
            }
        });
    }

    public static boolean updateUserRecord(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user != null) {
            int cityLevel = user.getCityLevel();
            if (cityLevel < MIN_CALL_BACK_LEVEL) {
                return false;
            }
            UserRecord r = userRecordMap.get(userId);
            if (r == null) {
                userRecordMap.put(userId, new UserRecord(userId, Time.nowInt(), user.getCityLevel()));
            } else {
                r.lastSyncTime = Time.nowInt();
                r.cityLevel = user.getCityLevel();
            }
        }
        return true;
    }

    public static boolean updateUserRecordGm(long userId,int time) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user != null) {
            int cityLevel = user.getCityLevel();
            if (cityLevel < MIN_CALL_BACK_LEVEL) {
                return false;
            }
            UserRecord r = userRecordMap.get(userId);
            if (r == null) {
                userRecordMap.put(userId, new UserRecord(userId, time, user.getCityLevel()));
            } else {
                r.lastSyncTime = time;
                r.cityLevel = user.getCityLevel();
            }
        }
        return true;
    }
    
    public static void updateUserRecordPushday(long userId, int pushDay) {
        UserRecord r = userRecordMap.get(userId);
        if (r != null) {
            r.pushDay = pushDay;
        }
    }
    public static void processLogin(UserInfo user){
        if (updateUserRecord(user.getId())) {
            UserPushCallback callback = SystemPushNotificationService.instance.getUserPushCallback(user.getId());
            if (callback != null && callback.getPushDay() > 0) {
                callback.setPushDay(0);
                updateUserRecordPushday(user.getId(), 0);
                SystemPushNotificationService.instance.update(callback);
            }
        }
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        ComebackGameRewardConf conf = ConfigManager.getInstance().getComebackGameRewardConfMap().get(cityLevel);
        if(conf != null){
            if((Time.nowInt() - user.getLastSyncTime()) >= conf.getLeaveGameTime()*Time.DailyTime){
                UserPushCallback pushCallback = SystemPushNotificationService.instance.getOrCreateUserPushCallback(user.getId());
                if(pushCallback.getComebackState() != 1){
                    pushCallback.setComebackState(1);
                    pushCallback.setComebackCityLevel(cityLevel);
                    SystemPushNotificationService.instance.update(pushCallback);
                    UserPushCallbackLog log = new UserPushCallbackLog();
                    log.setUserId(user.getId());
                    int lossDay = Math.abs((Time.nowInt() - user.getLastSyncTime()) / (3600 * 24));
                    log.setLossDay(lossDay);
                    log.setCityLevel(cityLevel);
                    log.setRewardState(1);
                    log.setCreateTime(Time.nowInt());
                    SystemPushNotificationService.instance.create(log);
                }
            }
        }
        
    }
    public static void checkWar() {
        checkAlliBattle15Min();
        checkCrossKingdomWarDeclare();
        checkCrossKingdomWarWin();
    }

    private static void checkAlliBattle15Min() {
        long now = Time.nowLong();
        for (AlliBattle war : AlliBattleDataManager.instance.getAlliBattleMap().values()) {
            if (war.getDeclareTime() - 20 * Time.Minute <= now && now <= war.getDeclareTime() - 15 * Time.Minute) {
                String key = "n1_" + war.getId();
                Object obj = cache.get(key);
                if (obj == null) {
                    long allianceId = AllianceInfo.NO_ALLIANCE;
                    if (war.getAttackServerId() == ConstantConfig.server_id) {
                        allianceId = war.getAttackAllianceId();
                    } else if (war.getDefendServerId() == ConstantConfig.server_id) {
                        allianceId = war.getDefendAllianceId();
                    }
                    WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                    if (wa != null) {
                        Set<Long> users = AllianceService.instance.getAllianceMemberIdList(allianceId);
                        for (long userId : users) {
                            OfflineMsgService.instance.recordMessage(userId, NoticeType.AlliBattleReminder15, ConstantConfig.server_id, wa.getShortName());
                        }
                    }
                    cache.set(key, true);
                }
            }
        }
    }

    private static void checkCrossKingdomWarDeclare() {
        long now = Time.nowLong();
        for (CrossKingdomWar war : CrossKingdomWarDataManager.instance.getWarMap().values()) {
            if (war.getStartTime() - GlobalConf.instance.getKingdomCrossWarPreviewTime() + 5 * Time.Minute <= now && now <= war.getStartTime() - GlobalConf.instance.getKingdomCrossWarPreviewTime()
                    + 10 * Time.Minute) {
                String key = "n2_" + war.getId();
                Object obj = cache.get(key);
                if (obj == null) {
                    List<Long> alliances = Lists.newArrayList();
                    int serverId = 0;
                    if (ConstantConfig.server_id == war.getAttackServerId()) {
                        alliances = war.getAttackAlliance();
                        serverId = war.getDefendServerId();
                    } else if (ConstantConfig.server_id == war.getDefendServerId()) {
                        alliances = war.getDefendAlliance();
                        serverId = war.getAttackServerId();
                    }
                    for (long allianceId : alliances) {
                        Set<Long> users = AllianceService.instance.getAllianceMemberIdList(allianceId);
                        for (long userId : users) {
                            OfflineMsgService.instance.recordMessage(userId, NoticeType.CKWarDeclare, serverId, null);
                        }
                    }
                    cache.set(key, true);
                }
            }
        }
    }

    private static void checkCrossKingdomWarWin() {
        long now = Time.nowLong();
        for (CrossKingdomWar war : CrossKingdomWarDataManager.instance.getWarMap().values()) {
            if (war.getResult() == CrossKingdomWarResult.Waitting)
                continue;
            if (war.getFinishTime() <= now && now <= war.getFinishTime() + Time.Minute * 5) {
                List<Long> allianceIds = Lists.newArrayList();
                int serverId = 0;
                if (war.getResult() == CrossKingdomWarResult.AtkWin && ConstantConfig.server_id == war.getAttackServerId()) {
                    allianceIds = war.getAttackAlliance();
                    serverId = war.getDefendServerId();
                } else if (war.getResult() == CrossKingdomWarResult.DefWin && ConstantConfig.server_id == war.getDefendServerId()) {
                    allianceIds = war.getAttackAlliance();
                    serverId = war.getAttackServerId();
                }
                String key = "n3_" + war.getId();
                Object obj = cache.get(key);
                if (obj == null) {
                    for (long allianceId : allianceIds) {
                        Set<Long> users = AllianceService.instance.getAllianceMemberIdList(allianceId);
                        for (long userId : users) {
                            OfflineMsgService.instance.recordMessage(userId, NoticeType.CKWarWin, serverId, null);
                        }
                    }
                    cache.set(key, true);
                }
            }
        }
    }

}
