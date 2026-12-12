package com.camelgames.doomsdayserver.raid;

import java.util.List;
import java.util.Set;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetBattleFieldWarId;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossWarDeclareSimple;
import com.camelgames.doomsdayserver.raid.battlelogic.BattleFieldWorldLoarder;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidMailManager;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidRankManager;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidUserManager;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveReminderEvent;
import com.camelgames.doomsdayserver.raid.schedule.FinishAllianceRaidHealEvent;
import com.camelgames.doomsdayserver.raid.schedule.NpcPathsMakeEvent;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.LoadAlliRaidDataEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AllianceRaidService {

    public static AllianceRaidService instance;

    protected GameStorageManager storageManager;

    public AllianceRaidService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AllianceRaid raid) {
        this.storageManager.create(raid);
    }

    public void update(AllianceRaid raid) {
        this.storageManager.update(raid);
    }

    public void delete(AllianceRaid raid) {
        this.storageManager.delete(raid);
    }

    public List<AllianceRaid> findByAllianceId(long allianceId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AllianceRaid.EntryTableName + " where alliance_id=? and status in (?,?) order by start_time;",
                AllianceRaid.class, new Object[] { allianceId, AllianceRaidStatus.waiting.id(), AllianceRaidStatus.fight.id() });
    }

    public AllianceRaid getRaidById(long id) {
        return storageManager.get(AllianceRaid.class, id);
    }

    public void onBootstrap() {
        if (AllianceRaidService.isServerOpenRaid()) {
            new NpcPathsMakeEvent(0).exec();
            BattleFieldWorldLoarder.instance.load();
            this.loadRanks();
            this.loadHealEvent();
            AllianceRaidUserManager.instance.loadJoinRaids();
            this.loadStartReminderEvent();

            ScheduleEventManager.instance.submitWithFixedDelay(new LoadAlliRaidDataEvent(), 2 * Time.Minute, 2 * Time.Minute);
        }
    }

    private void loadStartReminderEvent() {
        List<AllianceRaid> list = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AllianceRaid.EntryTableName + " where status in (?,?);", AllianceRaid.class,
                new Object[] { AllianceRaidStatus.waiting.id(), AllianceRaidStatus.fight.id() });
        for (AllianceRaid raid : list) {
            if (Time.nowLong() <= raid.getStartTime() - 5 * Time.Minute)
                ScheduleEventManager.instance.submit(new AlliPveReminderEvent(raid.getId(), raid.getStartTime()));
        }
    }

    public void processLogin(UserInfo user) {
        if (AllianceRaidService.isServerOpenRaid()) {
            this.refreshAllianceRaid(user.getAllianceId());

            if (this.isOpenAlliRaid()) {
                UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
                if (ext != null && !ext.isSendAlliRaidStartMail()) {
                    AllianceRaidMailManager.sendAlliRaidStartMail(user.getId());

                    ext.setSendAlliRaidStartMail(true);
                    AccountExtService.instance.update(ext);
                }
            }
        }
    }

    public void refreshAllianceRaid(long allianceId) {
        if (AllianceRaidService.isServerOpenRaid()) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
            if (alliance == null)
                return;

            if (!Time.isSameWeek(Time.nowLong(), alliance.getRaidLastOpenTime())) {
                alliance.setRaidLastOpenTime(0);
                alliance.setRaidLastFinishTime(0);
                alliance.setRaidTimes(0);
                AllianceService.instance.update(alliance);
            }
        }
    }

    public int getLastPassRaidId(long allianceId) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        return alliance == null ? 0 : alliance.getLastPassRaidId();
    }

    public AllianceRaid getCurrentRaid(long allianceId) {
        List<AllianceRaid> raids = this.findByAllianceId(allianceId);
        for (AllianceRaid raid : raids) {
            if (raid.getStatus() == AllianceRaidStatus.waiting || raid.getStatus() == AllianceRaidStatus.fight)
                return raid;
        }
        return null;
    }

    public int getWeekRaidLeftTimes(long allianceId) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        return alliance == null ? GlobalConf.instance.getAlliRaidTimesPerWeek() : GlobalConf.instance.getAlliRaidTimesPerWeek() - alliance.getRaidTimes();
    }

    public int isAllianceRaidOpen(long allianceId) {
        return this.findByAllianceId(allianceId).size() == 0 ? 0 : 1;
    }

    public void syncRaid(AllianceRaid raid) {
        int raidOpen = AllianceRaidService.instance.isAllianceRaidOpen(raid.getAllianceId());

        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(raid.getAllianceId());
        for (long uid : members) {
            CommonResponse.getUpdate(uid).add(this.createCrossWarDeclareSimple(raid));
        }
        LoggerService.debug("sync raid_id:{} raid open:{}  to user:{}", raid.getId(), raidOpen, JSON.toJSONString(members));
    }

    public void finishRaid(AllianceRaid raid) {
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(raid.getAllianceId());
        for (long userId : members) {
            CommonResponse.addDeleteView(userId, ViewCrossWarDeclareSimple.class, raid.getId());
            CommonResponse.getUpdate(userId).lastPassRaidId = AllianceRaidService.instance.getLastPassRaidId(raid.getAllianceId());
            CommonResponse.getUpdate(userId).raidLeftCount = AllianceRaidService.instance.getWeekRaidLeftTimes(raid.getAllianceId());
        }
        LoggerService.debug("sync raid_id delete" + raid.getId() + " to user " + JSON.toJSONString(members));
    }

    public void loadRanks() {
        List<AllianceRaid> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AllianceRaid.EntryTableName + " where win=1", AllianceRaid.class,
                new Object[] {});
        for (AllianceRaid row : resultMap) {
            AllianceRaidRankManager.instance.record(row);
        }
    }

    public void loadHealEvent() {
        List<AllianceRaidArmy> list = this.storageManager.getMysqlStorageProvider().getDbTool().findAll(AllianceRaidArmy.class);
        for (AllianceRaidArmy army : list) {
            if (army.getFinishTime() > 0 && army.getTreatmentSoldier().size() > 0) {
                ScheduleEventManager.instance.submit(new FinishAllianceRaidHealEvent(army.getWarId(), army.getUserId(), army.getFinishTime()));
            }
        }
    }

    public ViewCrossWarDeclareSimple createCrossWarDeclareSimple(AllianceRaid raid) {
        ViewCrossWarDeclareSimple view = new ViewCrossWarDeclareSimple();
        view.declareId = raid.getId();
        view.warType = AlliBattleSyncType.raid.id();
        view.group = raid.getGroupId();
        view.inBattle = Time.nowLong() >= raid.getStartTime() && raid.getStatus() == AllianceRaidStatus.fight;
        view.timeLeft = Math.max(0, (int) ((raid.getStartTime() - Time.nowLong()) / 1000));
        return view;
    }

    public List<ViewCrossWarDeclareSimple> createRaid(long allianceId) {
        List<ViewCrossWarDeclareSimple> ret = Lists.newArrayList();
        try {
            List<AllianceRaid> list = findByAllianceId(allianceId);
            for (AllianceRaid raid : list) {
                ret.add(this.createCrossWarDeclareSimple(raid));
            }
        } catch (Exception exp) {
            LoggerService.error("create_alliance_raid error" + exp.getMessage());
        }
        return ret;
    }

    public void joinAlliance(long userId, long allianceId) {
        if (AllianceRaidService.isServerOpenRaid()) {
            List<ViewCrossWarDeclareSimple> list = createRaid(allianceId);
            for (ViewCrossWarDeclareSimple l : list) {
                CommonResponse.addUpdateView(userId, l);
            }

            CommonResponse.getUpdate(userId).alliRaidOpen = AllianceRaidService.instance.isOpenAlliRaid() ? 1 : 0;
            CommonResponse.getUpdate(userId).inAlliRaid = AllianceRaidUserManager.instance.isJoinRaid(userId) ? 1 : 0;
            CommonResponse.getUpdate(userId).lastPassRaidId = AllianceRaidService.instance.getLastPassRaidId(allianceId);
            CommonResponse.getUpdate(userId).raidLeftCount = AllianceRaidService.instance.getWeekRaidLeftTimes(allianceId);
        }
    }

    public void leaveAlliance(long userId, long allianceId) {
        if (AllianceRaidService.isServerOpenRaid()) {
            List<AllianceRaid> list = this.findByAllianceId(allianceId);
            for (AllianceRaid l : list) {
                CommonResponse.addDeleteView(userId, ViewCrossWarDeclareSimple.class, l.getId());
            }
        }
    }

    public long getBattleFieldWarId(long allianceId) {
        RPCGetBattleFieldWarId.Request request = new RPCGetBattleFieldWarId.Request();
        request.allianceId = allianceId;
        RPCGetBattleFieldWarId.Response response = GSService.instance.tryAlliBattleRequest(ConstantConfig.server_id, request, RPCGetBattleFieldWarId.Response.class);
        if (response.success) {
            return response.warId;
        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
    }

    public boolean isOpenAlliRaid() {
        int openServerTime = ActivityConfManager.instance.getServerLoopOpenTime();
        if (openServerTime > 0) {
            long openTime = openServerTime * Time.Second + Time.Week * GlobalConf.instance.getAlliRaidOpenCondition();
            return openTime <= Time.nowLong();
        }
        return false;
    }

    public AlliBattleSyncType getWarType(Long warId) {
        AllianceRaid raid = getRaidById(warId);
        if (raid != null) {
            return AlliBattleSyncType.raid;
        } else {
            return AlliBattleSyncType.battle;
        }
    }

    public static boolean isServerOpenRaid() {
        return ConstantConfig.server_id <= 1000000;
    }

    public void checkDismissAlliance(long allianceId) {
        int unfinished = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + AllianceRaid.EntryTableName + " where (status="
                + AllianceRaidStatus.waiting.id() + " or status=" + AllianceRaidStatus.fight.id() + ") and alliance_id=" + allianceId);
        Assertion.isTrue(unfinished == 0, RPCErrorType.ErrorDimissAllianceWhileHasUnfinishedAlliRaid, "alliance %d has unfinished alliance raid, cannot dismiss", allianceId);
    }

}
