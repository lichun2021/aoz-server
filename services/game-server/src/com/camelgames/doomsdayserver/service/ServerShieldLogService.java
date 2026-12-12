package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.ServerShieldLog;
import com.camelgames.doomsdayserver.bean.StartupShieldConfig;
import com.camelgames.doomsdayserver.bean.UserBindChannel;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class ServerShieldLogService {

    public static ServerShieldLogService instance;

    protected GameStorageManager storageManager;
    private long shieldVersion = 0;
    private long shieldTime = 0;
    private int shieldAll = 0;
    private String shieldChannel = "";
    private String shieldCountry = "";
    private String shieldBindChannel = "";
    private String shieldClientVersion = "";
    private int activeDay = 7;

    public ServerShieldLogService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createLog(ServerShieldLog log) {
        this.storageManager.create(log);
    }

    public void updateLog(ServerShieldLog log) {
        this.storageManager.update(log);
    }

    public ServerShieldLog findLog(long id) {
        return this.storageManager.get(ServerShieldLog.class, id);
    }

    public List<ServerShieldLog> findLogs(long shieldVersion) {
        return this.storageManager.query(ServerShieldLog.class, shieldVersion);
    }

    public void onBootstrap() {
        loadFromDb();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {

            @Override
            public void exec() {
                loadFromDb();
                checkShieldUser();
                checkShieldFlag();
            }

            @Override
            public String getId() {
                return "ServerShieldManager";
            }

        }, Time.Minute, Time.Second * 10);
    }

    public void loadFromDb() {
        List<Map> resultItems = GameStorageManager.getInstance().getActivityDBTool().getList("select * from server_shield where server_id=" + ConstantConfig.server_id, new Object[] {});
        for (Map row : resultItems) {
            this.shieldVersion = ((Number) row.get("shield_version")).longValue();
            this.shieldTime = ((Number) row.get("shield_time")).longValue();
            this.shieldAll = ((Number) row.get("shield_all")).intValue();
            this.shieldChannel = (String) row.get("shield_channel");
            this.shieldCountry = (String) row.get("shield_country");
            this.shieldBindChannel = (String) row.get("shield_bind_channel");
            this.shieldClientVersion = (String) row.get("shield_client_version");
            this.activeDay = ((Number) row.get("active_day")).intValue();
        }
    }

    public void checkShieldUser() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        if (this.shieldVersion == 0 && this.shieldTime == 0) {
            return;
        }
        // 判断shield_version, 找到当前需要开罩的所有玩家
        int shieldUsers = this.storageManager.getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + ServerShieldLog.EntryTableName + " where shield_version=" + this.shieldVersion);
        if (shieldUsers > 0) {
            return;
        }
        int activeTime = (int) (Time.nowInt() - this.activeDay * Time.Day / 1000);
        Set<Long> userIds = Sets.newHashSet();
        if (this.shieldAll > 0) {
            List<Long> temp = this.storageManager.getDbTool().getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where last_sync_time>" + activeTime, Long.class);
            userIds.addAll(temp);
        }
        if (!Strings.isNullOrEmpty(this.shieldChannel)) {
            List<Long> temp = this.storageManager.getDbTool().getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where last_sync_time>" + activeTime
                    + " and login_channel in (" + parseForSqlIn(this.shieldChannel) + ")", Long.class);
            userIds.addAll(temp);
        }
        if (!Strings.isNullOrEmpty(this.shieldCountry)) {
            List<Long> temp = this.storageManager.getDbTool().getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where last_sync_time>" + activeTime
                            + " and (country_code in (" + parseForSqlIn(this.shieldCountry) + ") or ip_country in (" + parseForSqlIn(this.shieldCountry)
                            + ") or register_ip_country in (" + parseForSqlIn(this.shieldCountry) + "))", Long.class);
            userIds.addAll(temp);
        }
        if (!Strings.isNullOrEmpty(this.shieldBindChannel)) {
            List<Long> temp = this.storageManager.getDbTool().getJdbcTemplate().queryForList("select u.id from " + UserInfo.EntryTableName + " u, " + UserBindChannel.EntryTableName
                    + " c where c.channel in (" + parseForSqlIn(this.shieldBindChannel) + ") and u.id=c.user_id and u.last_sync_time>" + activeTime, Long.class);
            userIds.addAll(temp);
        }
        if (!Strings.isNullOrEmpty(this.shieldClientVersion)) {
            List<Long> temp = this.storageManager.getDbTool().getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where last_sync_time>" + activeTime
                    + " and client_version in (" + parseForSqlIn(this.shieldClientVersion) + ")", Long.class);
            userIds.addAll(temp);
        }
        userIds.add(1l); // 必须
        for (long userId : userIds) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            ServerShieldLog log = new ServerShieldLog();
            log.setShieldVersion(this.shieldVersion);
            log.setUserId(userId);
            log.setShielded(userId == 1l);
            log.setShieldTime(this.shieldTime);
            this.createLog(log);
        }
    }

    private String parseForSqlIn(String str) {
        StringBuilder sb = new StringBuilder();
        sb.append("'");
        sb.append(str.replaceAll(",", "','").replaceAll(" ", ""));
        sb.append("'");
        return sb.toString();
    }

    public void checkShieldFlag() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        // 判断shielded, 给玩家开罩子
        List<Long> logIds = this.storageManager.getDbTool().getJdbcTemplate().queryForList("select id from server_shield_log where shielded=0 and user_id>1 limit 100", Long.class);
        for (long logId : logIds) {
            ServerShieldLog log = this.findLog(logId);
            CityBuff shieldBuff = CityBuffService.instance.findBuff(log.getUserId(), GlobalType.itemProtect);
            if (shieldBuff == null) {
                shieldBuff = CityBuffService.instance.createBuff(log.getUserId(), GlobalType.itemProtect.id(), 0, Time.nowLong() + log.getShieldTime());
            } else {
                shieldBuff.setExpireTime(shieldBuff.getExpireTime() + log.getShieldTime());
                CityBuffService.instance.update(shieldBuff);
            }
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(log.getUserId(), GlobalType.itemProtect.id(), shieldBuff.getExpireTime()));

            UserInfo user = AccountService.instance.getUserInfo(log.getUserId());
            CityService.instance.refreshUserEffects(user);
            MapNodeManager.getInstance().syncCityNodeView(user);

            log.setShielded(true);
            this.updateLog(log);
        }
    }

    public long getStartupShieldDuration() {
        JdbcDBTool dbTool = this.storageManager.getDbTool();
        List<StartupShieldConfig> configs = dbTool.getList("select * from " + StartupShieldConfig.EntryTableName + " order by id desc limit 1", new Object[] {},
                StartupShieldConfig.class);
        if (configs == null || configs.size() == 0) {
            return 0;
        }
        StartupShieldConfig config = configs.get(0);
        if (!config.isValid()) {
            return 0;
        }

        long now = Time.nowLong();
        long duration = 0;
        if (Math.abs(now - config.getCreateTime()) < Time.Day) { //内部保护措施，防止意外
            duration = config.getDuration();
            long maxDuration = (3 * Time.Day);
            if (duration > maxDuration) {
                LoggerService.error("startup shield exceed max duration! duration={} max={}", duration, maxDuration);
                duration = maxDuration;
            }
            config.setStartTime(now);
            LoggerService.debug("server startup shield enable, duration={}", duration);
        }
        config.setValid(false);
        dbTool.update(config);
        return duration;
    }
}
