package com.camelgames.doomsdayserver.raid;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidFlagUser;

public class AllianceRaidFlagService {

    public static AllianceRaidFlagService instance;

    protected GameStorageManager storageManager;

    public AllianceRaidFlagService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void update(AllianceRaidFlagUser flag) {
        this.storageManager.update(flag);
    }

    public List<AllianceRaidFlagUser> findFlags(long raidId) {
        return this.storageManager.query(AllianceRaidFlagUser.class, raidId);
    }

    public Map<Long, AllianceRaidFlagUser> getFlagMap(long raidId) {
        List<AllianceRaidFlagUser> list = findFlags(raidId);
        Map<Long, AllianceRaidFlagUser> map = new HashMap<Long, AllianceRaidFlagUser>();
        for (AllianceRaidFlagUser user : list) {
            map.put(user.getUserId(), user);
        }
        return map;
    }

    public AllianceRaidFlagUser findUserFlag(long raidId, long userId) {
        List<AllianceRaidFlagUser> list = this.findFlags(raidId);
        for (AllianceRaidFlagUser flag : list) {
            if (flag.getUserId() == userId)
                return flag;
        }
        return null;
    }

    public void createUserFlag(AllianceRaidArmy army) {
        AllianceRaidFlagUser flag = this.findUserFlag(army.getWarId(), army.getUserId());
        if (flag == null) {
            flag = new AllianceRaidFlagUser();
            flag.setWarId(army.getWarId());
            flag.setUserId(army.getUserId());
            flag.setAllianceId(army.getAllianceId());
            flag.setProtect(false);
            flag.setSettle(false);
            this.storageManager.create(flag);
        }
    }

    public AllianceRaidFlagUser createUserFlag(long raidId, long userId, long allianceId) {
        AllianceRaidFlagUser flag = new AllianceRaidFlagUser();
        flag.setWarId(raidId);
        flag.setUserId(userId);
        flag.setAllianceId(allianceId);
        flag.setProtect(false);
        flag.setSettle(false);
        this.storageManager.create(flag);
        return flag;
    }

    public List<AllianceRaidFlagUser> unProtect() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AllianceRaidFlagUser.EntryTableName + " where protect=0;", AllianceRaidFlagUser.class,
                new Object[] {});
    }

    public List<AllianceRaidFlagUser> unSettle() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AllianceRaidFlagUser.EntryTableName + " where settle=0", AllianceRaidFlagUser.class,
                new Object[] {});
    }

    public int calcKillSoliderScore(long warId, long userId) {
        AllianceRaidFlagUser flag = this.findUserFlag(warId, userId);
        return flag == null ? 0 : AlliBattleScoreManager.calcKillScore(flag.getKillMap());
    }
    
}
