package com.camelgames.alliancebattleserver.service;

import com.camelgames.Assertion;
import com.camelgames.alliancebattleserver.GameStorageManager;
import com.camelgames.alliancebattleserver.bean.GlobalBattleFieldWar;
import com.camelgames.alliancebattleserver.rank.CrossRankManager;
import com.camelgames.alliancebattleserver.world.WorldMessage;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGSCrossWarDeclare;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AllianceWarDeclareService {

    public static AllianceWarDeclareService instance;

    private GameStorageManager storageManager;

    public AllianceWarDeclareService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createCrossWarDeclare(AlliBattle crossWarDeclare) {
        this.storageManager.create(crossWarDeclare);
    }

    public void updateCrossWarDeclare(AlliBattle crossWarDeclare) {
        this.storageManager.update(crossWarDeclare);
    }

    public void deleteCrossWarDeclare(AlliBattle crossWarDeclare) {
        this.storageManager.delete(crossWarDeclare);
    }

    public CrossAllianceExt findCrossAllianceExt(long allianceId) {
        return this.storageManager.get(CrossAllianceExt.class, allianceId);
    }

    public void updateCrossAllianceExt(CrossAllianceExt ext) {
        this.storageManager.update(ext);
    }

    public int findAttackTimes(long attackAllianceId, long weekStart) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AlliBattle.EntryTableName + " where attack_alliance_id=? and week_start=?", AlliBattle.class,
                new Object[] { attackAllianceId, weekStart }).size();
    }

    public int findDefendTimes(long defendAllianceId, long weekStart) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AlliBattle.EntryTableName + " where defend_alliance_id=? and week_start=?", AlliBattle.class,
                new Object[] { defendAllianceId, weekStart }).size();
    }

    private boolean hasDeclaredWar(long attackAllianceId, long defendAllianceId, long weekStart) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AlliBattle.EntryTableName
                + " where attack_alliance_id=? and defend_alliance_id=? and week_start=?", AlliBattle.class, new Object[] { attackAllianceId, defendAllianceId, weekStart }).size() != 0;
    }

    private int findTotalAttackTimes(long attackAllianceId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AlliBattle.EntryTableName + " where attack_alliance_id=? and war_status!=?", AlliBattle.class,
                new Object[] { attackAllianceId, CrossWarStatus.finish.id() }).size();
    }

    public void declare(long userId, long atkAllianceId, long defAllianceId, long declareTime, long attackRank, long defendRank) {
        long weekStart = Time.startOfWeek(declareTime);
        Assertion.isTrue(atkAllianceId != defAllianceId, RPCErrorType.ErrorDataError, "alliance %d not allowed to have war with alliance %d", atkAllianceId, defAllianceId);

        CrossAlliance attackAlliance = BattleUserService.instance.getAlliance(atkAllianceId);
        Assertion.notNull(attackAlliance, RPCErrorType.ErrorDataError, "attack %d alliance is null", atkAllianceId);
        Assertion.isFalse(attackAlliance.isDemolish(), RPCErrorType.ErrorAllianceBattleSelfAlliCtiyHallDestory, "attack alliance %d alliCity demolishd", attackAlliance.getId());
        Assertion.isTrue(attackAlliance.getPower() >= GlobalConf.instance.getCrossWarMinAlliancePower(), RPCErrorType.ErrorAllianceBattlePowerLimit, "attack alliance %d power less than %d",
                attackAlliance.getId(), GlobalConf.instance.getCrossWarMinAlliancePower());

        CrossAlliance defendAlliance = BattleUserService.instance.getAlliance(defAllianceId);
        Assertion.notNull(defendAlliance, RPCErrorType.ErrorDataError, "defend %d alliance is null", defAllianceId);
        Assertion.isFalse(defendAlliance.isDemolish(), RPCErrorType.ErrorAllianceBattleAlliCityHallDestory, "defend alliance %d alliCity demolishd", defendAlliance.getId());
        Assertion.isTrue(defendAlliance.getPower() >= GlobalConf.instance.getCrossWarMinAlliancePower(), RPCErrorType.ErrorAllianceBattleEnemyPowerLimit, "defend alliance %d power less than %d",
                defendAlliance.getId(), GlobalConf.instance.getCrossWarMinAlliancePower());

        if (AllianceWarService.instance.isLessThan120Day(attackAlliance.getServerId())) {
            if (AllianceWarService.instance.isLessThan120Day(defendAlliance.getServerId())) {
                List<Long> defAllis = new AllianceWarDeclareTimeService2().getLessThen120AllianceIds(attackAlliance.getId());
                Assertion.isTrue(defAllis.contains(defendAlliance.getId()), RPCErrorType.ErrorDataError, "user %d attack alliance %d , defend alliance %d peak error", userId, attackAlliance.getId(),
                        defendAlliance.getId());
            }
        } else {
            Assertion.isFalse(AllianceWarService.instance.isLessThan120Day(defendAlliance.getServerId()), RPCErrorType.ErrorDataError, "attack alliance %d gt 120, defend alliance %d lt 120",
                    attackAlliance.getId(), defendAlliance.getId());
            Assertion.isTrue(defendRank >= attackRank - GlobalConf.instance.getAlliBattleMatchRankUp() && defendRank <= attackRank + GlobalConf.instance.getAlliBattleMatchRankDown(),
                    RPCErrorType.ErrorAllianceBattleRankLimit, "user %d attack alliance %d rank %d , defend alliance %d rank %d", userId, attackAlliance.getId(), attackRank, defendAlliance.getId(),
                    defendRank);
        }
        int totalTimes = this.findTotalAttackTimes(attackAlliance.getId());
        Assertion.isTrue(totalTimes < GlobalConf.instance.getMaxAttackAlliBattleTimes(), RPCErrorType.ErrorAllianceBattleAttackLimit4, "attack alliance %d limit %d is great that %d", attackAlliance
                .getId(), totalTimes, GlobalConf.instance.getMaxAttackAlliBattleTimes());

        Assertion.isTrue(AllianceWarDeclareTimeService.instance.isValidDeclareTime(attackAlliance.getId(), defendAlliance.getId(), declareTime), RPCErrorType.ErrorAllianceBattleTimeConflit, "");
        Assertion.isTrue(declareTime != AlliBattle.DefaultDeclareTime, RPCErrorType.ErrorDataError, "");

        int attackTimes = this.findAttackTimes(attackAlliance.getId(), weekStart) + 1;
        int defendTimes = this.findDefendTimes(defendAlliance.getId(), weekStart) + 1;

        Assertion.isTrue(defendTimes <= GlobalConf.instance.getMaxAlliBattleTimes(), RPCErrorType.ErrorAllianceBattleDefendTimesLimit, "alliance %d defend %d more than %d times", defendAlliance
                .getId(), defendTimes, GlobalConf.instance.getMaxAlliBattleTimes());
        Assertion.isTrue(attackTimes <= GlobalConf.instance.getMaxAlliBattleTimes(), RPCErrorType.ErrorAllianceBattleAttackTimesLimit, "alliance %d attack %d more than %d times", attackAlliance
                .getId(), attackTimes, GlobalConf.instance.getMaxAlliBattleTimes());
        Assertion.isFalse(this.hasDeclaredWar(attackAlliance.getId(), defendAlliance.getId(), weekStart), RPCErrorType.ErrorAllianceBattleAttackSameAlliance, "");

        long finishTime = declareTime + GlobalConf.instance.getFinishAlliBattleTime() * Time.Minute;
        GlobalBattleFieldWar globalWar = AllianceWarService.instance.createBattleFieldWar(attackAlliance.getId(), defAllianceId, AlliBattleSyncType.battle, attackAlliance.getServerId(), declareTime,
                finishTime);

        Assertion.isTrue(AllianceBattleTimeChecker.isValidBattleTime(atkAllianceId, defAllianceId, declareTime), RPCErrorType.ErrorHasAlliRaidInOneHour,
                "atk alliance %d , defend alliance %d has alli raid in one hour before or after", atkAllianceId, defAllianceId);

        AlliBattle declare = new AlliBattle();
        declare.setId(globalWar.getId());
        declare.setAttackAllianceId(attackAlliance.getId());
        declare.setAttackServerId(attackAlliance.getServerId());
        declare.setDefendAllianceId(defendAlliance.getId());
        declare.setDefendServerId(defendAlliance.getServerId());
        declare.setDeclareTime(declareTime);
        declare.setFinishTime(finishTime);
        declare.setWeekStart(weekStart);
        declare.setAttackTimes(attackTimes);
        declare.setDefendTimes(defendTimes);
        declare.setAttackUniqueId(weekStart + "_" + attackAlliance.getId() + "_" + attackTimes);
        declare.setDefendUniqueId(weekStart + "_" + defendAlliance.getId() + "_" + defendTimes);
        declare.setBattleServerId(this.randomBattleServerId());
        declare.setMapIndex(this.randomBattleMapIndex());
        this.createCrossWarDeclare(declare);

        RPCGSCrossWarDeclare.Response msg = new RPCGSCrossWarDeclare.Response();
        msg.declareId = declare.getId();
        msg.declareTime = declare.getDeclareTime();
        msg.attackAllianceId = declare.getAttackAllianceId();
        msg.attackServerId = (long) declare.getAttackServerId();
        msg.defendAllianceId = declare.getDefendAllianceId();
        msg.defendServerId = (long) declare.getDefendServerId();

        WorldMessage msg1 = new WorldMessage(msg, declare.getId());
        msg1.setServerId(attackAlliance.getServerId());
        WorldMessageManager.instance.send(msg1);

        if (declare.getAttackServerId() != declare.getDefendServerId()) {
            WorldMessage msg2 = new WorldMessage(msg, declare.getId());
            msg2.setServerId(defendAlliance.getServerId());
            WorldMessageManager.instance.send(msg2);
        }
    }

    public int randomBattleServerId() {
        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        List<Integer> servers = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + CrossServerConfig.EntryTableName + " where status=1",
                Integer.class);
        for (Integer serverId : servers) {
            factory.add(serverId, 100);
        }
        return factory.isEmpty() ? 0 : factory.get();
    }

    public int randomBattleMapIndex() {
        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        for (int mapId : ConfigManager.getInstance().getAllianceWarConfMap().keySet()) {
            if (mapId <= 100)
                factory.add(mapId, 100);
        }
        return factory.get();
    }

    public List<ViewAlliance> refresh(CrossUser user, long requestTime) {
        List<ViewAlliance> views = Lists.newArrayList();
        List<Long> allianceList = CrossRankManager.instance.getAllRanksBySort(user.getAllianceId());
        for (long id : allianceList) {
            if (views.size() < 6) {
                ViewAlliance view = getValidAlliance(user.getAllianceId(), id, requestTime);
                if (view != null) {
                    views.add(view);
                }
            }
        }
        Collections.sort(views, new Comparator<ViewAlliance>() {
            @Override
            public int compare(ViewAlliance o1, ViewAlliance o2) {
                if (o1.crossWarTime.intValue() == o2.crossWarTime.intValue())
                    return Long.compare(o1.id, o2.id);
                return Integer.compare(o1.crossWarTime, o2.crossWarTime);
            }
        });
        return views;
    }

    private ViewAlliance getValidAlliance(long allianceId, long id, long requestTime) {
        CrossAlliance ca = AllianceWarService.instance.getCrossAlliance(id);
        if (ca == null || ca.isDemolish() || ca.isDismiss() || ca.getPower() < GlobalConf.instance.getCrossWarMinAlliancePower() || !CrossRankManager.instance.isRankValid(allianceId, ca.getId()))
            return null;

        long dt = AllianceWarDeclareTimeService.instance.getDeclareTimeBySpetifyHour(allianceId, ca.getId(), requestTime);

        // 已经被宣战过的联盟就不要显示在列表里了, 如果宣战的时间与
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");

        boolean invalid = dbTool.queryList("select * from " + AlliBattle.EntryTableName + " where attack_alliance_id=? and defend_alliance_id=? and week_start=?", AlliBattle.class, new Object[] {
                allianceId, id, Time.startOfWeek(dt) }).size() != 0;
        if (invalid)
            return null;

        invalid = dbTool.queryList("select * from " + AlliBattle.EntryTableName + " where defend_alliance_id=? and week_start=?", AlliBattle.class, new Object[] { id, Time.startOfWeek(dt) })
                .size() >= GlobalConf.instance.getMaxAlliBattleTimes();
        if (invalid)
            return null;

        if (dt == AlliBattle.DefaultDeclareTime)
            return null;
        ViewAlliance view = new ViewAlliance();
        view.serverId = ca.getServerId();
        view.id = ca.getId();
        view.name = ca.getName();
        view.shortName = ca.getShortName();
        view.flag = ca.getAllianceCustomFlagStr();
        view.power = ca.getPower();
        view.memberCount = ca.getMemberCount();
        view.crossWarScore = CrossRankManager.instance.getGlobalScore(ca.getId());
        view.crossWarRank = CrossRankManager.instance.getGlobalRank(ca.getId());
        view.crossWarTime = (int) (dt / 1000);

        return view;
    }

    public boolean isMinBattleServerId() {
        List<Integer> servers = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + CrossServerConfig.EntryTableName + " where status=1",
                Integer.class);
        return servers.isEmpty() ? false : GameUtility.min(servers) == ConstantConfig.server_id;
    }

}
