package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceDonateLog;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserDonateLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.tools.Time;

public class UserDonateLogService {

    public static UserDonateLogService instance;

    protected GameStorageManager storageManager;

    public UserDonateLogService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserDonateLog userDonateLog) {
        this.storageManager.create(userDonateLog);
    }

    public void delete(UserDonateLog userDonateLog) {
        this.storageManager.delete(userDonateLog);
    }

    public void update(UserDonateLog userDonateLog) {
        this.storageManager.update(userDonateLog);
    }

    public UserDonateLog findByUserId(long userId) {
        return this.storageManager.getCross(UserDonateLog.class, userId);
    }

    public List<UserDonateLog> findByAllianceId(long allianceId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool()
                .queryList("select * from " + UserDonateLog.EntryTableName + " where alliance_id=" + allianceId, UserDonateLog.class, new Object[] {});
    }

    public void processLogin(UserInfo user) {
        UserDonateLog log = this.findByUserId(user.getId());
        if (log == null) {
            int historyDonate = queryFromDb(user.getAllianceId(), user.getId(), RankInfoType.AllianceDonateHistory);
            int weekDonate = queryFromDb(user.getAllianceId(), user.getId(), RankInfoType.AllianceDonateWeek);
            int dailyDonate = queryFromDb(user.getAllianceId(), user.getId(), RankInfoType.AllianceDonateDaily);

            long now = Time.nowLong();

            log = new UserDonateLog();
            log.setUserId(user.getId());
            log.setAllianceId(user.getAllianceId());

            log.setHistoryDonate(historyDonate);
            log.setWeekDonate(weekDonate);
            log.setWeekDonateTime(now);
            log.setDailyDonate(dailyDonate);
            log.setDailyDonateTime(now);

            this.create(log);
        } else {
            if (user.getAllianceId() == AllianceInfo.NO_ALLIANCE) {
                log.clear(AllianceInfo.NO_ALLIANCE);
                this.update(log);
            } else {
                if (user.getAllianceId() != log.getAllianceId()) {
                    log.clear(AllianceInfo.NO_ALLIANCE);
                    this.update(log);
                }
            }
        }
    }

    public int queryFromDb(long allianceId, long userId, RankInfoType rankInfoType) {
        String sql = "";

        long now = Time.nowLong();
        if (rankInfoType == RankInfoType.AllianceDonateDaily) {
            long dailyStartTime = Time.startOfDay(now);
            long dailyEndTime = Time.startOfDay(now + Time.Day);
            sql = "select sum(score) from " + AllianceDonateLog.EntryTableName + " where alliance_id=" + allianceId + " and user_id=" + userId + " and donate_time>=" + dailyStartTime
                    + " and donate_time<=" + dailyEndTime;
        } else if (rankInfoType == RankInfoType.AllianceDonateWeek) {
            long weekStartTime = Time.startOfWeek(now);
            long weekEndTime = Time.startOfWeek(now + 7 * Time.Day);
            sql = "select sum(score) from " + AllianceDonateLog.EntryTableName + " where alliance_id=" + allianceId + " and user_id=" + userId + " and donate_time>=" + weekStartTime
                    + " and donate_time<=" + weekEndTime;
        } else if (rankInfoType == RankInfoType.AllianceDonateHistory) {
            sql = "select sum(score) from " + AllianceDonateLog.EntryTableName + " where alliance_id=" + allianceId + " and user_id=" + userId;
        }

        return sql.trim().isEmpty() ? 0 : this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt(sql);
    }

    public AllianceDonateUnit queryAllianceDonateUnit(long allianceId, RankInfoType rankInfoType) {
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
        AllianceDonateUnit unit = new AllianceDonateUnit(allianceId);
        for (long userId : members) {
            UserDonateLog log = this.findByUserId(userId);
            int donate = log != null && log.getAllianceId() == allianceId ? log.getDonate(rankInfoType) : this.queryFromDb(allianceId, userId, rankInfoType);
            unit.update(userId, donate, userId);
        }
        return unit;
    }

    public void joinAlliance(long allianceId, long userId) {
        UserDonateLog log = this.findByUserId(userId);
        if (log != null) {
            log.clear(allianceId);
            this.update(log);
        }
    }

    public void leaveAlliance(long allianceId, long userId) {
        UserDonateLog log = this.findByUserId(userId);
        if (log != null) {
            log.clear(AllianceInfo.NO_ALLIANCE);
            this.update(log);
        }
    }

    public void dismissAlliance(long allianceId) {
        List<UserDonateLog> logs = this.findByAllianceId(allianceId);
        for (UserDonateLog log : logs) {
            log.clear(AllianceInfo.NO_ALLIANCE);
            this.update(log);
        }
    }

    public void donate(long userId, int score) {
        UserDonateLog log = this.findByUserId(userId);
        log.donate(score);
        this.update(log);
    }

}
