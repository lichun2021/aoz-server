package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPrayerDonateLog;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.storage.DBSelector;

public class UserPrayerDonateLogService {

    public static UserPrayerDonateLogService instance;

    protected GameStorageManager storageManager;

    public UserPrayerDonateLogService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserPrayerDonateLog UserSkillDonateLog) {
        this.storageManager.create(UserSkillDonateLog);
    }

    public void delete(UserPrayerDonateLog UserSkillDonateLog) {
        this.storageManager.delete(UserSkillDonateLog);
    }

    public void update(UserPrayerDonateLog UserSkillDonateLog) {
        this.storageManager.update(UserSkillDonateLog);
    }

    public UserPrayerDonateLog findByUserId(long userId) {
        return this.storageManager.get(UserPrayerDonateLog.class, userId, new DBSelector(UserInfo.class, userId));
    }

    public List<UserPrayerDonateLog> findByAllianceId(long allianceId) {
        return this.storageManager.query(UserPrayerDonateLog.class, allianceId);
    }

    public void processLogin(UserInfo user) {
        UserPrayerDonateLog log = this.findByUserId(user.getId());
        if (log != null) {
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

    public AllianceDonateUnit queryAllianceDonateUnit(long allianceId) {
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
        AllianceDonateUnit unit = new AllianceDonateUnit(allianceId);
        for (long userId : members) {
            UserPrayerDonateLog log = this.findByUserId(userId);
            int donate = log != null && log.getAllianceId() == allianceId ? log.getScore() : 0;
            unit.update(userId, donate, userId);
        }
        return unit;
    }

    public void joinAlliance(long allianceId, long userId) {
        if (!AllianceBuildingService.instance.isOpenHieron(allianceId)) {
            return;
        }
        UserPrayerDonateLog log = this.findByUserId(userId);
        if (log != null) {
            log.clear(allianceId);
            this.update(log);
        }
    }

    public void leaveAlliance(long allianceId, long userId) {
        if (!AllianceBuildingService.instance.isOpenHieron(allianceId)) {
            return;
        }
        UserPrayerDonateLog log = this.findByUserId(userId);
        if (log != null) {
            log.clear(AllianceInfo.NO_ALLIANCE);
            this.update(log);
        }
    }

    public void dismissAlliance(long allianceId) {
        if (!AllianceBuildingService.instance.isOpenHieron(allianceId)) {
            return;
        }
        List<UserPrayerDonateLog> logs = this.findByAllianceId(allianceId);
        for (UserPrayerDonateLog log : logs) {
            log.clear(AllianceInfo.NO_ALLIANCE);
            this.update(log);
        }
    }

    public void donate(long allianceId, long userId, int prayer) {
        UserPrayerDonateLog log = this.findByUserId(userId);
        if (log == null) {
            log = new UserPrayerDonateLog();
            log.setAllianceId(allianceId);
            log.setUserId(userId);
            this.create(log);
        } else if (log.getAllianceId() != allianceId) {
            log.setAllianceId(allianceId);
        }
        log.donate(prayer, GlobalConf.instance.getPrayerCardDonateRewardRatio() * prayer);
        this.update(log);
    }

}
