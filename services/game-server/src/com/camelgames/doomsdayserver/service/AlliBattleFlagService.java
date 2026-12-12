package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleAppointment;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleFlagAlliance;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleFlagUser;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.cross.service.CrossWarDeclareService;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossWarDeclareSimple;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.storage.EntryObject;

public class AlliBattleFlagService {

    public static AlliBattleFlagService instance;

    protected GameStorageManager storageManager;

    public AlliBattleFlagService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    private <T extends EntryObject> void createFlag(T flag) {
        this.storageManager.create(flag);
    }

    public <T extends EntryObject> void updateFlag(T flag) {
        this.storageManager.update(flag);
    }

    public AlliBattleFlagAlliance findAllianceFlag(long warId, long allianceId) {
        List<AlliBattleFlagAlliance> flags = findAlliBattleAlliance(warId);
        for (AlliBattleFlagAlliance flag : flags) {
            if (flag.getAllianceId() == allianceId)
                return flag;
        }
        return null;
    }

    public List<AlliBattleFlagAlliance> findAlliBattleAlliance(long warId) {
        return this.storageManager.query(AlliBattleFlagAlliance.class, warId);
    }

    public AlliBattleFlagUser findUserFlag(long warId, long userId) {
        List<AlliBattleFlagUser> flags = findAlliBattleUser(warId);
        for (AlliBattleFlagUser flag : flags) {
            if (flag.getUserId() == userId)
                return flag;
        }
        return null;
    }

    public List<AlliBattleFlagUser> findAlliBattleUser(long warId) {
        return this.storageManager.query(AlliBattleFlagUser.class, warId);
    }

    public void createUserFlag(long currentJoinWarId, long userId, long allianceId) {
        AlliBattleFlagUser flag = this.findUserFlag(currentJoinWarId, userId);
        if (flag == null) {
            flag = new AlliBattleFlagUser();
            flag.setWarId(currentJoinWarId);
            flag.setUserId(userId);
            flag.setAllianceId(allianceId);

            this.createFlag(flag);
            LoggerService.debug("alli battle flag , warId:{} allianceId:{} user:{}", currentJoinWarId, allianceId, userId);
        }
    }

    public void createUserFlag(CrossUserArmy army) {
        if (army != null && army.getCurrentJoinWarId() > 0) {
            AlliBattleFlagUser flag = this.findUserFlag(army.getCurrentJoinWarId(), army.getUserId());
            if (flag == null) {
                flag = new AlliBattleFlagUser();
                flag.setWarId(army.getCurrentJoinWarId());
                flag.setUserId(army.getUserId());
                flag.setAllianceId(army.getAllianceId());

                this.createFlag(flag);
                LoggerService.debug("alli battle flag , warId:{} allianceId:{} user:{}", army.getCurrentJoinWarId(), army.getAllianceId(), army.getUserId());
            }
        }
    }

    public void joinAlliance(long userId, long allianceId) {
        List<ViewCrossWarDeclareSimple> wars = CrossWarDeclareService.instance.createWar(allianceId);
        for (ViewCrossWarDeclareSimple war : wars) {
            CommonResponse.addUpdateView(userId, war);
        }
    }

    public void leaveAlliance(long userId, long allianceId) {
        List<AlliBattle> declares = AlliBattleDataManager.instance.findUnfinishedWar(allianceId);
        for (AlliBattle declare : declares) {
            CommonResponse.addDeleteView(userId, ViewCrossWarDeclareSimple.class, declare.getId());
        }
    }

    public void createAllianceFlag(AlliBattle war) {
        if (war.getStatus() == CrossWarStatus.waiting || war.getStatus() == CrossWarStatus.fight) {

            if (war.getAttackServerId() == ConstantConfig.server_id) {
                AlliBattleFlagAlliance flag = this.findAllianceFlag(war.getId(), war.getAttackAllianceId());
                if (flag == null) {
                    flag = new AlliBattleFlagAlliance();
                    flag.setWarId(war.getId());
                    flag.setAllianceId(war.getAttackAllianceId());
                    flag.setDeclareTime(war.getDeclareTime());

                    this.createFlag(flag);
                    LoggerService.debug("alli battle flag , warId:{} allianceId:{}", flag.getWarId(), flag.getAllianceId());
                }
            }

            if (war.getDefendServerId() == ConstantConfig.server_id) {
                AlliBattleFlagAlliance flag = this.findAllianceFlag(war.getId(), war.getDefendAllianceId());
                if (flag == null) {
                    flag = new AlliBattleFlagAlliance();
                    flag.setWarId(war.getId());
                    flag.setAllianceId(war.getDefendAllianceId());
                    flag.setDeclareTime(war.getDeclareTime());

                    this.createFlag(flag);
                    LoggerService.debug("alli battle flag , warId:{} allianceId:{}", flag.getWarId(), flag.getAllianceId());
                }
            }
        }
    }

    public List<AlliBattleFlagUser> unSettle() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AlliBattleFlagUser.EntryTableName + " where settle=0", AlliBattleFlagUser.class, new Object[] {});
    }

    public List<AlliBattleFlagAlliance> unDeclare() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AlliBattleFlagAlliance.EntryTableName + " where declare_mail=0", AlliBattleFlagAlliance.class,
                new Object[] {});
    }

    public List<AlliBattleFlagAlliance> unReminder() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AlliBattleFlagAlliance.EntryTableName + " where reminder_mail=0", AlliBattleFlagAlliance.class,
                new Object[] {});
    }
    /**
     * 没有进行20分钟提前推送的联盟标记
     * @return
     */
    public List<AlliBattleFlagAlliance> unReminder20() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AlliBattleFlagAlliance.EntryTableName + " where reminder20 = 0", AlliBattleFlagAlliance.class,
                new Object[] {});
    }

    public List<AlliBattleFlagUser> unProtect() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AlliBattleFlagUser.EntryTableName + " where protect=0", AlliBattleFlagUser.class,
                new Object[] {});
    }

    public List<Long> findAppointmentWars() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select distinct war_id from " + AlliBattleAppointment.EntryTableName, Long.class);
    }

}
